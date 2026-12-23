package edu.unibank.model;

import edu.unibank.util.SecurityUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Manages SQLite JDBC connections, table initialization, and demo seed data.
 */
public class DatabaseManager {

    public static final String DEFAULT_DB_URL = "jdbc:sqlite:unibank.db";
    public static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int SCHEMA_VERSION = 1;

    private final String dbUrl;

    public DatabaseManager() {
        this(DEFAULT_DB_URL);
    }

    public DatabaseManager(String dbUrl) {
        this.dbUrl = dbUrl;
    }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(dbUrl);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute("PRAGMA busy_timeout = 5000;");
        }
        return conn;
    }

    public void initializeDatabase() throws SQLException {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                initializeSchema(conn);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
            seedDemoDataIfEmpty(conn);
        }
    }

    private void initializeSchema(Connection conn) throws SQLException {
        int version;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA user_version")) {
            version = rs.next() ? rs.getInt(1) : 0;
        }

        if (version == SCHEMA_VERSION) {
            return;
        }
        if (version != 0) {
            throw new SQLException("Unsupported UniBank database version: " + version);
        }

        boolean hasStudents = tableExists(conn, "students");
        boolean hasLoans = tableExists(conn, "student_loans");
        boolean hasTransactions = tableExists(conn, "transactions");
        if (!hasStudents && !hasLoans && !hasTransactions) {
            createSchema(conn, "students", "student_loans", "transactions", "students");
        } else if (hasStudents && hasLoans && hasTransactions) {
            migrateLegacySchema(conn);
        } else {
            throw new SQLException("Cannot migrate an incomplete UniBank database.");
        }

        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA user_version = " + SCHEMA_VERSION);
        }
    }

    private boolean tableExists(Connection conn, String tableName) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?")) {
            ps.setString(1, tableName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void createSchema(Connection conn, String studentsTable, String loansTable,
                              String transactionsTable, String studentReference) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE %s (
                        student_id     TEXT PRIMARY KEY,
                        name           TEXT NOT NULL,
                        pin_hash       TEXT NOT NULL,
                        wallet_balance INTEGER NOT NULL DEFAULT 0 CHECK (typeof(wallet_balance) = 'integer'),
                        monthly_budget INTEGER NOT NULL DEFAULT 500000 CHECK (typeof(monthly_budget) = 'integer')
                    )
                    """.formatted(studentsTable));

            stmt.execute("""
                    CREATE TABLE %s (
                        loan_id           INTEGER PRIMARY KEY AUTOINCREMENT,
                        student_id        TEXT NOT NULL,
                        purpose           TEXT NOT NULL,
                        amount            INTEGER NOT NULL CHECK (typeof(amount) = 'integer'),
                        semester_due_date TEXT NOT NULL,
                        status            TEXT NOT NULL CHECK (status IN ('ACTIVE', 'REPAID', 'OVERDUE')),
                        FOREIGN KEY (student_id) REFERENCES %s(student_id)
                    )
                    """.formatted(loansTable, studentReference));

            stmt.execute("""
                    CREATE TABLE %s (
                        record_id   INTEGER PRIMARY KEY AUTOINCREMENT,
                        student_id  TEXT NOT NULL,
                        category    TEXT NOT NULL,
                        amount      INTEGER NOT NULL CHECK (typeof(amount) = 'integer'),
                        description TEXT NOT NULL,
                        timestamp   TEXT NOT NULL,
                        FOREIGN KEY (student_id) REFERENCES %s(student_id)
                    )
                    """.formatted(transactionsTable, studentReference));
        }
    }

    private void migrateLegacySchema(Connection conn) throws SQLException {
        createSchema(conn, "students_new", "student_loans_new", "transactions_new", "students_new");
        migrateStudents(conn);
        migrateLoans(conn);
        migrateTransactions(conn);

        try (Statement stmt = conn.createStatement()) {
            stmt.execute("DROP TABLE transactions");
            stmt.execute("DROP TABLE student_loans");
            stmt.execute("DROP TABLE students");
            stmt.execute("ALTER TABLE students_new RENAME TO students");
            stmt.execute("ALTER TABLE student_loans_new RENAME TO student_loans");
            stmt.execute("ALTER TABLE transactions_new RENAME TO transactions");
        }
    }

    private void migrateStudents(Connection conn) throws SQLException {
        String select = "SELECT student_id, name, pin_hash, wallet_balance, monthly_budget FROM students";
        String insert = """
                INSERT INTO students_new (student_id, name, pin_hash, wallet_balance, monthly_budget)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Statement read = conn.createStatement();
             ResultSet rs = read.executeQuery(select);
             PreparedStatement write = conn.prepareStatement(insert)) {
            while (rs.next()) {
                String studentId = rs.getString("student_id");
                write.setString(1, studentId);
                write.setString(2, rs.getString("name"));
                write.setString(3, rs.getString("pin_hash"));
                write.setLong(4, migratedAmount(rs.getDouble("wallet_balance"), "students", studentId, "wallet_balance"));
                write.setLong(5, migratedAmount(rs.getDouble("monthly_budget"), "students", studentId, "monthly_budget"));
                write.addBatch();
            }
            write.executeBatch();
        }
    }

    private void migrateLoans(Connection conn) throws SQLException {
        String select = "SELECT loan_id, student_id, purpose, amount, semester_due_date, status FROM student_loans";
        String insert = """
                INSERT INTO student_loans_new (loan_id, student_id, purpose, amount, semester_due_date, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Statement read = conn.createStatement();
             ResultSet rs = read.executeQuery(select);
             PreparedStatement write = conn.prepareStatement(insert)) {
            while (rs.next()) {
                int loanId = rs.getInt("loan_id");
                write.setInt(1, loanId);
                write.setString(2, rs.getString("student_id"));
                write.setString(3, rs.getString("purpose"));
                write.setLong(4, migratedAmount(rs.getDouble("amount"), "student_loans", loanId, "amount"));
                write.setString(5, rs.getString("semester_due_date"));
                write.setString(6, rs.getString("status"));
                write.addBatch();
            }
            write.executeBatch();
        }
    }

    private void migrateTransactions(Connection conn) throws SQLException {
        String select = "SELECT record_id, student_id, category, amount, description, timestamp FROM transactions";
        String insert = """
                INSERT INTO transactions_new (record_id, student_id, category, amount, description, timestamp)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Statement read = conn.createStatement();
             ResultSet rs = read.executeQuery(select);
             PreparedStatement write = conn.prepareStatement(insert)) {
            while (rs.next()) {
                int recordId = rs.getInt("record_id");
                write.setInt(1, recordId);
                write.setString(2, rs.getString("student_id"));
                write.setString(3, rs.getString("category"));
                write.setLong(4, migratedAmount(rs.getDouble("amount"), "transactions", recordId, "amount"));
                write.setString(5, rs.getString("description"));
                write.setString(6, rs.getString("timestamp"));
                write.addBatch();
            }
            write.executeBatch();
        }
    }

    private long migratedAmount(double value, String table, Object recordId, String column) throws SQLException {
        try {
            return BigDecimal.valueOf(value).longValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            throw new SQLException("Cannot migrate non-whole or out-of-range RWF value in "
                    + table + "." + column + " for record " + recordId + ".", e);
        }
    }

    private void seedDemoDataIfEmpty(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM students")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        conn.setAutoCommit(false);
        try {
            String insertStudent = "INSERT INTO students (student_id, name, pin_hash, wallet_balance, monthly_budget) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertStudent)) {
                addStudentBatch(ps, "STU-1001", "Alex Rivera", "1234", 450000, 600000);
                addStudentBatch(ps, "STU-1002", "Maya Chen", "1234", 320000, 500000);
                addStudentBatch(ps, "STU-1003", "Jordan Patel", "1234", 180000, 400000);
                ps.executeBatch();
            }

            String now = LocalDateTime.now().format(TS_FORMAT);
            String earlier = LocalDateTime.now().minusDays(2).format(TS_FORMAT);

            String insertTx = "INSERT INTO transactions (student_id, category, amount, description, timestamp) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertTx)) {
                addTxBatch(ps, "STU-1001", "DEPOSIT", 550000, "Monthly university stipend deposit", earlier);
                addTxBatch(ps, "STU-1001", "TRANSFER_OUT", -65000, "Split Calculus textbook with STU-1002", earlier);
                addTxBatch(ps, "STU-1001", "TRANSFER_OUT", -35000, "Campus dining hall meal pass", now);
                addTxBatch(ps, "STU-1002", "DEPOSIT", 255000, "Part-time library assistant wages", earlier);
                addTxBatch(ps, "STU-1002", "TRANSFER_IN", 65000, "Received from STU-1001 (Split Calculus textbook)", earlier);
                addTxBatch(ps, "STU-1003", "DEPOSIT", 180000, "Opening campus wallet deposit", earlier);
                ps.executeBatch();
            }

            String insertLoan = "INSERT INTO student_loans (student_id, purpose, amount, semester_due_date, status) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertLoan)) {
                ps.setString(1, "STU-1001");
                ps.setString(2, "Chemistry Lab Kit Advance");
                ps.setLong(3, 120000);
                ps.setString(4, "2027-05-15 (End of Spring)");
                ps.setString(5, "ACTIVE");
                ps.addBatch();

                // Demo student with an overdue semester loan so you can test the overdue blocking rule
                ps.setString(1, "STU-1003");
                ps.setString(2, "Previous Semester Exam Fee");
                ps.setLong(3, 90000);
                ps.setString(4, "2026-08-20 (Overdue)");
                ps.setString(5, "OVERDUE");
                ps.addBatch();

                ps.executeBatch();
            }

            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private void addStudentBatch(PreparedStatement ps, String id, String name, String pin, long balance, long budget)
            throws SQLException {
        ps.setString(1, id);
        ps.setString(2, name);
        ps.setString(3, SecurityUtil.hashPin(id, pin.toCharArray()));
        ps.setLong(4, balance);
        ps.setLong(5, budget);
        ps.addBatch();
    }

    private void addTxBatch(PreparedStatement ps, String studentId, String category, long amount, String desc, String ts)
            throws SQLException {
        ps.setString(1, studentId);
        ps.setString(2, category);
        ps.setLong(3, amount);
        ps.setString(4, desc);
        ps.setString(5, ts);
        ps.addBatch();
    }
}
