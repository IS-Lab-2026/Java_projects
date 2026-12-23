package edu.unibank;

import edu.unibank.controller.AppContext;
import edu.unibank.controller.BankingException;
import edu.unibank.model.DatabaseManager;
import edu.unibank.model.Student;
import edu.unibank.model.StudentLoan;
import edu.unibank.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies core UniBank rules: PIN hashing, no-overdraft transfers,
 * overdue loan blocking, atomic loan disbursement/repayment, and ledger recording.
 */
class UniBankTest {

    @TempDir
    Path tempDir;

    private AppContext ctx;

    @BeforeEach
    void setUp() throws Exception {
        Path dbFile = tempDir.resolve("test-unibank.db");
        DatabaseManager dbManager = new DatabaseManager("jdbc:sqlite:" + dbFile.toAbsolutePath());
        dbManager.initializeDatabase();
        ctx = new AppContext(dbManager);
    }

    @Test
    void loginSucceedsWithValidPinAndRejectsWrongPin() throws Exception {
        Student alex = ctx.getAuthController().login("STU-1001", "1234".toCharArray());
        assertEquals("Alex Rivera", alex.getName());
        assertEquals(0, new BigDecimal("450000").compareTo(alex.getWalletBalance()));

        assertThrows(BankingException.class,
                () -> ctx.getAuthController().login("STU-1001", "9999".toCharArray()));
    }

    @Test
    void registerCreatesZeroFeeStudentAccount() throws Exception {
        Student created = ctx.getAuthController().registerStudent(
                "STU-9001", "Sam Taylor", "4321".toCharArray(), new BigDecimal("400000")
        );
        assertEquals("STU-9001", created.getStudentId());
        assertEquals(0, BigDecimal.ZERO.compareTo(created.getWalletBalance()));

        Student loggedIn = ctx.getAuthController().login("stu-9001", "4321".toCharArray());
        assertEquals("Sam Taylor", loggedIn.getName());
    }

    @Test
    void rejectsFractionalRwfAmounts() {
        BigDecimal fractionalAmount = new BigDecimal("10.50");

        BankingException depositError = assertThrows(BankingException.class, () ->
                ctx.getWalletController().deposit("STU-1001", fractionalAmount, "Fractional amount"));
        assertTrue(depositError.getMessage().contains("whole number of RWF"));

        BankingException transferError = assertThrows(BankingException.class, () ->
                ctx.getWalletController().transferToPeer(
                        "STU-1001", "STU-1002", fractionalAmount, "Fractional amount"));
        assertTrue(transferError.getMessage().contains("whole number of RWF"));

        BankingException loanError = assertThrows(BankingException.class, () ->
                ctx.getLoanController().applyForMicroLoan(
                        "STU-1001", "Books", fractionalAmount, "2027-05-15"));
        assertTrue(loanError.getMessage().contains("whole number of RWF"));

        BankingException budgetError = assertThrows(BankingException.class, () ->
                ctx.getAuthController().registerStudent(
                        "STU-9002", "Taylor Sam", "4321".toCharArray(), fractionalAmount));
        assertTrue(budgetError.getMessage().contains("whole number of RWF"));
    }

    @Test
    void migratesExistingDatabaseWithoutLosingData() throws Exception {
        Path dbFile = tempDir.resolve("legacy-unibank.db");
        createLegacyDatabase(dbFile, false);
        DatabaseManager dbManager = new DatabaseManager("jdbc:sqlite:" + dbFile.toAbsolutePath());

        dbManager.initializeDatabase();
        AppContext migrated = new AppContext(dbManager);

        Student student = migrated.getWalletController().loadWalletSummary("STU-LEGACY").student();
        assertEquals(0, new BigDecimal("125000").compareTo(student.getWalletBalance()));
        assertEquals(0, new BigDecimal("200000").compareTo(student.getMonthlyBudget()));
        assertEquals(23, migrated.getLoanController().getLoansForStudent("STU-LEGACY").get(0).getLoanId());
        assertEquals(0, new BigDecimal("-2500").compareTo(
                migrated.getLedgerController().getTransactions("STU-LEGACY", "ALL").get(0).getAmount()));
        assertEquals("INTEGER", columnType(dbFile, "students", "wallet_balance"));
        assertEquals("INTEGER", columnType(dbFile, "student_loans", "amount"));
        assertEquals("INTEGER", columnType(dbFile, "transactions", "amount"));

        dbManager.initializeDatabase();
        assertEquals("INTEGER", columnType(dbFile, "students", "monthly_budget"));
        assertEquals(1, rowCount(dbFile, "students"));
    }

    @Test
    void refusesFractionalLegacyDataWithoutChangingTheDatabase() throws Exception {
        Path dbFile = tempDir.resolve("fractional-legacy-unibank.db");
        createLegacyDatabase(dbFile, true);
        DatabaseManager dbManager = new DatabaseManager("jdbc:sqlite:" + dbFile.toAbsolutePath());

        SQLException error = assertThrows(SQLException.class, dbManager::initializeDatabase);
        assertTrue(error.getMessage().contains("non-whole"));
        assertEquals("REAL", columnType(dbFile, "students", "wallet_balance"));
        assertEquals(1, rowCount(dbFile, "students"));
        assertFalse(tableExists(dbFile, "students_new"));
    }

