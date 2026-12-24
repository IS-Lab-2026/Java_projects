/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.*;

public class login extends JFrame {

    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JButton loginButton;
    private final JButton createAccountButton;

    public login() {

        setTitle("WaterWatch - Login");
        setSize(500, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(
                20, 30, 25, 30
        ));

        JLabel title = new JLabel(
                "WaterWatch Login", SwingConstants.CENTER
        );
        title.setFont(new Font("Tahoma", Font.BOLD, 22));

        JLabel subtitle = new JLabel(
                "Community Water Monitoring System",
                SwingConstants.CENTER
        );
        subtitle.setFont(new Font("Tahoma", Font.PLAIN, 12));

        JPanel heading = new JPanel(new BorderLayout(5, 5));
        heading.add(title, BorderLayout.CENTER);
        heading.add(subtitle, BorderLayout.SOUTH);

        mainPanel.add(heading, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(9, 8, 9, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Tahoma", Font.BOLD, 13));

        usernameField = new JTextField(18);
        usernameField.setPreferredSize(new Dimension(200, 32));

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Tahoma", Font.BOLD, 13));

        passwordField = new JPasswordField(18);
        passwordField.setPreferredSize(new Dimension(200, 32));

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(usernameLabel, gbc);

        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Tahoma", Font.BOLD, 13));
        loginButton.setPreferredSize(new Dimension(200, 35));

        gbc.gridx = 1;
        gbc.gridy = 2;
        formPanel.add(loginButton, gbc);

        createAccountButton = new JButton("Create Account");
        createAccountButton.setFont(new Font("Tahoma", Font.PLAIN, 12));

        gbc.gridx = 1;
        gbc.gridy = 3;
        formPanel.add(createAccountButton, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        add(mainPanel);

        getRootPane().setDefaultButton(loginButton);
    }

    public String getUsername() {
        return usernameField.getText().trim();
    }

    public String getPassword() {
        return new String(passwordField.getPassword());
    }

    public JButton getLoginButton() {
        return loginButton;
    }

    public JButton getCreateAccountButton() {
        return createAccountButton;
    }
}
