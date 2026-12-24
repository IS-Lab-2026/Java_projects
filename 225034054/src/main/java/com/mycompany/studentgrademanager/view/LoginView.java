package com.mycompany.studentgrademanager.view;

import com.mycompany.studentgrademanager.controller.LoginController;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class LoginView extends JFrame {

    private final JComboBox<String> comboRole = new JComboBox<>(new String[]{"STUDENT", "LECTURER", "ADMIN"});
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JButton btnLogin = new JButton("Sign In");
    private final JLabel lblStatus = new JLabel("", SwingConstants.CENTER);

    public LoginView() {
        setTitle("Student Grade Manager - Portal Login");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("Student Grade Manager", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitle.setBounds(30, 20, 340, 30);
        add(lblTitle);

        JLabel lblPortal = new JLabel("Select Portal:");
        lblPortal.setBounds(45, 60, 150, 22);
        add(lblPortal);

        comboRole.setBounds(45, 83, 300, 30);
        add(comboRole);

        JLabel lblUser = new JLabel("Username / Reg No:");
        lblUser.setBounds(45, 125, 150, 22);
        add(lblUser);
        txtUsername.setBounds(45, 148, 300, 30);
        add(txtUsername);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(45, 185, 150, 22);
        add(lblPass);
        txtPassword.setBounds(45, 208, 300, 30);
        add(txtPassword);

        btnLogin.setBounds(45, 255, 300, 34);
        btnLogin.setBackground(new Color(30, 64, 175));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        add(btnLogin);

        lblStatus.setBounds(30, 300, 340, 20);
        lblStatus.setForeground(new Color(185, 28, 28));
        add(lblStatus);

        getRootPane().setDefaultButton(btnLogin);
    }

    public String getSelectedRole() { return (String) comboRole.getSelectedItem(); }
    public String getUsernameInput() { return txtUsername.getText().trim(); }
    public String getPasswordInput() { return new String(txtPassword.getPassword()); }
    public JButton getLoginButton() { return btnLogin; }
    
    public void setUsernameInput(String username) { txtUsername.setText(username); }

    public void setStatusMessage(String message, boolean error) {
        lblStatus.setForeground(error ? new Color(185, 28, 28) : new Color(21, 128, 61));
        lblStatus.setText(message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginView view = new LoginView();
            new LoginController(view);
            view.setVisible(true);
        });
    }
}