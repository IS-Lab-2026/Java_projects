package edu.unibank.model;

import edu.unibank.util.RwfAmounts;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Data Access Object (DAO) for the `students` table.
 * All queries use JDBC PreparedStatement to prevent SQL injection.
 */
public class StudentDAO {

    private final DatabaseManager dbManager;

    public StudentDAO(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public Optional<Student> findById(String studentId) throws SQLException {
        try (Connection conn = dbManager.getConnection()) {
            return findById(conn, studentId);
        }
    }

    public Optional<Student> findById(Connection conn, String studentId) throws SQLException {
        String sql = "SELECT student_id, name, pin_hash, wallet_balance, monthly_budget FROM students WHERE student_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Student(
                            rs.getString("student_id"),
                            rs.getString("name"),
                            rs.getString("pin_hash"),
                            RwfAmounts.fromUnits(rs.getLong("wallet_balance")),
                            RwfAmounts.fromUnits(rs.getLong("monthly_budget"))
                    ));
                }
            }
        }
        return Optional.empty();
    }

    public void createStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (student_id, name, pin_hash, wallet_balance, monthly_budget) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getStudentId().trim().toUpperCase());
            ps.setString(2, student.getName().trim());
            ps.setString(3, student.getPinHash());
            ps.setLong(4, RwfAmounts.toUnits(student.getWalletBalance()));
            ps.setLong(5, RwfAmounts.toUnits(student.getMonthlyBudget()));
            ps.executeUpdate();
        }
    }

    public void updateBalance(Connection conn, String studentId, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE students SET wallet_balance = ? WHERE student_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, RwfAmounts.toUnits(newBalance));
            ps.setString(2, studentId.trim().toUpperCase());
            int rows = ps.executeUpdate();
            if (rows != 1) {
                throw new SQLException("Failed to update wallet balance for student: " + studentId);
            }
        }
    }
}