    @Test
    void peerTransferUpdatesBothBalancesAtomicallyAndPreventsOverdraft() throws Exception {
        // Valid transfer: STU-1001 (RWF 450,000) -> STU-1002 (RWF 320,000) of RWF 50,000
        Student senderAfter = ctx.getWalletController().transferToPeer(
                "STU-1001", "STU-1002", new BigDecimal("50000"), "Lab notebook split"
        );
        assertEquals(0, new BigDecimal("400000").compareTo(senderAfter.getWalletBalance()));

        Student recipientAfter = ctx.getWalletController().loadWalletSummary("STU-1002").student();
        assertEquals(0, new BigDecimal("370000").compareTo(recipientAfter.getWalletBalance()));

        // Overdraft attempt must be blocked without altering either balance
        BankingException ex = assertThrows(BankingException.class, () ->
                ctx.getWalletController().transferToPeer("STU-1001", "STU-1002", new BigDecimal("999000"), "Too much")
        );
        assertTrue(ex.getMessage().toLowerCase().contains("overdraft"));

        assertEquals(0, new BigDecimal("400000")
                .compareTo(ctx.getWalletController().loadWalletSummary("STU-1001").student().getWalletBalance()));
        assertEquals(0, new BigDecimal("370000")
                .compareTo(ctx.getWalletController().loadWalletSummary("STU-1002").student().getWalletBalance()));
    }

    @Test
    void microLoanBlocksOverdueStudentUntilRepaidAndDisbursesAtomicallyForEligibleStudent() throws Exception {
        // STU-1003 has a seeded OVERDUE loan -> new loan request must be blocked
        BankingException overdueEx = assertThrows(BankingException.class, () ->
                ctx.getLoanController().applyForMicroLoan(
                        "STU-1003", "Textbook Advance", new BigDecimal("75000"), "2027-05-15 (End of Spring)"
                )
        );
        assertTrue(overdueEx.getMessage().toUpperCase().contains("OVERDUE"));

        // Repay STU-1003's overdue loan (RWF 90,000) -> balance drops 180,000 -> 90,000
        List<StudentLoan> jordanLoans = ctx.getLoanController().getLoansForStudent("STU-1003");
        int overdueId = jordanLoans.get(0).getLoanId();
        Student jordanAfterRepay = ctx.getLoanController().repayLoan("STU-1003", overdueId);
        assertEquals(0, new BigDecimal("90000").compareTo(jordanAfterRepay.getWalletBalance()));

        // Now STU-1003 is eligible for a new 0% micro-loan (RWF 100,000) -> balance rises 90,000 -> 190,000
        Student jordanAfterLoan = ctx.getLoanController().applyForMicroLoan(
                "STU-1003", "Textbook Advance", new BigDecimal("100000"), "2027-05-15 (End of Spring)"
        );
        assertEquals(0, new BigDecimal("190000").compareTo(jordanAfterLoan.getWalletBalance()));

        List<Transaction> loanTxs = ctx.getLedgerController().getTransactions("STU-1003", "LOAN");
        assertFalse(loanTxs.isEmpty());
        assertEquals("LOAN_DISBURSEMENT", loanTxs.get(0).getCategory());
    }

    private void createLegacyDatabase(Path dbFile, boolean fractionalTransaction) throws Exception {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile.toAbsolutePath());
             Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE students (
                        student_id TEXT PRIMARY KEY, name TEXT NOT NULL, pin_hash TEXT NOT NULL,
                        wallet_balance REAL NOT NULL DEFAULT 0.0, monthly_budget REAL NOT NULL DEFAULT 500000.0
                    )
                    """);
            stmt.execute("""
                    CREATE TABLE student_loans (
                        loan_id INTEGER PRIMARY KEY AUTOINCREMENT, student_id TEXT NOT NULL,
                        purpose TEXT NOT NULL, amount REAL NOT NULL, semester_due_date TEXT NOT NULL,
                        status TEXT NOT NULL CHECK (status IN ('ACTIVE', 'REPAID', 'OVERDUE')),
                        FOREIGN KEY (student_id) REFERENCES students(student_id)
                    )
                    """);
            stmt.execute("""
                    CREATE TABLE transactions (
                        record_id INTEGER PRIMARY KEY AUTOINCREMENT, student_id TEXT NOT NULL,
                        category TEXT NOT NULL, amount REAL NOT NULL, description TEXT NOT NULL,
                        timestamp TEXT NOT NULL,
                        FOREIGN KEY (student_id) REFERENCES students(student_id)
                    )
                    """);
            stmt.execute("""
                    INSERT INTO students (student_id, name, pin_hash, wallet_balance, monthly_budget)
                    VALUES ('STU-LEGACY', 'Legacy Student', 'test-hash', 125000.0, 200000.0)
                    """);
            stmt.execute("""
                    INSERT INTO student_loans
                        (loan_id, student_id, purpose, amount, semester_due_date, status)
                    VALUES (23, 'STU-LEGACY', 'Textbooks', 50000.0, '2027-05-15', 'ACTIVE')
                    """);
            stmt.execute("""
                    INSERT INTO transactions
                        (record_id, student_id, category, amount, description, timestamp)
                    VALUES (41, 'STU-LEGACY', 'DEPOSIT', %s, 'Legacy deposit', '2026-12-01 09:00')
                    """.formatted(fractionalTransaction ? "1.25" : "-2500.0"));
        }
    }

    private String columnType(Path dbFile, String table, String column) throws SQLException {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile.toAbsolutePath());
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (rs.next()) {
                if (column.equals(rs.getString("name"))) {
                    return rs.getString("type");
                }
            }
        }
        throw new SQLException("Column not found: " + table + "." + column);
    }

    private int rowCount(Path dbFile, String table) throws SQLException {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile.toAbsolutePath());
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private boolean tableExists(Path dbFile, String table) throws SQLException {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile.toAbsolutePath());
             var ps = conn.prepareStatement("SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?")) {
            ps.setString(1, table);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
