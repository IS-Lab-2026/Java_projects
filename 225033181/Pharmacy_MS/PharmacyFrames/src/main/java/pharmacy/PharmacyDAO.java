package pharmacy;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

final class PharmacyDAO {
    record Snapshot(List<Medicine> medicines, List<Sale> sales) {}

    List<Medicine> listMedicines() throws SQLException {
        try (Connection db = Database.open(); Statement query = db.createStatement()) {
            return readMedicines(query);
        }
    }

    private List<Medicine> readMedicines(Statement query) throws SQLException {
        List<Medicine> medicines = new ArrayList<>();
        try (ResultSet r = query.executeQuery("SELECT medicine_id,name,unit_price,quantity FROM medicines ORDER BY name")) {
            while (r.next()) {
                medicines.add(new Medicine(r.getInt(1), r.getString(2), r.getInt(3), r.getInt(4)));
            }
        }
        return medicines;
    }

    /** Passwords are stored as SHA-256 text, never as the plain password. */
    private static String hash(String password) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    /**
     * Checks a login. Returns the username as saved in the database, or null when the
     * username, password or role is wrong. Creates the users table (with the two starter
     * accounts) the first time, so an older database keeps working.
     */
    String authenticate(String username, String password, Session.Role role) throws SQLException {
        try (Connection db = Database.open()) {
            try (Statement setup = db.createStatement()) {
                setup.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS users (
                            user_id INT PRIMARY KEY AUTO_INCREMENT,
                            username VARCHAR(50) NOT NULL UNIQUE,
                            password_hash CHAR(64) NOT NULL,
                            role ENUM('ADMIN','WORKER') NOT NULL
                        ) ENGINE=InnoDB
                        """);
                setup.executeUpdate("""
                        INSERT IGNORE INTO users(username,password_hash,role) VALUES
                        ('admin',SHA2('admin123',256),'ADMIN'),
                        ('worker1',SHA2('worker123',256),'WORKER')
                        """);
            }
            try (PreparedStatement p = db.prepareStatement(
                    "SELECT username FROM users WHERE username=? AND password_hash=? AND role=?")) {
                p.setString(1, username);
                p.setString(2, hash(password));
                p.setString(3, role.name());
                try (ResultSet r = p.executeQuery()) {
                    return r.next() ? r.getString(1) : null;
                }
            }
        }
    }

    /** Deletes one medicine. Fails with SQL error 1451 if the medicine already has sales. */
    boolean deleteMedicine(Medicine medicine) throws SQLException {
        try (Connection db = Database.open();
             PreparedStatement p = db.prepareStatement("DELETE FROM medicines WHERE medicine_id=? AND BINARY name=?")) {
            p.setInt(1, medicine.id());
            p.setString(2, medicine.name());
            return p.executeUpdate() == 1;
        }
    }

    boolean updateMedicine(Medicine original, Medicine replacement) throws SQLException {
        if (replacement.price() <= 0 || replacement.stock() < 0 || replacement.name().isBlank()
                || original.id() != replacement.id()) {
            throw new IllegalArgumentException("Invalid medicine details.");
        }
        try (Connection db = Database.open()) {
            // Older installations may have an archive flag from the removal screen.
            String restore = "";
            try (Statement check = db.createStatement();
                 ResultSet columns = check.executeQuery("SHOW COLUMNS FROM medicines LIKE 'archived'")) {
                if (columns.next()) restore = ", archived=FALSE";
            }
            // Avoid overwriting a sale or stock delivery made since the row was selected.
            String sql = "UPDATE medicines SET name=?, unit_price=?, quantity=?" + restore
                    + " WHERE medicine_id=? AND BINARY name=? AND unit_price=? AND quantity=?";
            try (PreparedStatement statement = db.prepareStatement(sql)) {
                statement.setString(1, replacement.name());
                statement.setInt(2, replacement.price());
                statement.setInt(3, replacement.stock());
                statement.setInt(4, original.id());
                statement.setString(5, original.name());
                statement.setInt(6, original.price());
                statement.setInt(7, original.stock());
                return statement.executeUpdate() == 1;
            }
        }
    }

    Snapshot load() throws SQLException {
        List<Medicine> medicines;
        List<Sale> sales = new ArrayList<>();
        try (Connection db = Database.open(); Statement query = db.createStatement()) {
            db.setAutoCommit(false);
            medicines = readMedicines(query);
            try (ResultSet r = query.executeQuery("""
                    SELECT s.sale_datetime,c.name,c.phone,m.name,s.quantity,s.total_price,w.name
                    FROM sales s JOIN medicines m ON s.medicine_id=m.medicine_id
                    JOIN customers c ON s.customer_id=c.customer_id
                    JOIN workers w ON s.worker_id=w.worker_id ORDER BY s.sale_id DESC
                    """)) {
                while (r.next()) sales.add(new Sale(r.getTimestamp(1).toLocalDateTime(), r.getString(2),
                        r.getString(3), r.getString(4), r.getInt(5), r.getLong(6), r.getString(7)));
            }
            db.commit();
        }
        return new Snapshot(medicines, sales);
    }

    void addStock(String name, int price, int units) throws SQLException {
        if (price < 1 || units < 1) throw new IllegalArgumentException("Price and quantity must be positive.");
        // A repeat delivery adds units and sets the current selling price. Sales keep their own price.
        String sql = """
                INSERT INTO medicines(name,unit_price,quantity) VALUES(?,?,?)
                ON DUPLICATE KEY UPDATE unit_price=VALUES(unit_price),
                quantity=IF(quantity+VALUES(quantity)<=2147483647,quantity+VALUES(quantity),NULL)
                """;
        try (Connection db = Database.open(); PreparedStatement p = db.prepareStatement(sql)) {
            p.setString(1, name);
            p.setInt(2, price);
            p.setInt(3, units);
            p.executeUpdate();
        }
    }

    private int person(Connection db, String name, String phone) throws SQLException {
        String sql = phone == null
                ? "INSERT INTO workers(name) VALUES(?) ON DUPLICATE KEY UPDATE worker_id=LAST_INSERT_ID(worker_id)"
                : "INSERT INTO customers(name,phone) VALUES(?,?) ON DUPLICATE KEY UPDATE customer_id=LAST_INSERT_ID(customer_id)";
        try (PreparedStatement p = db.prepareStatement(sql)) {
            p.setString(1, name);
            if (phone != null) p.setString(2, phone);
            p.executeUpdate();
        }
        try (Statement query = db.createStatement(); ResultSet r = query.executeQuery("SELECT LAST_INSERT_ID()")) {
            if (!r.next()) throw new SQLException("Unable to retrieve the contact ID.");
            return r.getInt(1);
        }
    }

    void sell(Medicine medicine, int units, String customer, String phone, String worker) throws SQLException {
        long total = medicine.total(units);
        try (Connection db = Database.open()) {
            db.setAutoCommit(false);
            try {
                // Recheck stock and price inside the update, even if another counter just sold the same item.
                try (PreparedStatement p = db.prepareStatement("""
                        UPDATE medicines SET quantity=quantity-?
                        WHERE medicine_id=? AND quantity>=? AND unit_price=?
                        """)) {
                    p.setInt(1, units);
                    p.setInt(2, medicine.id());
                    p.setInt(3, units);
                    p.setInt(4, medicine.price());
                    if (p.executeUpdate() != 1) throw new SQLException("Stock or price changed. Refresh before selling.");
                }
                int customerId = person(db, customer, phone);
                int workerId = person(db, worker, null);
                try (PreparedStatement p = db.prepareStatement("""
                        INSERT INTO sales(medicine_id,customer_id,worker_id,quantity,unit_price,total_price)
                        VALUES(?,?,?,?,?,?)
                        """)) {
                    p.setInt(1, medicine.id());
                    p.setInt(2, customerId);
                    p.setInt(3, workerId);
                    p.setInt(4, units);
                    p.setInt(5, medicine.price());
                    p.setLong(6, total);
                    p.executeUpdate();
                }
                db.commit();
            } catch (SQLException | RuntimeException ex) {
                db.rollback();
                throw ex;
            }
        }
    }
}
