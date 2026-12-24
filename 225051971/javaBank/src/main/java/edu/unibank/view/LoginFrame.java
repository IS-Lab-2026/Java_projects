package edu.unibank.view;

import edu.unibank.controller.AppContext;
import edu.unibank.controller.BankingException;
import edu.unibank.model.Student;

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
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

/**
 * Screen 1: Student Portal Login (JFrame).
 * Uses JPasswordField to mask PINs and SwingWorker so login never freezes the UI.
 */
public class LoginFrame extends JFrame {

    private final AppContext context;
    private final JTextField studentIdField = new JTextField(18);
    private final JPasswordField pinField = new JPasswordField(18);
    private final JButton loginButton = UIStyle.primaryButton("Sign In to Campus Wallet");
    private final JButton registerButton = UIStyle.secondaryButton("New Student? Open Zero-Fee Account");

    public LoginFrame(AppContext context) {
        super("UniBank — Student Portal Login");
        this.context = context;
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyle.BG_LIGHT);

        // Top Navy Header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(UIStyle.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JLabel title = new JLabel("UNIBANK");
        title.setFont(UIStyle.TITLE_FONT);
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Student-Friendly University Banking System");
        subtitle.setFont(UIStyle.BODY_FONT);
        subtitle.setForeground(new Color(203, 213, 225));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        root.add(header, BorderLayout.NORTH);

        // Center Content
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(UIStyle.BG_LIGHT);
        center.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        // Welcome & Zero-Fee Benefits Banner
        JPanel benefitsBanner = new JPanel(new BorderLayout());
        benefitsBanner.setBackground(UIStyle.SOFT_TEAL_BG);
        benefitsBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, UIStyle.TEAL),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        JLabel benefitsText = new JLabel(
                "<html><b>Zero-Fee Student Account Benefits:</b> No minimum balance, RWF 0 monthly fees, " +
                "overdraft protection, and 0% interest semester micro-loans.</html>"
        );
        benefitsText.setFont(UIStyle.BODY_FONT);
        benefitsText.setForeground(UIStyle.TEXT_DARK);
        benefitsBanner.add(benefitsText, BorderLayout.CENTER);
        benefitsBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        center.add(benefitsBanner);
        center.add(Box.createVerticalStrut(16));

        // Login Form Card
        JPanel formCard = UIStyle.cardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel formTitle = new JLabel("Student Portal Sign In");
        formTitle.setFont(UIStyle.SUBTITLE_FONT);
        formTitle.setForeground(UIStyle.NAVY);
        formCard.add(formTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        JLabel idLabel = new JLabel("University Student ID:");
        idLabel.setFont(UIStyle.BOLD_FONT);
        formCard.add(idLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        studentIdField.setFont(UIStyle.BODY_FONT);
        studentIdField.setText("STU-1001");
        formCard.add(studentIdField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel pinLabel = new JLabel("Secure PIN:");
        pinLabel.setFont(UIStyle.BOLD_FONT);
        formCard.add(pinLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        pinField.setFont(UIStyle.BODY_FONT);
        formCard.add(pinField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 6, 6, 6);
        formCard.add(loginButton, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(4, 6, 6, 6);
        formCard.add(registerButton, gbc);

        center.add(formCard);
        center.add(Box.createVerticalStrut(12));

        // Demo Account Hint
        JLabel demoHint = UIStyle.mutedLabel(
                "<html>Demo accounts (PIN: <b>1234</b>): <b>STU-1001</b> (Alex), " +
                "<b>STU-1002</b> (Maya), <b>STU-1003</b> (Jordan — overdue loan demo)</html>"
        );
        demoHint.setAlignmentX(LEFT_ALIGNMENT);
        center.add(demoHint);

        root.add(center, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(loginButton);
        setMinimumSize(new Dimension(620, 560));
        setSize(700, 620);
        setLocationRelativeTo(null);

        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> handleRegister());
    }

    private void handleLogin() {
        String studentId = studentIdField.getText().trim();
        char[] pin = pinField.getPassword();

        loginButton.setEnabled(false);
        loginButton.setText("Signing in...");

        new SwingWorker<Student, Void>() {
            @Override
            protected Student doInBackground() throws Exception {
                return context.getAuthController().login(studentId, pin);
            }

            @Override
            protected void done() {
                Arrays.fill(pin, '\0');
                loginButton.setEnabled(true);
                loginButton.setText("Sign In to Campus Wallet");
                try {
                    Student student = get();
                    DashboardFrame dashboard = new DashboardFrame(context, student);
                    dashboard.setVisible(true);
                    dispose();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String msg = (cause instanceof BankingException) ? cause.getMessage() : "Login error: " + cause.getMessage();
                    JOptionPane.showMessageDialog(LoginFrame.this, msg, "Sign In Failed", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }

    private void handleRegister() {
        JTextField idInput = new JTextField(16);
        JTextField nameInput = new JTextField(16);
        JPasswordField newPinInput = new JPasswordField(16);
        JTextField budgetInput = new JTextField("500000", 16);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(new JLabel("<html><b>Welcome to UniBank!</b><br>" +
                "Enjoy RWF 0 monthly fees, no minimum balance, and 0% study loans.</html>"), gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0; panel.add(new JLabel("Student ID (e.g., STU-2026):"), gbc);
        gbc.gridx = 1; panel.add(idInput, gbc);

        gbc.gridy = 2; gbc.gridx = 0; panel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; panel.add(nameInput, gbc);

        gbc.gridy = 3; gbc.gridx = 0; panel.add(new JLabel("Choose PIN (4+ digits):"), gbc);
        gbc.gridx = 1; panel.add(newPinInput, gbc);

        gbc.gridy = 4; gbc.gridx = 0; panel.add(new JLabel("Monthly Budget Allowance (RWF):"), gbc);
        gbc.gridx = 1; panel.add(budgetInput, gbc);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Create Zero-Fee Student Account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        BigDecimal budget;
        try {
            budget = new BigDecimal(budgetInput.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for your monthly budget.",
                    "Invalid Budget", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = idInput.getText().trim();
        String name = nameInput.getText().trim();
        char[] pin = newPinInput.getPassword();

        new SwingWorker<Student, Void>() {
            @Override
            protected Student doInBackground() throws Exception {
                return context.getAuthController().registerStudent(id, name, pin, budget);
            }

            @Override
            protected void done() {
                Arrays.fill(pin, '\0');
                try {
                    Student created = get();
                    JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            "Welcome to UniBank, " + created.getName() + "!\n\n" +
                            "Your zero-fee account (" + created.getStudentId() + ") is ready:\n" +
                            "• RWF 0 monthly maintenance fees\n" +
                            "• No minimum balance required\n" +
                            "• Eligible for 0% interest semester micro-loans",
                            "Account Created",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    studentIdField.setText(created.getStudentId());
                    pinField.setText("");
                    pinField.requestFocusInWindow();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String msg = (cause instanceof BankingException) ? cause.getMessage() : cause.getMessage();
                    JOptionPane.showMessageDialog(LoginFrame.this, msg, "Registration Error", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }
}
