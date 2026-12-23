package edu.unibank.controller;

import edu.unibank.model.DatabaseManager;
import edu.unibank.model.LoanDAO;
import edu.unibank.model.Student;
import edu.unibank.model.StudentDAO;
import edu.unibank.model.StudentLoan;
import edu.unibank.model.TransactionDAO;
import edu.unibank.util.RwfAmounts;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * MVC Controller for the Zero-Interest Micro-Loan Center.
 * Enforces student-friendly loan policies with atomic JDBC transactions.
 */
public class LoanController {

    public static final BigDecimal MAX_MICRO_LOAN = new BigDecimal("500000");

    private final DatabaseManager dbManager;
    private final StudentDAO studentDAO;
    private final LoanDAO loanDAO;
    private final TransactionDAO transactionDAO;
    private final Object transactionLock;

    public LoanController(DatabaseManager dbManager,
                          StudentDAO studentDAO,
                          LoanDAO loanDAO,
                          TransactionDAO transactionDAO,
                          Object transactionLock) {
        this.dbManager = dbManager;
        this.studentDAO = studentDAO;
        this.loanDAO = loanDAO;
        this.transactionDAO = transactionDAO;
        this.transactionLock = transactionLock;
    }

    public List<StudentLoan> getLoansForStudent(String studentId) throws BankingException {
        try {
            return loanDAO.findByStudentId(studentId);
        } catch (SQLException e) {
            throw new BankingException("Could not load student loans: " + e.getMessage(), e);
        }
    }

    /**
     * Approves and disburses a 0% student micro-loan atomically.
     * Policy: Student must have no OVERDUE semester loans and amount must be within RWF 500,000.
     */
    public Student applyForMicroLoan(String studentId, String purpose, BigDecimal amount, String semesterDueDate)
            throws BankingException {
        if (purpose == null || purpose.isBlank()) {
            throw new BankingException("Please specify the study purpose (e.g., Textbook Advance, Exam Fee).");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankingException("Loan amount must be greater than RWF 0.");
        }
        BigDecimal cleanAmount;
        try {
            cleanAmount = RwfAmounts.fromUnits(RwfAmounts.toUnits(amount));
        } catch (ArithmeticException e) {
            throw new BankingException("Loan amount must be a whole number of RWF.");
        }
        if (cleanAmount.compareTo(MAX_MICRO_LOAN) > 0) {
            throw new BankingException(String.format(
                    "Zero-interest micro-loans are capped at RWF %,.0f per request.", MAX_MICRO_LOAN
            ));
        }
        if (semesterDueDate == null || semesterDueDate.isBlank()) {
            throw new BankingException("Please choose a semester repayment date.");
        }

        synchronized (transactionLock) {
            try (Connection conn = dbManager.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    Student student = studentDAO.findById(conn, studentId)
                            .orElseThrow(() -> new BankingException("Student account not found."));

                    // Student-friendly rule: block new advances if an existing semester loan is overdue
                    if (loanDAO.hasOverdueLoan(conn, student.getStudentId())) {
                        throw new BankingException(
                                "New loan paused: you currently have an OVERDUE semester loan. " +
                                "Please repay it first (still 0% interest, no late penalty!)."
                        );
                    }

                    BigDecimal newBalance = student.getWalletBalance().add(cleanAmount);

                    loanDAO.insertLoan(conn, student.getStudentId(), purpose.trim(), cleanAmount, semesterDueDate.trim());
                    studentDAO.updateBalance(conn, student.getStudentId(), newBalance);
                    transactionDAO.insertTransaction(
                            conn, student.getStudentId(), "LOAN_DISBURSEMENT", cleanAmount,
                            "0% Micro-Loan approved: " + purpose.trim() + " (Due: " + semesterDueDate.trim() + ")"
                    );

                    conn.commit();
                    student.setWalletBalance(newBalance);
                    return student;
                } catch (Exception e) {
                    conn.rollback();
                    if (e instanceof BankingException be) {
                        throw be;
                    }
                    throw new BankingException("Loan application failed and was safely rolled back: " + e.getMessage(), e);
                } finally {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                throw new BankingException("Database error during loan approval: " + e.getMessage(), e);
            }
        }
    }

    /**
     * Atomically repays an ACTIVE or OVERDUE micro-loan from the student's wallet balance.
     */
    public Student repayLoan(String studentId, int loanId) throws BankingException {
        synchronized (transactionLock) {
            try (Connection conn = dbManager.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    Student student = studentDAO.findById(conn, studentId)
                            .orElseThrow(() -> new BankingException("Student account not found."));
                    StudentLoan loan = loanDAO.findById(conn, loanId)
                            .orElseThrow(() -> new BankingException("Loan #" + loanId + " was not found."));

                    if (!loan.getStudentId().equalsIgnoreCase(student.getStudentId())) {
                        throw new BankingException("You can only repay your own student loans.");
                    }
                    if ("REPAID".equalsIgnoreCase(loan.getStatus())) {
                        throw new BankingException("This loan has already been repaid.");
                    }
                    if (student.getWalletBalance().compareTo(loan.getAmount()) < 0) {
                        throw new BankingException(String.format(
                                "Insufficient wallet balance (RWF %,.0f) to repay RWF %,.0f without overdraft.",
                                student.getWalletBalance(), loan.getAmount()
                        ));
                    }

                    BigDecimal newBalance = student.getWalletBalance().subtract(loan.getAmount());
                    loanDAO.updateStatus(conn, loanId, "REPAID");
                    studentDAO.updateBalance(conn, student.getStudentId(), newBalance);
                    transactionDAO.insertTransaction(
                            conn, student.getStudentId(), "LOAN_REPAYMENT", loan.getAmount().negate(),
                            "Repaid 0% Micro-Loan #" + loanId + " (" + loan.getPurpose() + ")"
                    );

                    conn.commit();
                    student.setWalletBalance(newBalance);
                    return student;
                } catch (Exception e) {
                    conn.rollback();
                    if (e instanceof BankingException be) {
                        throw be;
                    }
                    throw new BankingException("Loan repayment failed and was safely rolled back: " + e.getMessage(), e);
                } finally {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                throw new BankingException("Database error during loan repayment: " + e.getMessage(), e);
            }
        }
    }
}
