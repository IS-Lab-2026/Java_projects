
package com.profitline.dao;

import com.profitline.config.Database;
import com.profitline.model.*;

import java.sql.*;
import java.util.*;

public class UserDAO {

    public User findByUsername(String username) throws SQLException {

        String sql = """
            SELECT id, full_name, username, role
            FROM users WHERE username=? AND active=TRUE
        """;

        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setString(1, username);

            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return new User(r.getInt("id"),
                            r.getString("full_name"),
                            r.getString("username"),
                            UserRole.valueOf(r.getString("role")));
                }
            }
        }
        return null;
    }

    public String getPasswordHash(String username) throws SQLException {

        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement(
                     "SELECT password_hash FROM users WHERE username=? AND active=TRUE")) {

            p.setString(1, username);

            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getString(1) : null;
            }
        }
    }

    public boolean ownerExists() throws SQLException {

        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement(
                     "SELECT EXISTS(SELECT 1 FROM users WHERE role='OWNER')");
             ResultSet r = p.executeQuery()) {
            return r.next() && r.getBoolean(1);
        }
    }

    public void createInitialOwner(String name, String username,
                                   String hash) throws SQLException {

        String sql = """
            INSERT INTO users(full_name,username,password_hash,role)
            SELECT ?,?,?, 'OWNER'
            WHERE NOT EXISTS(SELECT 1 FROM users WHERE role='OWNER')
        """;

        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setString(1, name);
            p.setString(2, username);
            p.setString(3, hash);

            if (p.executeUpdate() != 1)
                throw new SQLException("Owner account already exists.");
        }
    }

    public void createUser(String name, String username,
                           String hash, UserRole role) throws SQLException {

        if (role == UserRole.OWNER)
            throw new IllegalArgumentException(
                    "Only the initial Owner account is supported.");

        String sql = """
            INSERT INTO users(full_name,username,password_hash,role)
            VALUES(?,?,?,?)
        """;

        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setString(1, name);
            p.setString(2, username);
            p.setString(3, hash);
            p.setString(4, role.name());
            p.executeUpdate();
        }
    }

    public List<User> findAll() throws SQLException {

        List<User> users = new ArrayList<>();

        String sql = """
            SELECT id,full_name,username,role
            FROM users WHERE active=TRUE ORDER BY id
        """;

        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {

            while (r.next()) {
                users.add(new User(r.getInt("id"),
                        r.getString("full_name"),
                        r.getString("username"),
                        UserRole.valueOf(r.getString("role"))));
            }
        }
        return users;
    }

    public void deactivateUser(int id) throws SQLException {

        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement(
                     "UPDATE users SET active=FALSE WHERE id=? AND role<>'OWNER'")) {

            p.setInt(1, id);
            p.executeUpdate();
        }
    }

    public void logActivity(int id, String action,
                            String details) throws SQLException {

        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement("""
                INSERT INTO audit_logs(user_id,action,details)
                VALUES(?,?,?)
             """)) {

            p.setInt(1, id);
            p.setString(2, action);
            p.setString(3, details);
            p.executeUpdate();
        }
    }
}
