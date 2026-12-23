package edu.unibank.model;

import edu.unibank.util.SecurityUtil;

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

    /**
     * Creates the 3 required UniBank tables if they do not exist yet,
     * and seeds sample student accounts on first launch.
     */
    public void initializeDatabase() throws SQLException {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS students (
                        student_id     TEXT PRIMARY KEY,
                        name           TEXT NOT NULL,
                        pin_hash       TEXT NOT NULL,
                        wallet_balance REAL NOT NULL DEFAULT 0.0,
                        monthly_budget REAL NOT NULL DEFAULT 500000.0
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS student_loans (
                        loan_id           INTEGER PRIMARY KEY AUTOINCREMENT,
                        student_id        TEXT NOT NULL,
                        purpose           TEXT NOT NULL,
                        amount            REAL NOT NULL,
                        semester_due_date TEXT NOT NULL,
                        status            TEXT NOT NULL CHECK (status IN ('ACTIVE', 'REPAID', 'OVERDUE')),
                        FOREIGN KEY (student_id) REFERENCES students(student_id)
                    )
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS transactions (
                        record_id   INTEGER PRIMARY KEY AUTOINCREMENT,
                        student_id  TEXT NOT NULL,
                        category    TEXT NOT NULL,
                        amount      REAL NOT NULL,
                        description TEXT NOT NULL,
                        timestamp   TEXT NOT NULL,
                        FOREIGN KEY (student_id) REFERENCES students(student_id)
                    )
                    """);

            seedDemoDataIfEmpty(conn);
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
                ps.setDouble(3, 120000);
                ps.setString(4, "2027-05-15 (End of Spring)");
                ps.setString(5, "ACTIVE");
                ps.addBatch();

                // Demo student with an overdue semester loan so you can test the overdue blocking rule
                ps.setString(1, "STU-1003");
                ps.setString(2, "Previous Semester Exam Fee");
                ps.setDouble(3, 90000);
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

    private void addStudentBatch(PreparedStatement ps, String id, String name, String pin, double balance, double budget)
            throws SQLException {
        ps.setString(1, id);
        ps.setString(2, name);
        ps.setString(3, SecurityUtil.hashPin(id, pin.toCharArray()));
        ps.setDouble(4, balance);
        ps.setDouble(5, budget);
        ps.addBatch();
    }

    private void addTxBatch(PreparedStatement ps, String studentId, String category, double amount, String desc, String ts)
            throws SQLException {
        ps.setString(1, studentId);
        ps.setString(2, category);
        ps.setDouble(3, amount);
        ps.setString(4, desc);
        ps.setString(5, ts);
        ps.addBatch();
    }
}
