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
import model.User;
import service.PasswordUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class UserDAO {
    public boolean hasAnyUsers() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users";
        try (Connection c = DatabaseConfig.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    public boolean register(User u, String plainPassword) throws SQLException {
        String sql = "INSERT INTO users(username, password_hash, role, full_name, facility_name) VALUES(?,?,?,?,?)";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getUsername().trim());
            ps.setString(2, PasswordUtil.hashPassword(plainPassword));
            ps.setString(3, u.getRole());
            ps.setString(4, u.getFullName());
            ps.setString(5, u.getFacilityName());
            return ps.executeUpdate() == 1;
        }
    }

    public User authenticate(String username, String plainPassword) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND active = TRUE";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                String hash = rs.getString("password_hash");
                if (!PasswordUtil.verifyPassword(plainPassword, hash)) return null;
                User u = new User();
                u.setUserId(rs.getInt("user_id"));
                u.setUsername(rs.getString("username"));
                u.setRole(rs.getString("role"));
                u.setFullName(rs.getString("full_name"));
                u.setFacilityName(rs.getString("facility_name"));
                u.setActive(rs.getBoolean("active"));
                return u;
            }
        }
    }

    public int getIntSetting(String key, int fallback) throws SQLException {
        String sql = "SELECT setting_value FROM system_settings WHERE setting_key = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Integer.parseInt(rs.getString(1)) : fallback;
            }
        }
    }

    public List<User> findAll() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT user_id, username, role, full_name, facility_name, active FROM users ORDER BY user_id";
        try (Connection c = DatabaseConfig.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                User u = new User();
                u.setUserId(rs.getInt("user_id"));
                u.setUsername(rs.getString("username"));
                u.setRole(rs.getString("role"));
                u.setFullName(rs.getString("full_name"));
                u.setFacilityName(rs.getString("facility_name"));
                u.setActive(rs.getBoolean("active"));
                list.add(u);
            }
        }
        return list;
    }
}
