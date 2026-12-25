
package com.librarysystem.dao;

import com.librarysystem.database.DBconnection;
import com.librarysystem.database.DBconnection;
import com.librarysystem.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    // Create a new user
    // First account = Administrator
    // All following accounts = Librarian
    public boolean createUser(User user) {

        String checksql = "SELECT COUNT(*) FROM users";
        String insertsql = "INSERT INTO users (username, password, role) "
                         + "VALUES (?, ?, ?)";

        try (Connection con = DBconnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                String role;

                try (PreparedStatement check = con.prepareStatement(checksql);
                     ResultSet rs = check.executeQuery()) {

                    rs.next();

                    if (rs.getInt(1) == 0) {
                        role = "Administrator";
                    } else {
                        role = "Librarian";
                    }
                }

                try (PreparedStatement pst = con.prepareStatement(insertsql)) {

                    pst.setString(1, user.getUsername());
                    pst.setString(2, user.getPassword());
                    pst.setString(3, role);

                    pst.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Error creating user: " + e.getMessage());
            return false;
        }
    }

    // Check whether username already exists
    public boolean usernameExists(String username) {

        String sql = "SELECT user_id FROM users WHERE username = ?";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, username);

            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            System.out.println("Error checking username: " + e.getMessage());
            return false;
        }
    }

    // Find user using username
    public User getUserByUsername(String username) {

        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, username);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding user: " + e.getMessage());
        }

        return null;
    }

    // Update user password
    public boolean updatePassword(int userid, String hashedpassword) {

        String sql = "UPDATE users SET password = ? WHERE user_id = ?";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, hashedpassword);
            pst.setInt(2, userid);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating password: " + e.getMessage());
            return false;
        }
    }

    // Find user using user ID
    public User getUserById(int userid) {

        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, userid);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding user: " + e.getMessage());
        }

        return null;
    }
}
