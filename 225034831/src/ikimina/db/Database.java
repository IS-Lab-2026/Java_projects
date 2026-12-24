package ikimina.db;

import ikimina.model.*;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * MODEL (storage part): keeps the {@link Ledger} in a MySQL / MariaDB database (the one that comes with XAMPP)
 * using plain JDBC. The business rules stay in the Ledger; this class only reads and writes tables.
 * The JDBC driver (a .jar file) is found at run time in a "lib" folder, so the project compiles without it.
 */
public final class Database {
    private static final String[][] DRIVERS = {
        {"org.mariadb.jdbc.Driver", "mariadb"},
        {"com.mysql.cj.jdbc.Driver", "mysql"},
    };

    private final String url;
    private final Properties auth;
    private final Driver driver;
    private final String description;
    private Connection conn;

    private Database(Driver driver, String url, Properties auth, String description) {
        this.driver = driver;
        this.url = url;
        this.auth = auth;
        this.description = description;
    }

    public String description() { return description; }

    // ---------- connecting ----------

    /** Reads (or creates) db.properties in the data folder, connects, and creates the database and tables if needed. */
    public static Database connect(Path folder) throws Exception {
        Properties cfg = readConfig(folder.resolve("db.properties"));
        if ("false".equalsIgnoreCase(cfg.getProperty("enabled", "true")))
            throw new IllegalStateException("The database is switched off (enabled=false in " + folder.resolve("db.properties") + ").");
        String host = cfg.getProperty("host", "localhost").trim();
        String port = cfg.getProperty("port", "3306").trim();
        String name = cfg.getProperty("database", "ikimina").trim();
        if (!name.matches("[A-Za-z0-9_]{1,40}")) throw new IllegalStateException("Database name may only contain letters, digits and _");
        Properties auth = new Properties();
        auth.setProperty("user", cfg.getProperty("user", "root"));
        auth.setProperty("password", cfg.getProperty("password", ""));

        Object[] found = findDriver(folder);
        Driver driver = (Driver) found[0];
        String scheme = (String) found[1];
        String params = scheme.equals("mysql") ? "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" : "";
        String server = "jdbc:" + scheme + "://" + host + ":" + port + "/";

        try (Connection c = open(driver, server + params, auth); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + name + "` CHARACTER SET utf8mb4");
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot reach MySQL at " + host + ":" + port + ". Start MySQL in the XAMPP Control Panel. (" + e.getMessage() + ")", e);
        }
        Database db = new Database(driver, server + name + params, auth, "MySQL: " + name + " @ " + host + ":" + port);
        db.conn = open(driver, db.url, auth);
        db.createTables();
        return db;
    }

    private static Connection open(Driver driver, String url, Properties auth) throws SQLException {
        Connection c = driver.connect(url, auth);
        if (c == null) throw new SQLException("The JDBC driver did not accept the address " + url);
        return c;
    }

    private static Properties readConfig(Path file) throws Exception {
        Properties p = new Properties();
        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) { p.load(in); }
        } else {
            p.setProperty("enabled", "true");
            p.setProperty("host", "localhost");
            p.setProperty("port", "3306");
            p.setProperty("database", "ikimina");
            p.setProperty("user", "root");
            p.setProperty("password", "");
            Files.createDirectories(file.getParent());
            try (OutputStream out = Files.newOutputStream(file)) {
                p.store(out, "Ikimina Manager - database settings (XAMPP defaults: user root, empty password)");
            }
        }
        return p;
    }

    /** Finds a JDBC driver on the class path, or in a "lib" folder (current folder, next to the program, or the data folder). */
    private static Object[] findDriver(Path dataFolder) throws Exception {
        for (String[] d : DRIVERS) {
            try {
                return new Object[]{Class.forName(d[0]).getDeclaredConstructor().newInstance(), d[1]};
            } catch (ClassNotFoundException ignored) { }
        }
        List<URL> jars = new ArrayList<>();
        List<File> dirs = new ArrayList<>();
        dirs.add(new File(System.getProperty("user.dir"), "lib"));
        try {
            File here = new File(Database.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File base = here.isFile() ? here.getParentFile() : here;
            dirs.add(new File(base, "lib"));
            if (base.getParentFile() != null) dirs.add(new File(base.getParentFile(), "lib"));
        } catch (Exception ignored) { }
        dirs.add(dataFolder.resolve("lib").toFile());
        for (File dir : dirs) {
            File[] list = dir.listFiles((x, n) -> n.toLowerCase().endsWith(".jar"));
            if (list != null) for (File f : list) jars.add(f.toURI().toURL());
        }
        if (!jars.isEmpty()) {
            URLClassLoader loader = new URLClassLoader(jars.toArray(new URL[0]), Database.class.getClassLoader());
            for (String[] d : DRIVERS) {
                try {
                    return new Object[]{loader.loadClass(d[0]).getDeclaredConstructor().newInstance(), d[1]};
                } catch (ClassNotFoundException ignored) { }
            }
        }
        throw new IllegalStateException("JDBC driver not found. Put mariadb-java-client-x.y.z.jar (or mysql-connector-j-x.y.z.jar) in the folder 'lib' next to ikimina.jar.");
    }

    private Connection connection() throws SQLException {
        if (conn == null || conn.isClosed() || !conn.isValid(2)) conn = open(driver, url, auth);
        return conn;
    }

    // ---------- tables ----------

    private void createTables() throws SQLException {
        try (Statement s = conn.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS members (id INT PRIMARY KEY, name VARCHAR(200) NOT NULL, phone VARCHAR(40), "
                    + "role VARCHAR(20) NOT NULL, username VARCHAR(60) NOT NULL UNIQUE, pass_hash VARCHAR(64) NOT NULL, "
                    + "active TINYINT(1) NOT NULL DEFAULT 1) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS contributions (id INT PRIMARY KEY, member_id INT NOT NULL, "
                    + "amount DECIMAL(14,2) NOT NULL, paid_on DATE NOT NULL, FOREIGN KEY (member_id) REFERENCES members(id)) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS loans (id INT PRIMARY KEY, member_id INT NOT NULL, principal DECIMAL(14,2) NOT NULL, "
                    + "rate_percent DECIMAL(6,2) NOT NULL, months INT NOT NULL, issued_on DATE NOT NULL, due_date DATE NOT NULL, "
                    + "FOREIGN KEY (member_id) REFERENCES members(id)) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS repayments (id INT PRIMARY KEY, loan_id INT NOT NULL, amount DECIMAL(14,2) NOT NULL, "
                    + "paid_on DATE NOT NULL, FOREIGN KEY (loan_id) REFERENCES loans(id)) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS fines (id INT PRIMARY KEY, member_id INT NOT NULL, amount DECIMAL(14,2) NOT NULL, "
                    + "reason VARCHAR(200), fined_on DATE NOT NULL, paid TINYINT(1) NOT NULL DEFAULT 0, "
                    + "FOREIGN KEY (member_id) REFERENCES members(id)) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS settings (name VARCHAR(40) PRIMARY KEY, value VARCHAR(100) NOT NULL) ENGINE=InnoDB");
        }
    }

    // ---------- load ----------

    /** Reads every table into a Ledger. If the database is still empty and an old data file exists, its content is imported. */
    public Ledger load(Path legacyFile) throws SQLException {
        List<Member> members = new ArrayList<>();
        List<Contribution> contributions = new ArrayList<>();
        List<Loan> loans = new ArrayList<>();
        List<Repayment> repayments = new ArrayList<>();
        List<Fine> fines = new ArrayList<>();
        int next = 1;
        try (Statement s = connection().createStatement()) {
            try (ResultSet r = s.executeQuery("SELECT id, name, phone, role, username, pass_hash, active FROM members ORDER BY id")) {
                while (r.next()) {
                    Member m = new Member();
                    m.id = r.getInt(1); m.name = r.getString(2); m.phone = r.getString(3) == null ? "" : r.getString(3);
                    m.role = Role.valueOf(r.getString(4)); m.username = r.getString(5); m.passHash = r.getString(6);
                    m.active = r.getInt(7) != 0;
                    members.add(m);
                }
            }
            try (ResultSet r = s.executeQuery("SELECT id, member_id, amount, paid_on FROM contributions ORDER BY id")) {
                while (r.next()) {
                    Contribution x = new Contribution();
                    x.id = r.getInt(1); x.memberId = r.getInt(2); x.amount = r.getDouble(3); x.date = r.getDate(4).toLocalDate();
                    contributions.add(x);
                }
            }
            try (ResultSet r = s.executeQuery("SELECT id, member_id, principal, rate_percent, months, issued_on, due_date FROM loans ORDER BY id")) {
                while (r.next()) {
                    Loan l = new Loan();
                    l.id = r.getInt(1); l.memberId = r.getInt(2); l.principal = r.getDouble(3); l.ratePercent = r.getDouble(4);
                    l.months = r.getInt(5); l.issued = r.getDate(6).toLocalDate(); l.dueDate = r.getDate(7).toLocalDate();
                    loans.add(l);
                }
            }
            try (ResultSet r = s.executeQuery("SELECT id, loan_id, amount, paid_on FROM repayments ORDER BY id")) {
                while (r.next()) {
                    Repayment x = new Repayment();
                    x.id = r.getInt(1); x.loanId = r.getInt(2); x.amount = r.getDouble(3); x.date = r.getDate(4).toLocalDate();
                    repayments.add(x);
                }
            }
            try (ResultSet r = s.executeQuery("SELECT id, member_id, amount, reason, fined_on, paid FROM fines ORDER BY id")) {
                while (r.next()) {
                    Fine f = new Fine();
                    f.id = r.getInt(1); f.memberId = r.getInt(2); f.amount = r.getDouble(3);
                    f.reason = r.getString(4) == null ? "" : r.getString(4); f.date = r.getDate(5).toLocalDate(); f.paid = r.getInt(6) != 0;
                    fines.add(f);
                }
            }
            try (ResultSet r = s.executeQuery("SELECT value FROM settings WHERE name = 'next_id'")) {
                if (r.next()) next = Integer.parseInt(r.getString(1));
            }
        }
        int maxId = 0;
        for (Member m : members) maxId = Math.max(maxId, m.id);
        for (Contribution x : contributions) maxId = Math.max(maxId, x.id);
        for (Loan x : loans) maxId = Math.max(maxId, x.id);
        for (Repayment x : repayments) maxId = Math.max(maxId, x.id);
        for (Fine x : fines) maxId = Math.max(maxId, x.id);
        next = Math.max(next, maxId + 1);

        Ledger ledger = new Ledger();
        ledger.restore(members, contributions, loans, repayments, fines, next);
        if (members.isEmpty() && legacyFile != null && Files.exists(legacyFile)) {
            Ledger old = Ledger.load(legacyFile);   // first run with the database: bring the old data over
            ledger.restore(old.members(), old.contributions(), old.loans(), old.repayments(), old.fines(), old.nextId());
        }
        ledger.ensureAdmin();
        ledger.useStore(this::write);
        ledger.save();   // writes the administrator / imported data
        return ledger;
    }

    // ---------- save ----------

    /** Stores the whole ledger in one transaction (all or nothing). */
    public synchronized void write(Ledger l) {
        try {
            Connection c = connection();
            c.setAutoCommit(false);
            try (Statement s = c.createStatement()) {
                for (String t : new String[]{"repayments", "fines", "contributions", "loans", "members"}) s.executeUpdate("DELETE FROM " + t);
                try (PreparedStatement p = c.prepareStatement("INSERT INTO members (id, name, phone, role, username, pass_hash, active) VALUES (?,?,?,?,?,?,?)")) {
                    for (Member m : l.members()) {
                        p.setInt(1, m.id); p.setString(2, m.name); p.setString(3, m.phone); p.setString(4, m.role.name());
                        p.setString(5, m.username); p.setString(6, m.passHash); p.setInt(7, m.active ? 1 : 0);
                        p.addBatch();
                    }
                    p.executeBatch();
                }
                try (PreparedStatement p = c.prepareStatement("INSERT INTO loans (id, member_id, principal, rate_percent, months, issued_on, due_date) VALUES (?,?,?,?,?,?,?)")) {
                    for (Loan x : l.loans()) {
                        p.setInt(1, x.id); p.setInt(2, x.memberId); p.setDouble(3, x.principal); p.setDouble(4, x.ratePercent);
                        p.setInt(5, x.months); p.setDate(6, date(x.issued)); p.setDate(7, date(x.dueDate));
                        p.addBatch();
                    }
                    p.executeBatch();
                }
                try (PreparedStatement p = c.prepareStatement("INSERT INTO contributions (id, member_id, amount, paid_on) VALUES (?,?,?,?)")) {
                    for (Contribution x : l.contributions()) {
                        p.setInt(1, x.id); p.setInt(2, x.memberId); p.setDouble(3, x.amount); p.setDate(4, date(x.date));
                        p.addBatch();
                    }
                    p.executeBatch();
                }
                try (PreparedStatement p = c.prepareStatement("INSERT INTO repayments (id, loan_id, amount, paid_on) VALUES (?,?,?,?)")) {
                    for (Repayment x : l.repayments()) {
                        p.setInt(1, x.id); p.setInt(2, x.loanId); p.setDouble(3, x.amount); p.setDate(4, date(x.date));
                        p.addBatch();
                    }
                    p.executeBatch();
                }
                try (PreparedStatement p = c.prepareStatement("INSERT INTO fines (id, member_id, amount, reason, fined_on, paid) VALUES (?,?,?,?,?,?)")) {
                    for (Fine x : l.fines()) {
                        p.setInt(1, x.id); p.setInt(2, x.memberId); p.setDouble(3, x.amount); p.setString(4, x.reason);
                        p.setDate(5, date(x.date)); p.setInt(6, x.paid ? 1 : 0);
                        p.addBatch();
                    }
                    p.executeBatch();
                }
                try (PreparedStatement p = c.prepareStatement("REPLACE INTO settings (name, value) VALUES ('next_id', ?)")) {
                    p.setString(1, String.valueOf(l.nextId()));
                    p.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
    }

    private static java.sql.Date date(LocalDate d) { return java.sql.Date.valueOf(d); }
}
