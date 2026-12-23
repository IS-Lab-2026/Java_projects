package edu.unibank.controller;

import edu.unibank.model.DatabaseManager;
import edu.unibank.model.Student;
import edu.unibank.model.StudentDAO;
import edu.unibank.model.TransactionDAO;
import edu.unibank.util.RwfAmounts;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * MVC Controller for Campus Wallet operations:
 * - Loading wallet summary (balance + monthly budget spent)
 * - Quick deposits (stipends, part-time wages)
 * - Peer-to-peer campus transfers (synchronized + ACID commit/rollback + no-overdraft policy)
 */
public class WalletController {

    private final DatabaseManager dbManager;
    private final StudentDAO studentDAO;
    private final TransactionDAO transactionDAO;
    private final Object transactionLock;

    public WalletController(DatabaseManager dbManager,
                            StudentDAO studentDAO,
                            TransactionDAO transactionDAO,
                            Object transactionLock) {
        this.dbManager = dbManager;
        this.studentDAO = studentDAO;
        this.transactionDAO = transactionDAO;
        this.transactionLock = transactionLock;
    }

    public record WalletSummary(Student student, BigDecimal monthlySpent) {
    }

    public WalletSummary loadWalletSummary(String studentId) throws BankingException {
        try {
            Student student = studentDAO.findById(studentId)
                    .orElseThrow(() -> new BankingException("Student account not found: " + studentId));
            BigDecimal spent = transactionDAO.getCurrentMonthSpent(studentId);
            return new WalletSummary(student, spent);
        } catch (SQLException e) {
            throw new BankingException("Failed to load wallet summary: " + e.getMessage(), e);
        }
    }

    /**
     * Atomically deposits funds into the student's campus wallet.
     */
    public Student deposit(String studentId, BigDecimal amount, String note) throws BankingException {
        BigDecimal cleanAmount = validatePositiveAmount(amount, "Deposit amount");
        String description = (note == null || note.isBlank()) ? "Quick campus deposit" : note.trim();

        synchronized (transactionLock) {
            try (Connection conn = dbManager.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    Student student = studentDAO.findById(conn, studentId)
                            .orElseThrow(() -> new BankingException("Student account not found."));
                    BigDecimal updatedBalance = student.getWalletBalance().add(cleanAmount);

                    studentDAO.updateBalance(conn, student.getStudentId(), updatedBalance);
                    transactionDAO.insertTransaction(conn, student.getStudentId(), "DEPOSIT", cleanAmount, description);

                    conn.commit();
                    student.setWalletBalance(updatedBalance);
                    return student;
                } catch (Exception e) {
                    conn.rollback();
                    if (e instanceof BankingException be) {
                        throw be;
                    }
                    throw new BankingException("Deposit failed and was safely rolled back: " + e.getMessage(), e);
                } finally {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                throw new BankingException("Database error during deposit: " + e.getMessage(), e);
            }
        }
    }

    /**
     * Atomically transfers funds between two students.
     * Enforces UniBank's student-friendly zero-overdraft rule and uses JDBC commit/rollback.
     */
    public Student transferToPeer(String senderId, String recipientId, BigDecimal amount, String note)
            throws BankingException {
        BigDecimal cleanAmount = validatePositiveAmount(amount, "Transfer amount");
        if (recipientId == null || recipientId.isBlank()) {
            throw new BankingException("Please enter your classmate's Student ID.");
        }
        String cleanSender = senderId.trim().toUpperCase();
        String cleanRecipient = recipientId.trim().toUpperCase();
        if (cleanSender.equals(cleanRecipient)) {
            throw new BankingException("You cannot transfer money to your own Student ID.");
        }
        String memo = (note == null || note.isBlank()) ? "Campus peer transfer" : note.trim();

        synchronized (transactionLock) {
            try (Connection conn = dbManager.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    Student sender = studentDAO.findById(conn, cleanSender)
                            .orElseThrow(() -> new BankingException("Sender account not found."));
                    Student recipient = studentDAO.findById(conn, cleanRecipient)
                            .orElseThrow(() -> new BankingException("Classmate ID '" + cleanRecipient + "' was not found."));

                    // Student-friendly rule: gently block transfers that exceed available balance (no overdraft fees!)
                    if (sender.getWalletBalance().compareTo(cleanAmount) < 0) {
                        throw new BankingException(String.format(
                                "Transfer declined to prevent overdraft fees. Your available balance is RWF %,.0f.",
                                sender.getWalletBalance()
                        ));
                    }

                    BigDecimal newSenderBal = sender.getWalletBalance().subtract(cleanAmount);
                    BigDecimal newRecipientBal = recipient.getWalletBalance().add(cleanAmount);

                    studentDAO.updateBalance(conn, cleanSender, newSenderBal);
                    studentDAO.updateBalance(conn, cleanRecipient, newRecipientBal);

                    transactionDAO.insertTransaction(
                            conn, cleanSender, "TRANSFER_OUT", cleanAmount.negate(),
                            "Sent to " + recipient.getName() + " (" + cleanRecipient + "): " + memo
                    );
                    transactionDAO.insertTransaction(
                            conn, cleanRecipient, "TRANSFER_IN", cleanAmount,
                            "Received from " + sender.getName() + " (" + cleanSender + "): " + memo
                    );

                    conn.commit();
                    sender.setWalletBalance(newSenderBal);
                    return sender;
                } catch (Exception e) {
                    conn.rollback();
                    if (e instanceof BankingException be) {
                        throw be;
                    }
                    throw new BankingException("Peer transfer failed and was safely rolled back: " + e.getMessage(), e);
                } finally {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                throw new BankingException("Database error during transfer: " + e.getMessage(), e);
            }
        }
    }

    private BigDecimal validatePositiveAmount(BigDecimal amount, String label) throws BankingException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankingException(label + " must be greater than RWF 0.");
        }
        try {
            return RwfAmounts.fromUnits(RwfAmounts.toUnits(amount));
        } catch (ArithmeticException e) {
            throw new BankingException(label + " must be a whole number of RWF.");
        }
    }
}
