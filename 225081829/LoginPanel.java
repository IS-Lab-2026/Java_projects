package com.mycompany.bizztrack;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginPanel extends JPanel {

    public LoginPanel(Runnable onLoginSuccess, Runnable onGoToRegister) {
        setLayout(new GridLayout(4, 2, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(100, 100, 100, 100));

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");

        add(new JLabel("BIZTRACK LOGIN"));
        add(new JLabel(""));

        add(new JLabel("Username:"));
        add(usernameField);

        add(new JLabel("Password:"));
        add(passwordField);

        add(registerButton);
        add(loginButton);

        loginButton.addActionListener(e -> {
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword());

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter username and password.");
                return;
            }

            try {
                if (DatabaseManager.authenticateUser(user, pass)) {
                    passwordField.setText("");
                    JOptionPane.showMessageDialog(this, "Login Successful!");
                    onLoginSuccess.run();
                } else {
                    JOptionPane.showMessageDialog(this, "Incorrect Username or Password!");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        });

        registerButton.addActionListener(e -> {
            usernameField.setText("");
            passwordField.setText("");
            onGoToRegister.run();
        });
    }
}
