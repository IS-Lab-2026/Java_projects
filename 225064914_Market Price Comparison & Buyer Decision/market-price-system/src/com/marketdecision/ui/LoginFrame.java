package com.marketdecision.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.marketdecision.model.UserAccount;
import com.marketdecision.model.Zone;
import com.marketdecision.repository.UserRepository;

public class LoginFrame extends JFrame {
    private static final Color BG_APP = new Color(0xF4, 0xF6, 0xF9);
    private static final Color ACCENT = new Color(0x0F, 0x76, 0x6E);

    private final UserRepository userRepository = new UserRepository();
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);
    private final JComboBox<Zone> registerZoneCombo = new JComboBox<>();

    public LoginFrame() {
        super("Wholesale & Buyer Decision System — Account Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(540, 460);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_APP);

        loadZones();
        cardPanel.add(buildLoginPanel(), "LOGIN");
        cardPanel.add(buildRegisterPanel(), "REGISTER");
        add(cardPanel, BorderLayout.CENTER);
    }

    private void loadZones() {
        registerZoneCombo.removeAllItems();
        try {
            List<Zone> zones = userRepository.findAllZones();
            for (Zone z : zones) {
                registerZoneCombo.addItem(z);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not load zones from MySQL (check XAMPP port 3307 & schema_v2.sql):\n" + ex.getMessage(),
                    "Database Warning",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Sign In");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        JTextField emailField = new JTextField(22);
        JPasswordField passwordField = new JPasswordField(22);

        addRow(panel, gbc, 1, "Email", emailField);
        addRow(panel, gbc, 2, "Password", passwordField);

        JButton toRegisterBtn = new JButton("Create Account");
        JButton loginBtn = createPrimaryButton("Sign In");

        toRegisterBtn.addActionListener(e -> cards.show(cardPanel, "REGISTER"));
        loginBtn.addActionListener(e -> {
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            if (email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter both email and password.");
                return;
            }
            try {
                UserAccount user = userRepository.authenticate(email, password);
                if (user == null) {
                    JOptionPane.showMessageDialog(this, "Invalid email or password.", "Auth Failed", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                openPortal(user);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Login error:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(toRegisterBtn, gbc);
        gbc.gridx = 1;
        panel.add(loginBtn, gbc);
        return panel;
    }

    private JPanel buildRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Register Account");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        JTextField nameField = new JTextField(22);
        JTextField emailField = new JTextField(22);
        JPasswordField passwordField = new JPasswordField(22);
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"CLIENT", "WHOLESALER"});

        addRow(panel, gbc, 1, "Full Name / Business", nameField);
        addRow(panel, gbc, 2, "Email", emailField);
        addRow(panel, gbc, 3, "Password", passwordField);
        addRow(panel, gbc, 4, "Account Type", roleCombo);
        addRow(panel, gbc, 5, "Location Zone", registerZoneCombo);

        JButton backBtn = new JButton("Back to Sign In");
        JButton registerBtn = createPrimaryButton("Register & Open");

        backBtn.addActionListener(e -> cards.show(cardPanel, "LOGIN"));
        registerBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String role = (String) roleCombo.getSelectedItem();
            Zone zone = (Zone) registerZoneCombo.getSelectedItem();

            if (name.isEmpty() || email.isEmpty() || password.length() < 6) {
                JOptionPane.showMessageDialog(this, "Enter name, email, and a password (min 6 chars).");
                return;
            }
            try {
                UserAccount created = userRepository.register(name, email, password, role, zone);
                openPortal(created);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Registration failed:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        gbc.gridx = 0; gbc.gridy = 6;
        panel.add(backBtn, gbc);
        gbc.gridx = 1;
        panel.add(registerBtn, gbc);
        return panel;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        comp.setPreferredSize(new Dimension(240, 34));
        panel.add(comp, gbc);
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        return btn;
    }

    private void openPortal(UserAccount user) {
        dispose();
        if ("WHOLESALER".equalsIgnoreCase(user.role())) {
            new WholesalerFrame(user).setVisible(true);
        } else {
            new ClientFrame(user).setVisible(true);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {}
            new LoginFrame().setVisible(true);
        });
    }
}