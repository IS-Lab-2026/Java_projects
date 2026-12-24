package sims.data;

import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.File;

/** SQLite database for SIMS. Needs lib/sqlite-jdbc-3.42.0.0.jar and JDK 17 or newer. */
public class Database implements AutoCloseable {

    public record User(int id, String username, String role) {
        public boolean isOwner() { return role.equals("OWNER"); }
    }
    public record Product(int id, String name, int quantity, int warnAt, LocalDate expiry) { }
    public record Sale(String time, String product, int amount, String soldBy) { }
    public record Summary(int totalGoods, int lowStock, int expiring) { }

    private static final int EXPIRY_DAYS = 14;
    private final Connection con;

    public Database() throws SQLException {
        this("data/sims.db");
    }

    public Database(String path) throws SQLException {
        File folder = new File(path).getAbsoluteFile().getParentFile();
        folder.mkdirs();
        con = DriverManager.getConnection("jdbc:sqlite:" + path);
        createTables();
        createDefaultUsers();
    }

    private void createTables() throws SQLException {
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.execute("""
                CREATE TABLE IF NOT EXISTS users (
                  id INTEGER PRIMARY KEY AUTOINCREMENT,
                  username TEXT NOT NULL UNIQUE,
                  password_hash TEXT NOT NULL,
                  salt TEXT NOT NULL,
                  role TEXT NOT NULL CHECK (role IN ('OWNER','WORKER')))""");
            st.execute("""
                CREATE TABLE IF NOT EXISTS products (
                  id INTEGER PRIMARY KEY AUTOINCREMENT,
                  name TEXT NOT NULL,
                  quantity INTEGER NOT NULL DEFAULT 0 CHECK (quantity >= 0),
                  warn_at INTEGER NOT NULL DEFAULT 5 CHECK (warn_at >= 0),
                  expiry_date TEXT,
                  active INTEGER NOT NULL DEFAULT 1)""");
            st.execute("""
                CREATE TABLE IF NOT EXISTS stock_movements (
                  id INTEGER PRIMARY KEY AUTOINCREMENT,
                  product_id INTEGER NOT NULL REFERENCES products(id),
                  user_id INTEGER NOT NULL REFERENCES users(id),
                  type TEXT NOT NULL CHECK (type IN ('IN','OUT')),
                  amount INTEGER NOT NULL CHECK (amount > 0),
                  moved_at TEXT NOT NULL DEFAULT (datetime('now','localtime')))""");
        }
    }

    // ---------- 1. Login ----------

    /** Returns the user, or null if the username or password is wrong. */
    public User login(String username, String password) throws SQLException {
        try (PreparedStatement ps = prepare("SELECT * FROM users WHERE username = ?", username);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && hash(password, rs.getString("salt")).equals(rs.getString("password_hash"))) {
                return new User(rs.getInt("id"), rs.getString("username"), rs.getString("role"));
            }
            return null;
        }
    }

    private void createDefaultUsers() throws SQLException {
        addUserIfMissing("owner", "owner123", "OWNER");
        addUserIfMissing("worker", "worker123", "WORKER");
    }

    private void addUserIfMissing(String name, String password, String role) throws SQLException {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        String salt = Base64.getEncoder().encodeToString(bytes);
        update("INSERT OR IGNORE INTO users (username, password_hash, salt, role) VALUES (?,?,?,?)",
                name, hash(password, salt), salt, role);
    }

    private static String hash(String password, String salt) {
        try {
            KeySpec spec = new PBEKeySpec(password.toCharArray(),
                    Base64.getDecoder().decode(salt), 65536, 256);
            byte[] key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(key);
        } catch (java.security.GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---------- 2. Product management ----------

    /** Adds goods and returns the new id. Use null for expiry if the item never expires. */
    public int addProduct(String name, int quantity, int warnAt, LocalDate expiry) throws SQLException {
        requireName(name);
        update("INSERT INTO products (name, quantity, warn_at, expiry_date) VALUES (?,?,?,?)",
                name.trim(), quantity, warnAt, text(expiry));
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Changes details. Quantity only changes through stockIn and stockOut. */
    public void updateProduct(int id, String name, int warnAt, LocalDate expiry) throws SQLException {
        requireName(name);
        if (update("UPDATE products SET name = ?, warn_at = ?, expiry_date = ? WHERE id = ? AND active = 1",
                name.trim(), warnAt, text(expiry), id) == 0) {
            throw new IllegalArgumentException("Product not found");
        }
    }

    public void removeProduct(int id, User user) throws SQLException {
        if (!user.isOwner()) {
            throw new SecurityException("Only the owner can remove goods");
        }
        if (update("UPDATE products SET active = 0 WHERE id = ? AND active = 1", id) == 0) {
            throw new IllegalArgumentException("Product not found");
        }
    }

    public List<Product> findProducts(String text) throws SQLException {
        return products("AND instr(lower(name), lower(?)) > 0", text);
    }

    // ---------- 3. Stock in and stock out ----------

    public void stockIn(int productId, int amount, User user) throws SQLException {
        move(productId, amount, user, "IN");
    }

    public void stockOut(int productId, int amount, User user) throws SQLException {
        move(productId, amount, user, "OUT");
    }

    /** Updates the quantity and records the movement together, or does neither. */
    private void move(int productId, int amount, User user, String type) throws SQLException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be more than zero");
        }
        int change = type.equals("IN") ? amount : -amount;
        con.setAutoCommit(false);
        try {
            if (update("UPDATE products SET quantity = quantity + ? "
                    + "WHERE id = ? AND active = 1 AND quantity + ? >= 0", change, productId, change) == 0) {
                throw new IllegalArgumentException("Product not found or not enough stock");
            }
            update("INSERT INTO stock_movements (product_id, user_id, type, amount) VALUES (?,?,?,?)",
                    productId, user.id(), type, amount);
            con.commit();
        } catch (SQLException | RuntimeException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

    // ---------- 4 and 5. Alerts ----------

    public List<Product> lowStock() throws SQLException {
        return products("AND quantity <= warn_at");
    }

    /** Items in stock that are expired or expire within 14 days. */
    public List<Product> expiring() throws SQLException {
        return products("AND quantity > 0 AND expiry_date IS NOT NULL AND expiry_date <= ?",
                LocalDate.now().plusDays(EXPIRY_DAYS).toString());
    }

    // ---------- 6. Reports and dashboard ----------

    public List<Product> currentStock() throws SQLException {
        return products("");
    }

    public List<Sale> dailySales(LocalDate day) throws SQLException {
        String sql = "SELECT m.moved_at, p.name, m.amount, u.username FROM stock_movements m "
                + "JOIN products p ON p.id = m.product_id JOIN users u ON u.id = m.user_id "
                + "WHERE m.type = 'OUT' AND date(m.moved_at) = ? ORDER BY m.id";
        List<Sale> list = new ArrayList<>();
        try (PreparedStatement ps = prepare(sql, day.toString()); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Sale(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getString(4)));
            }
        }
        return list;
    }

    public Summary summary() throws SQLException {
        return new Summary(currentStock().size(), lowStock().size(), expiring().size());
    }

    @Override
    public void close() throws SQLException {
        con.close();
    }

    // ---------- helpers ----------

    private List<Product> products(String condition, Object... values) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE active = 1 " + condition + " ORDER BY name";
        try (PreparedStatement ps = prepare(sql, values); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String date = rs.getString("expiry_date");
                list.add(new Product(rs.getInt("id"), rs.getString("name"), rs.getInt("quantity"),
                        rs.getInt("warn_at"), date == null ? null : LocalDate.parse(date)));
            }
        }
        return list;
    }

    private PreparedStatement prepare(String sql, Object... values) throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            ps.setObject(i + 1, values[i]);
        }
        return ps;
    }

    private int update(String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = prepare(sql, values)) {
            return ps.executeUpdate();
        }
    }

    private static void requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
    }

    private static String text(LocalDate date) {
        return date == null ? null : date.toString();
    }
}
