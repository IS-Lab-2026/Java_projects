package com.mycompany.studentgrademanager.view;

import com.mycompany.studentgrademanager.controller.PasswordUtil;
import com.mycompany.studentgrademanager.dao.DBConnection;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class RegisterView extends JFrame {

    private final JTextField txtRegNo = new JTextField();
    private final JTextField txtFullName = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JPasswordField txtConfirm = new JPasswordField();
    private final JButton btnSubmit = new JButton("Create Student Account");
    private final JButton btnBack = new JButton("<html><u>Back to Login</u></html>");
    private final JLabel lblStatus = new JLabel("", SwingConstants.CENTER);

    public RegisterView() {
        setTitle("Student Grade Manager - Register");
        setSize(420, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("Create Account", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitle.setBounds(30, 20, 360, 30);
        add(lblTitle);

        JLabel lblRegNo = new JLabel("Registration No:");
        lblRegNo.setBounds(45, 65, 150, 22);
        add(lblRegNo);
        txtRegNo.setBounds(45, 88, 310, 28);
        add(txtRegNo);

        JLabel lblName = new JLabel("Full Name:");
        lblName.setBounds(45, 125, 150, 22);
        add(lblName);
        txtFullName.setBounds(45, 148, 310, 28);
        add(txtFullName);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(45, 185, 150, 22);
        add(lblPass);
        txtPassword.setBounds(45, 208, 310, 28);
        add(txtPassword);

        JLabel lblConfirm = new JLabel("Confirm Password:");
        lblConfirm.setBounds(45, 245, 150, 22);
        add(lblConfirm);
        txtConfirm.setBounds(45, 268, 310, 28);
        add(txtConfirm);

        btnSubmit.setBounds(45, 315, 310, 34);
        btnSubmit.setBackground(new Color(52, 168, 120));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFocusPainted(false);
        btnSubmit.addActionListener(e -> handleRegister());
        add(btnSubmit);

        btnBack.setBounds(135, 365, 130, 25);
        btnBack.setContentAreaFilled(false);
        btnBack.setBorderPainted(false);
        btnBack.setFocusPainted(false);
        btnBack.setForeground(new Color(100, 116, 139));
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.addActionListener(e -> dispose());
        add(btnBack);

        lblStatus.setBounds(30, 395, 360, 20);
        lblStatus.setForeground(new Color(185, 28, 28));
        add(lblStatus);
    }

    private void handleRegister() {
        String regNo = txtRegNo.getText().trim();
        String name = txtFullName.getText().trim();
        String pass = new String(txtPassword.getPassword());
        String confirm = new String(txtConfirm.getPassword());

        if (regNo.isEmpty() || name.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            lblStatus.setText("Please fill in all fields.");
            return;
        }
        if (!pass.equals(confirm)) {
            lblStatus.setText("Passwords do not match.");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String hashed = PasswordUtil.hashPassword(pass);
            int userId = -1;
            
            // 1. Insert into Users table
            String sql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, 'STUDENT')";
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, regNo); 
                stmt.setString(2, hashed); 
                stmt.executeUpdate();
                ResultSet rs = stmt.getGeneratedKeys(); 
                if (rs.next()) userId = rs.getInt(1);
            }
            
            // 2. Insert into Students table
            if (userId != -1) {
                try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO students (reg_no, full_name, user_id) VALUES (?, ?, ?)")) {
                    stmt.setString(1, regNo); 
                    stmt.setString(2, name); 
                    stmt.setInt(3, userId); 
                    stmt.executeUpdate();
                }
            }

            JOptionPane.showMessageDialog(this, "Account created for " + name + "!\nYou can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            
        } catch (Exception ex) {
            lblStatus.setText("Registration failed. Reg No might already exist.");
            ex.printStackTrace();
        }
    }
    
    public String getRegisteredRegNo() {
        return txtRegNo.getText().trim();
    }
}