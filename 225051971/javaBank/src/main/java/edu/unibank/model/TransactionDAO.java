package edu.unibank.model;

import edu.unibank.util.RwfAmounts;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for the `transactions` ledger table.
 */
public class TransactionDAO {

    private final DatabaseManager dbManager;

    public TransactionDAO(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public void insertTransaction(Connection conn, String studentId, String category, BigDecimal amount, String description)
            throws SQLException {
        String sql = """
                INSERT INTO transactions (student_id, category, amount, description, timestamp)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId.trim().toUpperCase());
            ps.setString(2, category);
            ps.setLong(3, RwfAmounts.toUnits(amount));
            ps.setString(4, description);
            ps.setString(5, LocalDateTime.now().format(DatabaseManager.TS_FORMAT));
            ps.executeUpdate();
        }
    }

    public List<Transaction> findByStudentId(String studentId, String categoryFilter) throws SQLException {
        boolean hasFilter = categoryFilter != null && !categoryFilter.equalsIgnoreCase("ALL");
        String sql = hasFilter
                ? """
                  SELECT record_id, student_id, category, amount, description, timestamp
                  FROM transactions
                  WHERE student_id = ? AND category LIKE ?
                  ORDER BY record_id DESC
                  """
                : """
                  SELECT record_id, student_id, category, amount, description, timestamp
                  FROM transactions
                  WHERE student_id = ?
                  ORDER BY record_id DESC
                  """;

        List<Transaction> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId.trim().toUpperCase());
            if (hasFilter) {
                ps.setString(2, categoryFilter + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(
                            rs.getInt("record_id"),
                            rs.getString("student_id"),
                            rs.getString("category"),
                            RwfAmounts.fromUnits(rs.getLong("amount")),
                            rs.getString("description"),
                            rs.getString("timestamp")
                    ));
                }
            }
        }
        return list;
    }

    /**
     * Sums outgoing spending (negative amounts) for the current calendar month
     * so the Dashboard budget progress bar shows real monthly allowance usage.
     */
    public BigDecimal getCurrentMonthSpent(String studentId) throws SQLException {
        String monthPrefix = LocalDate.now().toString().substring(0, 7) + "%"; // e.g., "2026-12%"
        String sql = """
                SELECT COALESCE(SUM(ABS(amount)), 0.0)
                FROM transactions
                WHERE student_id = ?
                  AND amount < 0
                  AND timestamp LIKE ?
                """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId.trim().toUpperCase());
            ps.setString(2, monthPrefix);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return RwfAmounts.fromUnits(rs.getLong(1));
                }
            }
        }
        return BigDecimal.ZERO;
    }
}
