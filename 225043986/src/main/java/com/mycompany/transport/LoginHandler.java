package com.mycompany.transport;

import java.awt.Window;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class LoginHandler {

    public static boolean handleRegister(String firstName, String lastName, String email,
                                         String password, String confirmPassword) {
        return handleRegister(firstName, lastName, email, password, confirmPassword, "Passenger");
    }

    public static boolean handleRegister(String firstName, String lastName, String email,
                                         String password, String confirmPassword, String role) {
        String fName = firstName == null ? "" : firstName.trim();
        String lName = lastName == null ? "" : lastName.trim();
        String mail = email == null ? "" : email.trim();
        String pass = password == null ? "" : password.trim();
        String confirm = confirmPassword == null ? "" : confirmPassword.trim();
        String cleanRole = normalizeRole(role);

        if (fName.isEmpty() || lName.isEmpty() || mail.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please fill in all fields.",
                    "Missing Info", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(null, "Passwords do not match.",
                    "Registration Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        String fullName = (fName + " " + lName).trim();
        String username = (fName + "." + lName).toLowerCase().replaceAll("\\s+", "");
        String sql = "INSERT INTO users (username, full_name, email, password_hash, role) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, fullName);
            ps.setString(3, mail);
            ps.setString(4, pass);
            ps.setString(5, cleanRole);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(null, "Registration successful as " + cleanRole + "! Please log in.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            return true;

        } catch (SQLException e) {
            System.err.println("Register SQL error: " + e.getMessage());
            if (e.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(null, "That email or username is already registered.",
                        "Registration Failed", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage(),
                        "Registration Failed", JOptionPane.ERROR_MESSAGE);
            }
            return false;
        }
    }

    public static boolean handleLogin(String name, String password) {
        String cleanName = name == null ? "" : name.trim();
        String cleanPass = password == null ? "" : password.trim();

        if (cleanName.isEmpty() || cleanPass.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter both Name/Email and Password.",
                    "Missing Info", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        String sql = "SELECT username, full_name, role, password_hash FROM users "
                   + "WHERE LOWER(username) = LOWER(?) "
                   + "OR LOWER(email) = LOWER(?) "
                   + "OR LOWER(full_name) = LOWER(?) "
                   + "OR LOWER(username) LIKE LOWER(?) ESCAPE '\\\\' "
                   + "ORDER BY CASE WHEN LOWER(username) = LOWER(?) THEN 0 ELSE 1 END, user_id ASC "
                   + "LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String escapedPrefix = cleanName.replace("\\", "\\\\")
                                          .replace("%", "\\%")
                                          .replace("_", "\\_") + ".%";

            ps.setString(1, cleanName);
            ps.setString(2, cleanName);
            ps.setString(3, cleanName);
            ps.setString(4, escapedPrefix);
            ps.setString(5, cleanName);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedPass = rs.getString("password_hash");
                    if (storedPass != null && storedPass.equals(cleanPass)) {
                        String dbUsername = rs.getString("username");
                        if (dbUsername == null || dbUsername.isBlank()) {
                            dbUsername = rs.getString("full_name");
                        }
                        String rawRole = rs.getString("role");
                        String dbRole = normalizeRole(rawRole);

                        AppContext.getInstance().setSession(dbUsername, dbRole);
                        System.out.println("DEBUG LOGIN -> user=" + dbUsername
                                + ", rawRole=" + rawRole
                                + ", normalizedRole=" + dbRole
                                + ", canAccessBookedForm=" + canAccessBookedForm());

                        JOptionPane.showMessageDialog(null, "Welcome, " + dbUsername + " (" + dbRole + ")!",
                                "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                        return true;
                    }
                }
            }

            JOptionPane.showMessageDialog(null, "Invalid name/email or password.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            return false;

        } catch (SQLException e) {
            System.err.println("Login SQL error: " + e.getMessage());
            JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage(),
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public static boolean isAdmin() {
        String role = AppContext.getInstance().getCurrentRole();
        return role != null && "Admin".equalsIgnoreCase(normalizeRole(role));
    }

    public static boolean canAccessBookedForm() {
        return isAdmin();
    }

    public static boolean openBookedForm(Window currentWindow) {
        if (!canAccessBookedForm()) {
            JOptionPane.showMessageDialog(
                    currentWindow,
                    "Access denied: Booked Passengers is only available to Admin users.",
                    "Permission Denied",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }
        AppContext.getInstance().openBookedForm(currentWindow);
        return true;
    }

    private static String normalizeRole(String role) {
        if (role == null) {
            return "Passenger";
        }
        String trimmed = role.trim();
        if ("admin".equalsIgnoreCase(trimmed)) {
            return "Admin";
        }
        if ("driver".equalsIgnoreCase(trimmed)) {
            return "Driver";
        }
        return "Passenger";
    }
}