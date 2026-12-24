package com.mycompany.studentgrademanager.controller;

import com.mycompany.studentgrademanager.dao.DBConnection;
import com.mycompany.studentgrademanager.model.User;
import com.mycompany.studentgrademanager.view.DashboardView;
import com.mycompany.studentgrademanager.view.LoginView;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class LoginController {

    private final LoginView loginView;

    public LoginController(LoginView loginView) {
        this.loginView = loginView;
        initController();
    }

    private void initController() {
        loginView.getLoginButton().addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String username = loginView.getUsernameInput();
        String password = loginView.getPasswordInput();
        String selectedRole = loginView.getSelectedRole();

        if (username.isEmpty() || password.isEmpty()) {
            loginView.setStatusMessage("Please enter both username and password.", true);
            return;
        }

        User authenticatedUser = authenticate(username, password, selectedRole);

        if (authenticatedUser == null) {
            loginView.setStatusMessage("Invalid credentials for " + selectedRole + " portal.", true);
            return;
        }

        loginView.dispose();
        SwingUtilities.invokeLater(() -> {
            DashboardView dashboard = new DashboardView(authenticatedUser);
            dashboard.setVisible(true);
        });
    }

    private User authenticate(String username, String password, String selectedRole) {
        String hashedInput = PasswordUtil.hashPassword(password);
        String sql = "SELECT user_id, username, role FROM users WHERE username = ? AND password_hash = ? AND role = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            stmt.setString(2, hashedInput);
            stmt.setString(3, selectedRole);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("user_id"), rs.getString("username"), hashedInput, rs.getString("role"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(loginView, "Database error during login:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }
}