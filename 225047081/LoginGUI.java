
package gui_is;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class LoginGUI extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JCheckBox showPasswordCheckBox;

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    private final Color BLUE = new Color(25, 65, 125);
    private final Color DARK_BLUE = new Color(17, 45, 90);
    private final Color LIGHT_BLUE = new Color(239, 245, 252);
    private final Color WHITE = Color.WHITE;
    private final Color TEXT = new Color(45, 55, 72);

    private final String[] recoveryQuestions = {
        "What is your favourite colour?",
        "What is the name of your first school?",
        "What is your favourite food?",
        "What city were you born in?",
        "What is your favourite sport?"
    };

    public LoginGUI() {
        initializeGUI();
        SwingUtilities.invokeLater(this::createFirstAdministrator);
    }

    // ================= INITIALIZE GUI =================

    private void initializeGUI() {

        setTitle("Smart Attendance | Account Access");
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.setBackground(WHITE);

        // LEFT PANEL

        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(BLUE);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(75, 45, 55, 45));

        JLabel logo = new JLabel("SMART ATTENDANCE");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 27));
        logo.setForeground(WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel logoSubtitle = new JLabel("STUDENT MANAGEMENT SYSTEM");
        logoSubtitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoSubtitle.setForeground(new Color(205, 222, 245));
        logoSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel welcomeTitle = new JLabel("Welcome Back!");
        welcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcomeTitle.setForeground(WHITE);
        welcomeTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel line = new JLabel("━━━━━━━━━━━━━━━━━━━━━━━━");
        line.setForeground(new Color(120, 170, 225));
        line.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea description = new JTextArea(
                "A smarter way to manage\n"
                + "student attendance and records.\n\n"
                + "Keep track of daily attendance,\n"
                + "manage student information,\n"
                + "and monitor academic participation."
        );

        description.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        description.setForeground(new Color(230, 239, 250));
        description.setBackground(BLUE);
        description.setEditable(false);
        description.setFocusable(false);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);
        description.setBorder(new EmptyBorder(20, 0, 0, 0));

        JLabel securityLabel = new JLabel("SECURE • SIMPLE • EFFICIENT");
        securityLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        securityLabel.setForeground(new Color(190, 215, 245));
        securityLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        leftPanel.add(Box.createVerticalStrut(25));
        leftPanel.add(logo);
        leftPanel.add(Box.createVerticalStrut(8));
        leftPanel.add(logoSubtitle);
        leftPanel.add(Box.createVerticalStrut(100));
        leftPanel.add(welcomeTitle);
        leftPanel.add(Box.createVerticalStrut(15));
        leftPanel.add(line);
        leftPanel.add(description);
        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(securityLabel);

        // RIGHT PANEL

        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(LIGHT_BLUE);
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(new EmptyBorder(55, 65, 35, 65));

        JLabel loginTitle = new JLabel("Account Login");
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 30));
        loginTitle.setForeground(DARK_BLUE);
        loginTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel instruction = new JLabel(
                "Please enter your credentials to access the system."
        );
        instruction.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        instruction.setForeground(new Color(100, 110, 125));
        instruction.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel usernameLabel = createLabel("USERNAME");

        usernameField = new JTextField();
        styleInput(usernameField);

        JLabel passwordLabel = createLabel("PASSWORD");

        passwordField = new JPasswordField();
        styleInput(passwordField);

        showPasswordCheckBox = new JCheckBox("Show password");
        showPasswordCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPasswordCheckBox.setForeground(TEXT);
        showPasswordCheckBox.setBackground(LIGHT_BLUE);
        showPasswordCheckBox.setFocusPainted(false);
        showPasswordCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        showPasswordCheckBox.addActionListener(e -> {
            passwordField.setEchoChar(
                    showPasswordCheckBox.isSelected()
                            ? (char) 0 : '\u2022'
            );
        });

        JButton loginButton = createButton(
                "LOGIN TO SYSTEM",
                new Color(25, 105, 190),
                WHITE
        );
        loginButton.addActionListener(e -> login());

        JButton registerButton = createButton(
                "REGISTER LECTURER ACCOUNT",
                new Color(32, 145, 100),
                WHITE
        );
        registerButton.addActionListener(e -> registerUser());

        JButton forgotButton = createButton(
                "FORGOT PASSWORD?",
                new Color(85, 100, 125),
                WHITE
        );
        forgotButton.addActionListener(e -> forgotPassword());

        JButton backButton = createButton(
                "BACK TO WELCOME PAGE",
                new Color(225, 231, 239),
                DARK_BLUE
        );
        backButton.addActionListener(e -> {
            new WelcomeGUI().setVisible(true);
            dispose();
        });

        JLabel footer = new JLabel(
                "Smart Student Attendance Management System"
        );
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setForeground(new Color(120, 130, 145));
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        rightPanel.add(loginTitle);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(instruction);
        rightPanel.add(Box.createVerticalStrut(35));
        rightPanel.add(usernameLabel);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(usernameField);
        rightPanel.add(Box.createVerticalStrut(20));
        rightPanel.add(passwordLabel);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(passwordField);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(showPasswordCheckBox);
        rightPanel.add(Box.createVerticalStrut(22));
        rightPanel.add(loginButton);
        rightPanel.add(Box.createVerticalStrut(13));
        rightPanel.add(registerButton);
        rightPanel.add(Box.createVerticalStrut(13));
        rightPanel.add(forgotButton);
        rightPanel.add(Box.createVerticalStrut(13));
        rightPanel.add(backButton);
        rightPanel.add(Box.createVerticalGlue());
        rightPanel.add(footer);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);

        add(mainPanel);

        getRootPane().setDefaultButton(loginButton);
    }

    // ================= LABEL DESIGN =================

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(DARK_BLUE);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    // ================= INPUT DESIGN =================

    private void styleInput(JTextField field) {

        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setForeground(TEXT);
        field.setBackground(WHITE);
        field.setCaretColor(BLUE);

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(195, 207, 222), 1
                ),
                new EmptyBorder(8, 12, 8, 12)
        ));

        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    // ================= BUTTON DESIGN =================

    private JButton createButton(
            String text,
            Color background,
            Color foreground
    ) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setPreferredSize(new Dimension(300, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        Color originalColor = background;

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(originalColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(originalColor);
            }
        });

        return button;
    }

    // ================= PASSWORD HASHING =================

    private String hashPassword(char[] password) throws Exception {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password, salt, ITERATIONS, KEY_LENGTH
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return ITERATIONS + ":"
                    + Base64.getEncoder().encodeToString(salt) + ":"
                    + Base64.getEncoder().encodeToString(hash);

        } finally {
            spec.clearPassword();
        }
    }

    // ================= PASSWORD VERIFICATION =================

    private boolean verifyPassword(
            char[] password,
            String storedPassword
    ) throws Exception {

        if (storedPassword == null) {
            return false;
        }

        String[] parts = storedPassword.split(":");

        if (parts.length != 3) {
            return false;
        }

        int iterations = Integer.parseInt(parts[0]);

        byte[] salt = Base64.getDecoder().decode(parts[1]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[2]);

        PBEKeySpec spec = new PBEKeySpec(
                password,
                salt,
                iterations,
                expectedHash.length * 8
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] actualHash =
                    factory.generateSecret(spec).getEncoded();

            try {
                return java.security.MessageDigest.isEqual(
                        expectedHash, actualHash
                );
            } finally {
                Arrays.fill(actualHash, (byte) 0);
            }

        } finally {
            spec.clearPassword();
        }
    }

    // ================= FIRST ADMINISTRATOR =================

    private void createFirstAdministrator() {

        String sql = "SELECT COUNT(*) FROM users";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            if (rs.next() && rs.getInt(1) == 0) {

                JTextField username = new JTextField();
                JPasswordField password = new JPasswordField();
                JPasswordField confirm = new JPasswordField();

                JComboBox<String> question =
                        new JComboBox<>(recoveryQuestions);

                JTextField answer = new JTextField();

                Object[] fields = {
                    "Administrator Username:", username,
                    "Password (minimum 8 characters):", password,
                    "Confirm Password:", confirm,
                    "Recovery Question:", question,
                    "Recovery Answer:", answer
                };

                int result = JOptionPane.showConfirmDialog(
                        this,
                        fields,
                        "Create First Administrator",
                        JOptionPane.OK_CANCEL_OPTION
                );

                if (result != JOptionPane.OK_OPTION) {
                    return;
                }

                char[] p = password.getPassword();
                char[] c = confirm.getPassword();

                try {

                    String name = username.getText().trim();
                    String recoveryAnswer = answer.getText().trim();

                    if (name.isEmpty()
                            || recoveryAnswer.isEmpty()
                            || p.length < 8
                            || !Arrays.equals(p, c)) {

                        showError(
                                "Please provide valid information. "
                                + "Passwords must match and contain "
                                + "at least 8 characters."
                        );
                        return;
                    }

                    String insertSQL =
                            "INSERT INTO users "
                            + "(username, password_hash, role, "
                            + "recovery_question, recovery_answer_hash) "
                            + "VALUES (?, ?, 'ADMIN', ?, ?)";

                    try (PreparedStatement insert =
                            conn.prepareStatement(insertSQL)) {

                        insert.setString(1, name);
                        insert.setString(2, hashPassword(p));
                        insert.setString(
                                3,
                                (String) question.getSelectedItem()
                        );

                        char[] recoveryChars =
                                recoveryAnswer.toLowerCase().toCharArray();

                        try {
                            insert.setString(
                                    4, hashPassword(recoveryChars)
                            );
                        } finally {
                            Arrays.fill(recoveryChars, '\0');
                        }

                        insert.executeUpdate();

                        JOptionPane.showMessageDialog(
                                this,
                                "Administrator account created successfully!"
                        );
                    }

                } finally {
                    Arrays.fill(p, '\0');
                    Arrays.fill(c, '\0');
                }
            }

        } catch (Exception ex) {
            showError(
                    "Administrator setup failed:\n" + ex.getMessage()
            );
        }
    }

    // ================= ADMINISTRATOR VERIFICATION =================

    private boolean verifyAdministrator() {

        JTextField adminUsername = new JTextField();
        JPasswordField adminPassword = new JPasswordField();

        Object[] fields = {
            "Administrator Username:", adminUsername,
            "Administrator Password:", adminPassword
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Administrator Authorization Required",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return false;
        }

        String username = adminUsername.getText().trim();
        char[] password = adminPassword.getPassword();

        if (username.isEmpty() || password.length == 0) {
            Arrays.fill(password, '\0');
            showError("Administrator credentials are required.");
            return false;
        }

        String sql =
                "SELECT password_hash, role FROM users "
                + "WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, username);

            try (ResultSet rs = pst.executeQuery()) {

                if (!rs.next()) {
                    showError("Invalid administrator credentials.");
                    return false;
                }

                String role = rs.getString("role");
                String storedHash = rs.getString("password_hash");

                if (!"ADMIN".equalsIgnoreCase(role)) {
                    showError(
                            "Only an Administrator can create lecturer accounts."
                    );
                    return false;
                }

                if (!verifyPassword(password, storedHash)) {
                    showError("Invalid administrator credentials.");
                    return false;
                }

                return true;
            }

        } catch (Exception ex) {

            showError(
                    "Administrator verification failed:\n"
                    + ex.getMessage()
            );

            return false;

        } finally {
            Arrays.fill(password, '\0');
        }
    }

    // ================= REGISTER LECTURER =================

    private void registerUser() {

        // Only an authenticated administrator can authorize registration.
        if (!verifyAdministrator()) {
            return;
        }

        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        JPasswordField confirm = new JPasswordField();

        JComboBox<String> question =
                new JComboBox<>(recoveryQuestions);

        JTextField answer = new JTextField();

        Object[] fields = {
            "Lecturer Username:", username,
            "Choose Password (minimum 8 characters):", password,
            "Confirm Password:", confirm,
            "Recovery Question:", question,
            "Recovery Answer:", answer
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Create Lecturer Account",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = username.getText().trim();
        String recoveryAnswer = answer.getText().trim();

        char[] p = password.getPassword();
        char[] c = confirm.getPassword();

        try {

            if (name.isEmpty() || recoveryAnswer.isEmpty()) {
                showError("All fields are required.");
                return;
            }

            if (p.length < 8) {
                showError(
                        "Password must contain at least 8 characters."
                );
                return;
            }

            if (!Arrays.equals(p, c)) {
                showError("Passwords do not match.");
                return;
            }

            String insertSQL =
                    "INSERT INTO users "
                    + "(username, password_hash, role, "
                    + "recovery_question, recovery_answer_hash) "
                    + "VALUES (?, ?, 'LECTURER', ?, ?)";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement insert =
                         conn.prepareStatement(insertSQL)) {

                insert.setString(1, name);
                insert.setString(2, hashPassword(p));
                insert.setString(
                        3,
                        (String) question.getSelectedItem()
                );

                char[] recoveryChars =
                        recoveryAnswer.toLowerCase().toCharArray();

                try {
                    insert.setString(
                            4, hashPassword(recoveryChars)
                    );
                } finally {
                    Arrays.fill(recoveryChars, '\0');
                }

                insert.executeUpdate();

                JOptionPane.showMessageDialog(
                        this,
                        "Lecturer account created successfully!\n"
                        + "The lecturer can now log in.",
                        "Registration Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                usernameField.setText(name);
                passwordField.setText("");
            }

        } catch (java.sql.SQLIntegrityConstraintViolationException ex) {

            showError(
                    "This username already exists. "
                    + "Please choose another username."
            );

        } catch (Exception ex) {

            showError("Registration failed:\n" + ex.getMessage());

        } finally {

            Arrays.fill(p, '\0');
            Arrays.fill(c, '\0');
        }
    }

    // ================= FORGOT PASSWORD =================

    private void forgotPassword() {

        String username = JOptionPane.showInputDialog(
                this,
                "Enter your registered username:",
                "Password Recovery",
                JOptionPane.QUESTION_MESSAGE
        );

        if (username == null) {
            return;
        }

        username = username.trim();

        if (username.isEmpty()) {
            showError("Username is required.");
            return;
        }

        String questionSQL =
                "SELECT recovery_question, recovery_answer_hash "
                + "FROM users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(questionSQL)) {

            pst.setString(1, username);

            String storedQuestion;
            String storedAnswerHash;

            try (ResultSet rs = pst.executeQuery()) {

                if (!rs.next()) {
                    showError("Account not found.");
                    return;
                }

                storedQuestion = rs.getString("recovery_question");
                storedAnswerHash =
                        rs.getString("recovery_answer_hash");
            }

            if (storedQuestion == null || storedAnswerHash == null) {
                showError(
                        "Recovery information is not configured "
                        + "for this account. Contact your administrator."
                );
                return;
            }

            String answer = JOptionPane.showInputDialog(
                    this,
                    storedQuestion,
                    "Verify Your Identity",
                    JOptionPane.QUESTION_MESSAGE
            );

            if (answer == null) {
                return;
            }

            char[] answerChars =
                    answer.trim().toLowerCase().toCharArray();

            boolean verified;

            try {
                verified = verifyPassword(
                        answerChars, storedAnswerHash
                );
            } finally {
                Arrays.fill(answerChars, '\0');
            }

            if (!verified) {
                showError("Incorrect recovery answer.");
                return;
            }

            JPasswordField newPassword = new JPasswordField();
            JPasswordField confirmPassword = new JPasswordField();

            Object[] fields = {
                "New Password:", newPassword,
                "Confirm New Password:", confirmPassword
            };

            int result = JOptionPane.showConfirmDialog(
                    this,
                    fields,
                    "Reset Your Password",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            char[] p = newPassword.getPassword();
            char[] c = confirmPassword.getPassword();

            try {

                if (p.length < 8) {
                    showError(
                            "Password must contain at least 8 characters."
                    );
                    return;
                }

                if (!Arrays.equals(p, c)) {
                    showError("Passwords do not match.");
                    return;
                }

                String updateSQL =
                        "UPDATE users SET password_hash = ? "
                        + "WHERE username = ?";

                try (PreparedStatement update =
                        conn.prepareStatement(updateSQL)) {

                    update.setString(1, hashPassword(p));
                    update.setString(2, username);

                    update.executeUpdate();

                    JOptionPane.showMessageDialog(
                            this,
                            "Password reset successfully!\n"
                            + "You can now log in.",
                            "Password Updated",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    usernameField.setText(username);
                    passwordField.setText("");
                }

            } finally {
                Arrays.fill(p, '\0');
                Arrays.fill(c, '\0');
            }

        } catch (Exception ex) {
            showError(
                    "Password recovery failed:\n" + ex.getMessage()
            );
        }
    }

    // ================= LOGIN =================

    private void login() {

        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        if (username.isEmpty() || password.length == 0) {

            showError("Please enter your username and password.");
            Arrays.fill(password, '\0');
            return;
        }

        String sql =
                "SELECT user_id, username, password_hash, role "
                + "FROM users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, username);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    int userId = rs.getInt("user_id");

                    String registeredUsername =
                            rs.getString("username");

                    String storedPassword =
                            rs.getString("password_hash");

                    String role = rs.getString("role");

                    if (verifyPassword(password, storedPassword)) {

                        if (!"ADMIN".equalsIgnoreCase(role)
                                && !"LECTURER".equalsIgnoreCase(role)) {

                            showError(
                                    "This account has an invalid role. "
                                    + "Contact the Administrator."
                            );
                            return;
                        }

                        role = role.toUpperCase();

                        JOptionPane.showMessageDialog(
                                this,
                                "Login successful. Welcome, "
                                + registeredUsername + "!\n"
                                + "Account role: " + role,
                                "Access Granted",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        // Pass the authenticated identity to MainGUI.
                        new MainGUI(
                                userId,
                                registeredUsername,
                                role
                        ).setVisible(true);

                        dispose();

                    } else {

                        showError("Incorrect username or password.");
                    }

                } else {

                    showError("Incorrect username or password.");
                }
            }

        } catch (Exception ex) {

            showError("Login error:\n" + ex.getMessage());

        } finally {

            Arrays.fill(password, '\0');
            passwordField.setText("");
        }
    }

    // ================= ERROR MESSAGE =================

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Smart Attendance",
                JOptionPane.WARNING_MESSAGE
        );
    }

    // ================= MAIN METHOD =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new LoginGUI().setVisible(true);
        });
    }
}
