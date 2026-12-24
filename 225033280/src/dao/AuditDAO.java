/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author Gueest
 */
import config.DatabaseConfig;
import java.sql.*;
import java.util.*;
public class AuditDAO {
    public void log(String actor, String action, String details) {
        String sql = "INSERT INTO audit_logs(actor_username, action, details) VALUES(?,?,?)";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, actor);
            ps.setString(2, action);
            ps.setString(3, details);
            ps.executeUpdate();
        } catch (SQLException ignored) { }
    }

    public List<String[]> recentLogs(int limit) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT log_id, actor_username, action, details, created_at FROM audit_logs ORDER BY log_id DESC LIMIT ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[] {
                        String.valueOf(rs.getInt("log_id")),
                        rs.getString("actor_username"),
                        rs.getString("action"),
                        rs.getString("details"),
                        String.valueOf(rs.getTimestamp("created_at"))
                    });
                }
            }
        }
        return rows;
    }
}
