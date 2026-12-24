package com.clinic.dao;

import com.clinic.db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AuditDAO {

    public static void log(int userId, String action, String recordRef) {
        String sql = "INSERT INTO audit_logs (user_id, action, record_ref) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, action);
            ps.setString(3, recordRef);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Audit log error: " + e.getMessage());
        }
    }

    public List<Object[]> getAuditLogs(String keyword) {
        List<Object[]> list = new ArrayList<>();
        String kw = (keyword == null) ? "" : keyword.trim();
        String pattern = "%" + kw + "%";

        String sql = "SELECT a.log_id, "
                   + "DATE_FORMAT(a.created_at, '%Y-%m-%d %H:%i:%s') AS log_time, "
                   + "COALESCE(u.full_name, 'System') AS staff_name, "
                   + "COALESCE(u.role, '-') AS staff_role, "
                   + "a.action, a.record_ref "
                   + "FROM audit_logs a "
                   + "LEFT JOIN users u ON a.user_id = u.user_id "
                   + "WHERE (? = '' OR u.full_name LIKE ? OR u.role LIKE ? OR a.action LIKE ? OR a.record_ref LIKE ?) "
                   + "ORDER BY a.created_at DESC, a.log_id DESC LIMIT 200";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kw);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getInt("log_id"),
                        rs.getString("log_time"),
                        rs.getString("staff_name"),
                        rs.getString("staff_role"),
                        rs.getString("action"),
                        rs.getString("record_ref")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading audit logs: " + e.getMessage());
        }
        return list;
    }
}