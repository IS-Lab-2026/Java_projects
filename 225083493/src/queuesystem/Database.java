package queuesystem;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** All XAMPP (MySQL/MariaDB) access. Change these three values if your setup differs. */
public class Database {
    private static final String SERVER = "jdbc:mariadb://localhost:3306/";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private final Connection con;

    public Database() throws SQLException {
        con = DriverManager.getConnection(SERVER + "smart_queue?createDatabaseIfNotExist=true", USER, PASSWORD);
        try (Statement st = con.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS tickets (id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "ticket_no VARCHAR(10) NOT NULL, service_type INT NOT NULL, pager BOOLEAN NOT NULL, "
                    + "issued DATETIME NOT NULL, called DATETIME NULL, finished DATETIME NULL, "
                    + "counter_no INT NULL, feedback VARCHAR(15) NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS users (username VARCHAR(30) PRIMARY KEY, "
                    + "password_hash CHAR(64) NOT NULL, role VARCHAR(10) NOT NULL, counter_no INT NOT NULL)");
            try (ResultSet r = st.executeQuery("SELECT COUNT(*) FROM users")) {
                r.next();
                if (r.getInt(1) == 0) {
                    addUser("visitor", "visitor123", "VISITOR", 0);
                    for (int i = 1; i <= QueueManager.COUNTERS; i++) addUser("staff" + i, "staff123", "STAFF", i);
                }
            }
        }
    }

    private void addUser(String name, String password, String role, int counter) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("INSERT INTO users VALUES (?,?,?,?)")) {
            ps.setString(1, name);
            ps.setString(2, hash(password));
            ps.setString(3, role);
            ps.setInt(4, counter);
            ps.executeUpdate();
        }
    }

    static String hash(String text) {
        try {
            StringBuilder hex = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(text.getBytes("UTF-8"))) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Returns the user if name and password match, otherwise null. */
    public User login(String username, String password) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT role, counter_no FROM users WHERE username=? AND password_hash=?")) {
            ps.setString(1, username);
            ps.setString(2, hash(password));
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? new User(username, r.getString(1), r.getInt(2)) : null;
            }
        }
    }

    public void insert(Ticket t, int type) throws SQLException {
        String sql = "INSERT INTO tickets (ticket_no, service_type, pager, issued) VALUES (?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getNumber());
            ps.setInt(2, type);
            ps.setBoolean(3, t.hasPager());
            ps.setTimestamp(4, Timestamp.valueOf(t.getIssued()));
            ps.executeUpdate();
            try (ResultSet key = ps.getGeneratedKeys()) {
                key.next();
                t.setId(key.getInt(1));
            }
        }
    }

    public void called(Ticket t, int counter, LocalDateTime time) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE tickets SET called=?, counter_no=? WHERE id=?")) {
            ps.setTimestamp(1, Timestamp.valueOf(time));
            ps.setInt(2, counter);
            ps.setInt(3, t.getId());
            ps.executeUpdate();
        }
    }

    public void finished(Ticket t, String feedback) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE tickets SET finished=?, feedback=? WHERE id=?")) {
            ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(2, feedback);
            ps.setInt(3, t.getId());
            ps.executeUpdate();
        }
    }

    public void load(List<Ticket> waiting, Ticket[] serving, int[] sequence) throws SQLException {
        String sql = "SELECT * FROM tickets WHERE issued >= ? ORDER BY id";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(LocalDate.now().atStartOfDay()));
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    int type = r.getInt("service_type");
                    Ticket t = QueueManager.create(type, ++sequence[type], r.getBoolean("pager"));
                    if (r.getTimestamp("finished") != null) continue;
                    t.setId(r.getInt("id"));
                    t.setIssued(r.getTimestamp("issued").toLocalDateTime());
                    Timestamp called = r.getTimestamp("called");
                    if (called == null) {
                        waiting.add(t);
                    } else {
                        t.markCalled(called.toLocalDateTime());
                        serving[r.getInt("counter_no") - 1] = t;
                    }
                }
            }
        }
    }

    public String report() throws SQLException {
        String done = " FROM tickets WHERE finished IS NOT NULL";
        try (Statement st = con.createStatement()) {
            StringBuilder s = new StringBuilder("ALL COMPLETED VISITS\n\n");
            try (ResultSet r = st.executeQuery("SELECT COUNT(*), AVG(TIMESTAMPDIFF(SECOND, issued, called))/60, "
                    + "AVG(TIMESTAMPDIFF(SECOND, called, finished))/60" + done)) {
                r.next();
                if (r.getInt(1) == 0) return "No completed visits yet.";
                s.append(String.format("Completed visits : %d%nAverage wait     : %.1f min%nAverage service  : %.1f min%n",
                        r.getInt(1), r.getDouble(2), r.getDouble(3)));
            }
            try (ResultSet r = st.executeQuery("SELECT HOUR(issued), COUNT(*)" + done
                    + " GROUP BY HOUR(issued) ORDER BY COUNT(*) DESC LIMIT 1")) {
                if (r.next()) s.append("Peak hour        : ").append(r.getInt(1)).append(":00\n");
            }
            s.append("\nBy service (1=General, 2=Priority, 3=Specialized)\n");
            try (ResultSet r = st.executeQuery("SELECT service_type + 1, COUNT(*)" + done + " GROUP BY service_type")) {
                while (r.next()) s.append("  ").append(r.getInt(1)).append(" : ").append(r.getInt(2)).append('\n');
            }
            s.append("\nFeedback\n");
            try (ResultSet r = st.executeQuery("SELECT feedback, COUNT(*)" + done + " GROUP BY feedback")) {
                while (r.next()) s.append("  ").append(r.getString(1)).append(" : ").append(r.getInt(2)).append('\n');
            }
            return s.toString();
        }
    }
}
