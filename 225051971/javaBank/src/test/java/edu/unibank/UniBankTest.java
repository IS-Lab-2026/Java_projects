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
}
