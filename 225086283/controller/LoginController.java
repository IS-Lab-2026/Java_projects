package com.studentclearance.controller;

import com.studentclearance.view.LoginView;
import com.studentclearance.model.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;

public class LoginController {

    private LoginView view;

    public LoginController(LoginView view) {
        this.view = view;
        this.view.setLoginAction(e -> login());
    }

    private void login() {

        String username = view.getUsername();
        String password = view.getPassword();

        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, username);
            pst.setString(2, password);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {

                String role = rs.getString("role");

                JOptionPane.showMessageDialog(view,
                        "Login successful! Welcome " + username
                        + "\nYour role is: " + role);

            } else {

                JOptionPane.showMessageDialog(view,
                        "Invalid username or password!");

            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(view,
                    "Database error: " + e.getMessage());
        }
    }
}