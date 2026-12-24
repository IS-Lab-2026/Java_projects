package com.kigalimarket.view;

import com.kigalimarket.util.UiTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginView extends JFrame {

    private final JTabbedPane tabbedPane;

    // Sign In fields
    private final JTextField loginUsernameField;
    private final JPasswordField loginPasswordField;
    private final JCheckBox showPasswordCheckBox;
    private final JButton loginButton;
    private final JLabel loginStatusLabel;

    // Register fields
    private final JTextField registerUsernameField;
    private final JPasswordField registerPasswordField;
    private final JPasswordField registerConfirmPasswordField;
    private final JButton registerButton;
    private final JLabel registerStatusLabel;

    public LoginView() {
        setTitle("Smart Local Market Price Tracker — Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 490);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BACKGROUND);

        // Left branding panel
        root.add(buildBrandPanel(), BorderLayout.WEST);

        // Right auth panel
        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(UiTheme.SURFACE);

        loginUsernameField = UiTheme.createTextField(20);
        loginPasswordField = UiTheme.createPasswordField(20);
        showPasswordCheckBox = new JCheckBox("Show password");
        showPasswordCheckBox.setFont(UiTheme.FONT_SMALL);
        showPasswordCheckBox.setBackground(UiTheme.SURFACE);
        showPasswordCheckBox.setForeground(UiTheme.TEXT_SECONDARY);
        loginButton = UiTheme.createPrimaryButton("Sign In");
        loginStatusLabel = createStatusLabel();

        registerUsernameField = UiTheme.createTextField(20);
        registerPasswordField = UiTheme.createPasswordField(20);
        registerConfirmPasswordField = UiTheme.createPasswordField(20);
        registerButton = UiTheme.createPrimaryButton("Create Shopper Account");
        registerStatusLabel = createStatusLabel();

        showPasswordCheckBox.addActionListener(e -> {
            char echoChar = showPasswordCheckBox.isSelected() ? (char) 0 : '\u2022';
            loginPasswordField.setEchoChar(echoChar);
        });

        tabbedPane.addTab("  Sign In  ", buildLoginPanel());
        tabbedPane.addTab("  Create Account  ", buildRegisterPanel());

        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setBackground(UiTheme.SURFACE);
        rightWrapper.setBorder(BorderFactory.createEmptyBorder(26, 28, 22, 28));
        rightWrapper.add(tabbedPane, BorderLayout.CENTER);

        root.add(rightWrapper, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(loginButton);
    }

    private JPanel buildBrandPanel() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(320, 490));
        panel.setBackground(UiTheme.PRIMARY);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(44, 30, 36, 30));

        JLabel title = new JLabel("<html>Smart Local<br/>Market Price<br/>Tracker</html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("<html>Compare everyday food prices across Kigali markets in RWF.</html>");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(209, 250, 229));
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(14));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(34));

        panel.add(createFeatureBullet("Compare latest prices across markets"));
        panel.add(Box.createVerticalStrut(12));
        panel.add(createFeatureBullet("Track price trends: Up, Down, Stable"));
        panel.add(Box.createVerticalStrut(12));
        panel.add(createFeatureBullet("Find the cheapest shopping list market"));
        panel.add(Box.createVerticalStrut(12));
        panel.add(createFeatureBullet("Works fully offline with SQLite"));

        panel.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("Kigali Local Markets • Offline Desktop App");
        footer.setFont(UiTheme.FONT_SMALL);
        footer.setForeground(new Color(167, 243, 208));
        footer.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(footer);

        return panel;
    }

    private JLabel createFeatureBullet(String text) {
        JLabel label = new JLabel("•  " + text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(Color.WHITE);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UiTheme.SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 18, 18, 18));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        JLabel heading = new JLabel("Welcome back");
        heading.setFont(UiTheme.FONT_TITLE);
        heading.setForeground(UiTheme.TEXT_PRIMARY);
        gbc.gridy = 0;
        panel.add(heading, gbc);

        JLabel sub = new JLabel("Sign in as Administrator or Shopper");
        sub.setFont(UiTheme.FONT_SMALL);
        sub.setForeground(UiTheme.TEXT_SECONDARY);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 4, 16, 4);
        panel.add(sub, gbc);

        gbc.insets = new Insets(4, 4, 2, 4);
        gbc.gridy = 2;
        panel.add(UiTheme.createFieldLabel("Username"), gbc);

        gbc.insets = new Insets(0, 4, 10, 4);
        gbc.gridy = 3;
        panel.add(loginUsernameField, gbc);

        gbc.insets = new Insets(4, 4, 2, 4);
        gbc.gridy = 4;
        panel.add(UiTheme.createFieldLabel("Password"), gbc);

        gbc.insets = new Insets(0, 4, 4, 4);
        gbc.gridy = 5;
        panel.add(loginPasswordField, gbc);

        gbc.insets = new Insets(0, 2, 12, 4);
        gbc.gridy = 6;
        panel.add(showPasswordCheckBox, gbc);

        gbc.insets = new Insets(4, 4, 8, 4);
        gbc.gridy = 7;
        panel.add(loginButton, gbc);

        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.gridy = 8;
        panel.add(loginStatusLabel, gbc);

        JPanel hintPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        hintPanel.setBackground(UiTheme.SURFACE);
        JLabel hintLabel = new JLabel("Default admin account: admin / admin");
        hintLabel.setFont(UiTheme.FONT_SMALL);
        hintLabel.setForeground(UiTheme.TEXT_SECONDARY);
        hintPanel.add(hintLabel);
        gbc.gridy = 9;
        gbc.insets = new Insets(14, 4, 0, 4);
        panel.add(hintPanel, gbc);

        gbc.gridy = 10;
        gbc.weighty = 1.0;
        panel.add(Box.createVerticalGlue(), gbc);

        return panel;
    }

    private JPanel buildRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UiTheme.SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 18, 18, 18));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        JLabel heading = new JLabel("Create Shopper Account");
        heading.setFont(UiTheme.FONT_TITLE);
        heading.setForeground(UiTheme.TEXT_PRIMARY);
        gbc.gridy = 0;
        panel.add(heading, gbc);

        JLabel sub = new JLabel("Compare prices and build your shopping list");
        sub.setFont(UiTheme.FONT_SMALL);
        sub.setForeground(UiTheme.TEXT_SECONDARY);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 4, 14, 4);
        panel.add(sub, gbc);

        gbc.insets = new Insets(4, 4, 2, 4);
        gbc.gridy = 2;
        panel.add(UiTheme.createFieldLabel("Choose Username"), gbc);

        gbc.insets = new Insets(0, 4, 8, 4);
        gbc.gridy = 3;
        panel.add(registerUsernameField, gbc);

        gbc.insets = new Insets(4, 4, 2, 4);
        gbc.gridy = 4;
        panel.add(UiTheme.createFieldLabel("Password"), gbc);

        gbc.insets = new Insets(0, 4, 8, 4);
        gbc.gridy = 5;
        panel.add(registerPasswordField, gbc);

        gbc.insets = new Insets(4, 4, 2, 4);
        gbc.gridy = 6;
        panel.add(UiTheme.createFieldLabel("Confirm Password"), gbc);

        gbc.insets = new Insets(0, 4, 12, 4);
        gbc.gridy = 7;
        panel.add(registerConfirmPasswordField, gbc);

        gbc.insets = new Insets(4, 4, 8, 4);
        gbc.gridy = 8;
        panel.add(registerButton, gbc);

        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.gridy = 9;
        panel.add(registerStatusLabel, gbc);

        gbc.gridy = 10;
        gbc.weighty = 1.0;
        panel.add(Box.createVerticalGlue(), gbc);

        return panel;
    }

    private JLabel createStatusLabel() {
        JLabel label = new JLabel(" ", SwingConstants.LEFT);
        label.setFont(UiTheme.FONT_SMALL);
        label.setForeground(UiTheme.DANGER);
        return label;
    }

    public String getLoginUsername() {
        return loginUsernameField.getText();
    }

    public String getLoginPassword() {
        return new String(loginPasswordField.getPassword());
    }

    public String getRegisterUsername() {
        return registerUsernameField.getText();
    }

    public String getRegisterPassword() {
        return new String(registerPasswordField.getPassword());
    }

    public String getRegisterConfirmPassword() {
        return new String(registerConfirmPasswordField.getPassword());
    }

    public void addLoginListener(ActionListener listener) {
        loginButton.addActionListener(listener);
    }

    public void addRegisterListener(ActionListener listener) {
        registerButton.addActionListener(listener);
    }

    public void showLoginError(String message) {
        loginStatusLabel.setForeground(UiTheme.DANGER);
        loginStatusLabel.setText(message);
    }

    public void clearLoginStatus() {
        loginStatusLabel.setText(" ");
    }

    public void showRegisterError(String message) {
        registerStatusLabel.setForeground(UiTheme.DANGER);
        registerStatusLabel.setText(message);
    }

    public void showRegisterSuccess(String message) {
        registerStatusLabel.setForeground(UiTheme.SUCCESS);
        registerStatusLabel.setText(message);
    }

    public void clearRegisterFields() {
        registerUsernameField.setText("");
        registerPasswordField.setText("");
        registerConfirmPasswordField.setText("");
    }

    public void prefillLoginAndSwitch(String username) {
        loginUsernameField.setText(username);
        loginPasswordField.setText("");
        tabbedPane.setSelectedIndex(0);
        loginPasswordField.requestFocusInWindow();
    }
}