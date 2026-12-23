package edu.unibank.model;

import edu.unibank.util.RwfAmounts;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object (DAO) for the `student_loans` table.
 */
public class LoanDAO {

    private final DatabaseManager dbManager;

    public LoanDAO(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public List<StudentLoan> findByStudentId(String studentId) throws SQLException {
        String sql = """
                SELECT loan_id, student_id, purpose, amount, semester_due_date, status
                FROM student_loans
                WHERE student_id = ?
                ORDER BY loan_id DESC
                """;
        List<StudentLoan> loans = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapLoan(rs));
                }
            }
        }
        return loans;
    }

    public Optional<StudentLoan> findById(Connection conn, int loanId) throws SQLException {
        String sql = """
                SELECT loan_id, student_id, purpose, amount, semester_due_date, status
                FROM student_loans
                WHERE loan_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapLoan(rs));
                }
            }
        }
        return Optional.empty();
    }

    public boolean hasOverdueLoan(Connection conn, String studentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM student_loans WHERE student_id = ? AND status = 'OVERDUE'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void insertLoan(Connection conn, String studentId, String purpose, BigDecimal amount, String dueDate)
            throws SQLException {
        String sql = """
                INSERT INTO student_loans (student_id, purpose, amount, semester_due_date, status)
                VALUES (?, ?, ?, ?, 'ACTIVE')
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId.trim().toUpperCase());
            ps.setString(2, purpose.trim());
            ps.setLong(3, RwfAmounts.toUnits(amount));
            ps.setString(4, dueDate.trim());
            ps.executeUpdate();
        }
    }

    public void updateStatus(Connection conn, int loanId, String newStatus) throws SQLException {
        String sql = "UPDATE student_loans SET status = ? WHERE loan_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, loanId);
            int rows = ps.executeUpdate();
            if (rows != 1) {
                throw new SQLException("Loan not found: #" + loanId);
            }
        }
    }

    private StudentLoan mapLoan(ResultSet rs) throws SQLException {
        return new StudentLoan(
                rs.getInt("loan_id"),
                rs.getString("student_id"),
                rs.getString("purpose"),
                RwfAmounts.fromUnits(rs.getLong("amount")),
                rs.getString("semester_due_date"),
                rs.getString("status")
        );
    }
}
