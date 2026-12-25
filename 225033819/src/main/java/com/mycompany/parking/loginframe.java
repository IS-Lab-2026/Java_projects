package com.mycompany.parking;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.prefs.Preferences;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class loginframe extends JFrame {

    private static final Color NAVY = new Color(8, 53, 130);
    private static final Color NAVY_HOVER = new Color(15, 72, 168);
    private static final Color SECONDARY_BG = new Color(226, 232, 240);
    private static final Color SECONDARY_FG = new Color(15, 23, 42);
    private static final Color BG_LIGHT = new Color(241, 245, 249);
    private static final Color BORDER_GRAY = new Color(203, 213, 225);

    private static final Dimension FRAME_SIZE = new Dimension(1000, 800);
    private static final Dimension CARD_SIZE = new Dimension(520, 430);
    private static final Dimension FIELD_SIZE = new Dimension(270, 38);
    private static final Dimension PRIMARY_BTN_SIZE = new Dimension(190, 42);
    private static final Dimension SECONDARY_BTN_SIZE = new Dimension(155, 42);

    private static final Preferences PREFS = Preferences.userNodeForPackage(loginframe.class);
    private static final String KEY_HAS_REGISTERED = "hasRegisteredAccount";

    private final CardLayout authLayout = new CardLayout();
    private final JPanel authCardPanel = new JPanel(authLayout);

    // Login fields
    private JTextField txtLoginUser;
    private JPasswordField txtLoginPass;
    private JLabel lblLoginStatus;

    // Register fields
    private JTextField txtRegFullName;
    private JTextField txtRegUser;
    private JPasswordField txtRegPass;
    private JPasswordField txtRegConfirmPass;
    private JLabel lblRegStatus;

    public loginframe() {
        this(hasRegisteredBefore() ? "LOGIN" : "REGISTER");
    }

    public loginframe(String initialCard) {
        setTitle("PARKEASE - Login & Register");
        setSize(FRAME_SIZE);
        setPreferredSize(FRAME_SIZE);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initUI();

        String target = "REGISTER".equalsIgnoreCase(initialCard) ? "REGISTER" : "LOGIN";
        authLayout.show(authCardPanel, target);
    }

    public static boolean hasRegisteredBefore() {
        return PREFS.getBoolean(KEY_HAS_REGISTERED, false);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(BG_LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));

        // Top Banner matching PARKEASE header style
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JLabel lblTitle = new JLabel("PARKEASE", SwingConstants.CENTER);
        lblTitle.setAlignmentX(CENTER_ALIGNMENT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Parking Management System • Attendant Portal", SwingConstants.CENTER);
        lblSubtitle.setAlignmentX(CENTER_ALIGNMENT);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(203, 213, 225));

        header.add(lblTitle);
        header.add(Box.createVerticalStrut(6));
        header.add(lblSubtitle);
        root.add(header, BorderLayout.NORTH);

        // Centered Card Wrapper inside full-size window
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        authCardPanel.setOpaque(false);
        authCardPanel.setPreferredSize(CARD_SIZE);
        authCardPanel.add(createLoginPanel(), "LOGIN");
        authCardPanel.add(createRegisterPanel(), "REGISTER");

        centerWrapper.add(authCardPanel);
        root.add(centerWrapper, BorderLayout.CENTER);

        JLabel lblHint = new JLabel(
                "First-time registration opens Dashboard directly; returning visits require Login.",
                SwingConstants.CENTER
        );
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblHint.setForeground(new Color(100, 116, 139));
        root.add(lblHint, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JTextField createMediumTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(FIELD_SIZE);
        field.setMinimumSize(FIELD_SIZE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(148, 163, 184), 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return field;
    }

    private JPasswordField createMediumPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(FIELD_SIZE);
        field.setMinimumSize(FIELD_SIZE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(148, 163, 184), 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return field;
    }

    private JButton createPrimaryButton(String text, Dimension size) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(NAVY);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(size);
        btn.setMinimumSize(size);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createSecondaryButton(String text, Dimension size) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(SECONDARY_BG);
        btn.setForeground(SECONDARY_FG);
        btn.setPreferredSize(size);
        btn.setMinimumSize(size);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(148, 163, 184), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel createLoginPanel() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1, true),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridwidth = 2;

        JLabel heading = new JLabel("Sign In", SwingConstants.LEFT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(NAVY);
        gbc.gridy = 0;
        card.add(heading, gbc);

        txtLoginUser = createMediumTextField();
        txtLoginPass = createMediumPasswordField();

        JLabel lblUser = new JLabel("Username:");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUser.setForeground(SECONDARY_FG);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPass.setForeground(SECONDARY_FG);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        card.add(lblUser, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(txtLoginUser, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        card.add(lblPass, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(txtLoginPass, gbc);

        lblLoginStatus = new JLabel(" ");
        lblLoginStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblLoginStatus.setForeground(new Color(185, 28, 28));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        card.add(lblLoginStatus, gbc);

        JButton btnSwitchToRegister = createSecondaryButton("Register Account", SECONDARY_BTN_SIZE);
        btnSwitchToRegister.addActionListener(e -> {
            lblRegStatus.setText(" ");
            authLayout.show(authCardPanel, "REGISTER");
        });

        JButton btnLogin = createPrimaryButton("Login", PRIMARY_BTN_SIZE);
        btnLogin.addActionListener(e -> handleLogin());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actions.setOpaque(false);
        actions.add(btnSwitchToRegister);
        actions.add(btnLogin);

        gbc.gridy = 4;
        card.add(actions, gbc);

        txtLoginPass.addActionListener(e -> handleLogin());

        return card;
    }

    private JPanel createRegisterPanel() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1, true),
                BorderFactory.createEmptyBorder(20, 28, 20, 28)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridwidth = 2;

        JLabel heading = new JLabel("Register Account", SwingConstants.LEFT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(NAVY);
        gbc.gridy = 0;
        card.add(heading, gbc);

        txtRegFullName = createMediumTextField();
        txtRegUser = createMediumTextField();
        txtRegPass = createMediumPasswordField();
        txtRegConfirmPass = createMediumPasswordField();

        addRow(card, gbc, 1, "Full Name:", txtRegFullName);
        addRow(card, gbc, 2, "Username:", txtRegUser);
        addRow(card, gbc, 3, "Password:", txtRegPass);
        addRow(card, gbc, 4, "Confirm Pass:", txtRegConfirmPass);

        lblRegStatus = new JLabel(" ");
        lblRegStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblRegStatus.setForeground(new Color(185, 28, 28));
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        card.add(lblRegStatus, gbc);

        JButton btnBackToLogin = createSecondaryButton("Back to Login", SECONDARY_BTN_SIZE);
        btnBackToLogin.addActionListener(e -> {
            lblLoginStatus.setText(" ");
            authLayout.show(authCardPanel, "LOGIN");
        });

        JButton btnRegister = createPrimaryButton("Register ", new Dimension(205, 42));
        btnRegister.addActionListener(e -> handleRegister());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actions.setOpaque(false);
        actions.add(btnBackToLogin);
        actions.add(btnRegister);

        gbc.gridy = 6;
        card.add(actions, gbc);

        return card;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(SECONDARY_FG);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void openMainDashboard(String displayName) {
        maindashboardframe main = new maindashboardframe();
        main.setAttendantName(displayName);
        main.setLocationRelativeTo(this);
        main.setVisible(true);
        this.dispose();
    }

    private boolean usernameExistsInDb(String user) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, user);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void handleLogin() {
        String user = txtLoginUser.getText().trim().toLowerCase();
        String pass = new String(txtLoginPass.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            lblLoginStatus.setForeground(new Color(185, 28, 28));
            lblLoginStatus.setText("Enter both username and password.");
            return;
        }

        String sql = "SELECT full_name, username FROM users WHERE username = ? AND password = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, user);
            pst.setString(2, pass);

            try (ResultSet rs = pst.executeQuery()) {
                if (!rs.next()) {
                    lblLoginStatus.setForeground(new Color(185, 28, 28));
                    lblLoginStatus.setText("Invalid username or password.");
                    return;
                }

                String fullName = rs.getString("full_name");
                String username = rs.getString("username");
                PREFS.putBoolean(KEY_HAS_REGISTERED, true);
                openMainDashboard((fullName != null && !fullName.isBlank()) ? fullName : username);
            }
        } catch (SQLException ex) {
            lblLoginStatus.setForeground(new Color(185, 28, 28));
            lblLoginStatus.setText("Database error: " + ex.getMessage());
        }
    }

    private void handleRegister() {
        String fullName = txtRegFullName.getText().trim();
        String user = txtRegUser.getText().trim().toLowerCase();
        String pass = new String(txtRegPass.getPassword());
        String confirm = new String(txtRegConfirmPass.getPassword());

        if (fullName.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            lblRegStatus.setForeground(new Color(185, 28, 28));
            lblRegStatus.setText("Fill in Full Name, Username, and Password.");
            return;
        }
        if (!pass.equals(confirm)) {
            lblRegStatus.setForeground(new Color(185, 28, 28));
            lblRegStatus.setText("Passwords do not match.");
            return;
        }

        try {
            if (usernameExistsInDb(user)) {
                lblRegStatus.setForeground(new Color(185, 28, 28));
                lblRegStatus.setText("Username already exists. Please use Login.");
                return;
            }

            String insertSql = "INSERT INTO users (full_name, username, password) VALUES (?, ?, ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(insertSql)) {
                pst.setString(1, fullName);
                pst.setString(2, user);
                pst.setString(3, pass);
                pst.executeUpdate();
            }
        } catch (SQLException ex) {
            lblRegStatus.setForeground(new Color(185, 28, 28));
            lblRegStatus.setText("Database error: " + ex.getMessage());
            return;
        }

        PREFS.putBoolean(KEY_HAS_REGISTERED, true);
        JOptionPane.showMessageDialog(
                this,
                "Welcome, " + fullName + "! Your account is registered.",
                "Registration Complete",
                JOptionPane.INFORMATION_MESSAGE
        );
        openMainDashboard(fullName);
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new loginframe().setVisible(true));
    }
}