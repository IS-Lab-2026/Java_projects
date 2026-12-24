 package rw.imizi.model;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

/** Model: all database work for MySQL (imizi_fresh). No Swing here. */
public class Dao {

    private Connection open() throws SQLException {
        Connection c = DBConnection.getConnection();
        if (c == null) throw new SQLException("Cannot connect to MySQL database imizi_fresh.");
        return c;
    }

    public void setup() throws SQLException {
        try (Connection c = open()) {
            // Connection check
        }
    }

    public User login(String email, String password) throws SQLException {
        String sql = "SELECT id, email, name, role, status FROM users WHERE email = ? AND password = ?";
        try (Connection c = open();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, email);
            s.setString(2, password);
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("email"),
                            rs.getString("name"),
                            rs.getString("role"),
                            "APPROVED".equalsIgnoreCase(rs.getString("status"))
                    );
                }
            }
        }
        return null;
    }

    public void register(String name, String email, String password, String role) throws SQLException {
        String status = "VENDOR".equalsIgnoreCase(role) ? "PENDING" : "APPROVED";
        String sql = "INSERT INTO users (email, password, name, role, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = open();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, email);
            s.setString(2, password);
            s.setString(3, name);
            s.setString(4, role.toUpperCase());
            s.setString(5, status);
            s.executeUpdate();
        }
    }

    public List<Object[]> query(String sql, Object... args) throws SQLException {
        String mysqlSql = translateQuery(sql);
        List<Object[]> rows = new ArrayList<>();
        try (Connection c = open();
             PreparedStatement s = c.prepareStatement(mysqlSql)) {

            int paramCount = mysqlSql.split("\\?", -1).length - 1;
            int bindCount = Math.min(paramCount, args.length);
            for (int i = 0; i < bindCount; i++) {
                s.setObject(i + 1, args[i]);
            }

            try (ResultSet rs = s.executeQuery()) {
                int cols = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    Object[] row = new Object[cols];
                    for (int i = 1; i <= cols; i++) {
                        Object val = rs.getObject(i);
                        if (val instanceof LocalDateTime ldt) val = Timestamp.valueOf(ldt);
                        row[i - 1] = val;
                    }
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    private String translateQuery(String sql) {
        String q = sql;

        q = q.replace(" AND status<>'DELIVERED' AND ?>0", " AND status<>'DELIVERED'");
        q = q.replace(" AND ?>0", "");
        q = q.replace("WHERE ?>0", "WHERE 1=1");

        q = q.replace("p.price,p.stock", "p.price_rwf AS price,p.stock");
        q = q.replace("p.price_rwf,p.stock", "p.price_rwf AS price,p.stock");
        q = q.replace("SELECT name,price FROM products", "SELECT name,price_rwf AS price FROM products");

        q = q.replace("SUM(total)", "SUM(total_rwf)");
        q = q.replace("id,items,address,total,payment_ref,status,due",
                      "id,items,address,total_rwf AS total,payment_ref,status,due_at AS due");

        q = q.replace("approved=false", "status='PENDING'");
        q = q.replace("OUT_FOR_DELIVERY", "OUT FOR DELIVERY");

        if (q.contains("FROM orders") && !q.contains("orders_summary")) {
            q = q.replace("FROM orders", "FROM orders_summary");
        }

        return q;
    }

    public int update(String sql, Object... args) throws SQLException {
        String q = translateQuery(sql);
        q = q.replace("approved=true", "status='APPROVED'");
        q = q.replace("OUT_FOR_DELIVERY", "OUT FOR DELIVERY");
        q = q.replace("UPDATE orders_summary", "UPDATE orders");
        try (Connection c = open();
             PreparedStatement s = c.prepareStatement(q)) {
            int paramCount = q.split("\\?", -1).length - 1;
            int bindCount = Math.min(paramCount, args.length);
            for (int i = 0; i < bindCount; i++) {
                s.setObject(i + 1, args[i]);
            }
            return s.executeUpdate();
        }
    }

    public void addProduct(int vendorId, String name, String unit, int price, int stock) throws SQLException {
        String sql = "INSERT INTO products (vendor_id, name, unit, price_rwf, stock) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = open();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, vendorId);
            s.setString(2, name);
            s.setString(3, unit);
            s.setInt(4, price);
            s.setInt(5, stock);
            s.executeUpdate();
        }
    }

    /**
     * Total profit = SUM((selling - cost) * qty).
     * Positive = profit, negative = loss.
     * vendorId > 0 → that vendor's profit; vendorId <= 0 → whole platform.
     */
    public int totalProfit(int vendorId) throws SQLException {
        String sql = vendorId > 0
            ? "SELECT COALESCE(SUM((oi.unit_price - oi.cost_price) * oi.qty),0) FROM order_items oi WHERE oi.vendor_id=?"
            : "SELECT COALESCE(SUM((oi.unit_price - oi.cost_price) * oi.qty),0) FROM order_items oi";
        try (Connection c = open();
             PreparedStatement s = c.prepareStatement(sql)) {
            if (vendorId > 0) s.setInt(1, vendorId);
            try (ResultSet rs = s.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void order(int customerId, Map<Integer, Integer> cart, String address, LocalDateTime due) throws SQLException {
        if (cart == null || cart.isEmpty()) throw new SQLException("Your cart is empty.");

        Connection c = null;
        try {
            c = open();
            c.setAutoCommit(false);

            String customerName = "Customer";
            try (PreparedStatement ps = c.prepareStatement("SELECT name FROM users WHERE id = ?")) {
                ps.setInt(1, customerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) customerName = rs.getString(1);
                }
            }

            int total = 0;
            for (var e : cart.entrySet()) {
                int pid = e.getKey();
                int qty = e.getValue();
                try (PreparedStatement ps = c.prepareStatement("SELECT price_rwf, stock, vendor_id, name FROM products WHERE id = ?")) {
                    ps.setInt(1, pid);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Product not found: " + pid);
                        int price = rs.getInt("price_rwf");
                        int stock = rs.getInt("stock");
                        if (stock < qty) throw new SQLException("Not enough stock for " + rs.getString("name") + ". Nothing was ordered.");
                        total += price * qty;
                    }
                }
            }

            int orderId;
            String orderSql = "INSERT INTO orders (customer_id, customer_name, total_rwf, address, delivery_time, mobile_money, payment_ref, status, due_at) " +
                              "VALUES (?, ?, ?, ?, ?, ?, CONCAT('SIM-', FLOOR(RAND()*10000000)), 'PLACED', ?)";
            try (PreparedStatement ps = c.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, customerId);
                ps.setString(2, customerName);
                ps.setInt(3, total);
                ps.setString(4, address);
                ps.setString(5, "Scheduled");
                ps.setString(6, "0780000000");
                ps.setTimestamp(7, Timestamp.valueOf(due));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    orderId = keys.getInt(1);
                }
            }

            for (var e : cart.entrySet()) {
                int pid = e.getKey();
                int qty = e.getValue();
                try (PreparedStatement ps = c.prepareStatement("SELECT name, price_rwf, cost_rwf, vendor_id FROM products WHERE id = ?")) {
                    ps.setInt(1, pid);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        String pname = rs.getString("name");
                        int price = rs.getInt("price_rwf");
                        int cost = rs.getInt("cost_rwf");
                        int vendorId = rs.getInt("vendor_id");

                        try (PreparedStatement ins = c.prepareStatement(
                                "INSERT INTO order_items (order_id, product_id, product_name, qty, unit_price, cost_price, subtotal, vendor_id) VALUES (?,?,?,?,?,?,?,?)")) {
                            ins.setInt(1, orderId);
                            ins.setInt(2, pid);
                            ins.setString(3, pname);
                            ins.setInt(4, qty);
                            ins.setInt(5, price);
                            ins.setInt(6, cost);
                            ins.setInt(7, price * qty);
                            ins.setInt(8, vendorId);
                            ins.executeUpdate();
                        }

                        try (PreparedStatement upd = c.prepareStatement("UPDATE products SET stock = stock - ? WHERE id = ?")) {
                            upd.setInt(1, qty);
                            upd.setInt(2, pid);
                            upd.executeUpdate();
                        }
                    }
                }
            }

            c.commit();
        } catch (Exception ex) {
            if (c != null) try { c.rollback(); } catch (Exception ignored) {}
            if (ex instanceof SQLException se) throw se;
            throw new SQLException(ex.getMessage(), ex);
        } finally {
            if (c != null) try { c.setAutoCommit(true); c.close(); } catch (Exception ignored) {}
        }
    }
}