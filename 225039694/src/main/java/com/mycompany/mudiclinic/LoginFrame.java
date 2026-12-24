package com.mycompany.mudiclinic;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JRadioButton rbStaff, rbDoctor;
    private JButton btnLogin;
    private UserDAO userDAO;

    public LoginFrame() {
        userDAO = new UserDAO();
        setTitle("MUDI CLINIC - Login");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- HEADER ---
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(14, 124, 123));
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("MUDI CLINIC");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Appointment & Records System");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(Color.WHITE);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        headerPanel.add(lblTitle);
        headerPanel.add(lblSub);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // --- FORM PANEL ---
        JPanel formPanel = new JPanel();
        formPanel.setLayout(null);
        formPanel.setBackground(new Color(244, 246, 248));

        JLabel lblUser = new JLabel("Username:");
        lblUser.setBounds(50, 30, 100, 25);
        txtUsername = new JTextField();
        txtUsername.setBounds(150, 30, 180, 25);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(50, 70, 100, 25);
        txtPassword = new JPasswordField();
        txtPassword.setBounds(150, 70, 180, 25);

        JLabel lblRole = new JLabel("Login as:");
        lblRole.setBounds(50, 110, 100, 25);

        rbStaff = new JRadioButton("Clinic Staff");
        rbStaff.setBackground(new Color(244, 246, 248));
        rbStaff.setBounds(150, 110, 100, 25);
        rbStaff.setSelected(true);

        rbDoctor = new JRadioButton("Doctor");
        rbDoctor.setBackground(new Color(244, 246, 248));
        rbDoctor.setBounds(250, 110, 100, 25);

        ButtonGroup roleGroup = new ButtonGroup();
        roleGroup.add(rbStaff);
        roleGroup.add(rbDoctor);

        btnLogin = new JButton("LOGIN");
        btnLogin.setBounds(150, 160, 180, 35);
        btnLogin.setBackground(new Color(14, 124, 123));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setFocusPainted(false);

        formPanel.add(lblUser);
        formPanel.add(txtUsername);
        formPanel.add(lblPass);
        formPanel.add(txtPassword);
        formPanel.add(lblRole);
        formPanel.add(rbStaff);
        formPanel.add(rbDoctor);
        formPanel.add(btnLogin);

        // --- FOOTER ---
        JLabel lblFooter = new JLabel("© 2025 MUDI CLINIC", SwingConstants.CENTER);
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFooter.setForeground(Color.GRAY);
        lblFooter.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        // --- ADD TO FRAME ---
        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(lblFooter, BorderLayout.SOUTH);

        // --- LOGIN BUTTON ACTION ---
        btnLogin.addActionListener((ActionEvent e) -> {
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());
            String role = rbStaff.isSelected() ? "STAFF" : "DOCTOR";

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String result = userDAO.authenticate(username, password, role);

            if (result.equals("SUCCESS")) {
                this.dispose();
                if (role.equals("STAFF")) {
                    new StaffDashboard().setVisible(true);
                } else {
                    int docId = userDAO.getDoctorId(username);
                    String docName = userDAO.getDoctorName(docId);
                    new DoctorDashboard(docId, docName).setVisible(true);
                }
            } else if (result.equals("ROLE_MISMATCH")) {
                JOptionPane.showMessageDialog(this, "This account is not registered as a " + role, "Access Denied", JOptionPane.ERROR_MESSAGE);
            } else if (result.equals("INVALID_CREDENTIALS")) {
                JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Database connection error.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}