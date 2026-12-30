package rw.shop.model;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/** Model: all database work. No Swing here. */
public class Dao {
    private static final String BALANCE = "COALESCE(SUM(CASE t.type WHEN 'CREDIT' THEN t.amount ELSE -t.amount END),0)";
    private static final String CUSTOMERS = "SELECT c.id,c.name,c.phone,c.address," + BALANCE
            + " FROM customers c LEFT JOIN entries t ON t.customer_id=c.id ";
    private final String url;
    public Dao(String url) { this.url = url; }

    private PreparedStatement prep(Connection c, String sql, Object... args) throws SQLException {
        var s = c.prepareStatement(sql);
        for (int i = 0; i < args.length; i++) s.setObject(i + 1, args[i]);
        return s;
    }
    private int update(String sql, Object... args) throws SQLException {
        try (var c = DriverManager.getConnection(url, "root", ""); var s = prep(c, sql, args)) { return s.executeUpdate(); }
    }
    private List<Object[]> query(String sql, Object... args) throws SQLException {
        try (var c = DriverManager.getConnection(url, "root", ""); var s = prep(c, sql, args); var r = s.executeQuery()) {
            var rows = new ArrayList<Object[]>();
            while (r.next()) {
                var row = new Object[r.getMetaData().getColumnCount()];
                for (int i = 0; i < row.length; i++) row[i] = r.getObject(i + 1);
                rows.add(row);
            }
            return rows;
        }
    }
    public void setup() throws SQLException {
        update("CREATE TABLE IF NOT EXISTS customers(id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL,"
                + " phone VARCHAR(15) NOT NULL UNIQUE, address VARCHAR(150) NOT NULL)");
        update("CREATE TABLE IF NOT EXISTS entries(id INT AUTO_INCREMENT PRIMARY KEY, customer_id INT NOT NULL REFERENCES customers(id),"
                + " type VARCHAR(10) NOT NULL, description VARCHAR(200) NOT NULL, amount BIGINT NOT NULL, entry_date DATE NOT NULL)");
    }
    public void addCustomer(String name, String phone, String address) throws SQLException {
        update("INSERT INTO customers(name,phone,address) VALUES(?,?,?)", name, phone, address);
    }
    public void updateCustomer(int id, String name, String phone, String address) throws SQLException {
        update("UPDATE customers SET name=?,phone=?,address=? WHERE id=?", name, phone, address, id);
    }
    public List<Object[]> search(String text) throws SQLException {
        String like = "%" + text.toLowerCase() + "%";
        return query(CUSTOMERS + "WHERE LOWER(c.name) LIKE ? OR c.phone LIKE ? GROUP BY c.id,c.name,c.phone,c.address ORDER BY c.name", like, like);
    }
    public List<Object[]> debtors() throws SQLException {
        return query(CUSTOMERS + "GROUP BY c.id,c.name,c.phone,c.address HAVING " + BALANCE + ">0 ORDER BY 5 DESC");
    }
    public long balance(int id) throws SQLException {
        var row = query("SELECT " + BALANCE + " FROM entries t WHERE t.customer_id=?", id).get(0);
        return ((Number) row[0]).longValue();
    }
    public List<Object[]> history(int id) throws SQLException {
        return query("SELECT entry_date,type,description,amount FROM entries WHERE customer_id=? ORDER BY entry_date,id", id);
    }
    /** type is CREDIT or PAYMENT. A payment may not be larger than the debt. */
    public void record(int id, String type, String description, long amount, LocalDate date) throws SQLException {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be more than zero.");
        if (type.equals("PAYMENT") && amount > balance(id))
            throw new IllegalArgumentException("Payment is larger than the balance of " + balance(id) + " RWF.");
        update("INSERT INTO entries(customer_id,type,description,amount,entry_date) VALUES(?,?,?,?,?)", id, type, description, amount, date);
    }
}
