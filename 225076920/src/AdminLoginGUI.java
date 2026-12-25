
import javax.swing.*;
import java.awt.*;

public class AdminLoginGUI extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    private final Color darkBlue =
            new Color(20, 43, 75);

    private final Color blue =
            new Color(38, 105, 190);

    public AdminLoginGUI() {

        setTitle("CampusConnect - Administrator Login");
        setSize(500, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Color.WHITE);

        // HEADER
        JPanel header = new JPanel();

        header.setBackground(darkBlue);
        header.setPreferredSize(new Dimension(500, 100));
        header.setLayout(new GridLayout(2, 1));

        JLabel title = new JLabel(
            "Administrator Login",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "CampusConnect Administration",
            SwingConstants.CENTER
        );

        subtitle.setForeground(Color.LIGHT_GRAY);

        header.add(title);
        header.add(subtitle);

        // FORM
        JPanel form = new JPanel(null);
        form.setBackground(Color.WHITE);

        JLabel emailLabel = new JLabel("Email Address");

        emailLabel.setBounds(65, 40, 350, 25);

        emailField = new JTextField();

        emailField.setBounds(65, 68, 350, 40);

        JLabel passwordLabel = new JLabel("Password");

        passwordLabel.setBounds(65, 125, 350, 25);

        passwordField = new JPasswordField();

        passwordField.setBounds(65, 153, 350, 40);

        JButton loginButton = new JButton("Login");

        loginButton.setBounds(65, 220, 350, 45);

        loginButton.setBackground(blue);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        JButton registerButton =
            new JButton("Create First Administrator");

        registerButton.setBounds(65, 280, 350, 40);

        JButton backButton = new JButton("Back");

        backButton.setBounds(65, 335, 350, 35);

        loginButton.addActionListener(e -> login());

        passwordField.addActionListener(e -> login());

        registerButton.addActionListener(
            e -> registerFirstAdmin()
        );

        backButton.addActionListener(e -> dispose());

        form.add(emailLabel);
        form.add(emailField);
        form.add(passwordLabel);
        form.add(passwordField);
        form.add(loginButton);
        form.add(registerButton);
        form.add(backButton);

        main.add(header, BorderLayout.NORTH);
        main.add(form, BorderLayout.CENTER);

        add(main);

        updateRegistrationButton(registerButton);
    }

    // CHECK ADMIN REGISTRATION STATUS
    private void updateRegistrationButton(JButton button) {

        boolean exists = AdminDatabase.hasAdministrator();

        button.setEnabled(!exists);

        if (exists) {
            button.setText("Administrator Already Registered");
        }
    }

    // ADMINISTRATOR LOGIN
    private void login() {

        String email = emailField.getText().trim();

        String password =
            new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter your email and password."
            );

            return;
        }

        String adminName =
            AdminDatabase.loginAdmin(email, password);

        if (adminName != null) {

            JOptionPane.showMessageDialog(
                this,
                "Welcome, " + adminName + "!"
            );

            dispose();

            new AdminDashboardGUI(adminName).setVisible(true);

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Incorrect administrator email or password.",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // REGISTER FIRST ADMINISTRATOR
    private void registerFirstAdmin() {

        if (AdminDatabase.hasAdministrator()) {

            JOptionPane.showMessageDialog(
                this,
                "An administrator account already exists."
            );

            return;
        }

        JTextField nameField = new JTextField();
        JTextField emailInput = new JTextField();

        JPasswordField passwordInput =
            new JPasswordField();

        JPasswordField confirmInput =
            new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(8, 1, 5, 5));

        panel.add(new JLabel("Administrator Full Name"));
        panel.add(nameField);

        panel.add(new JLabel("Email Address"));
        panel.add(emailInput);

        panel.add(new JLabel("Password (minimum 8 characters)"));
        panel.add(passwordInput);

        panel.add(new JLabel("Confirm Password"));
        panel.add(confirmInput);

        int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Create First Administrator",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();

        String email = emailInput.getText().trim();

        String password =
            new String(passwordInput.getPassword());

        String confirm =
            new String(confirmInput.getPassword());

        if (name.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirm.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "All fields are required."
            );

            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid email address."
            );

            return;
        }

        if (password.length() < 8) {

            JOptionPane.showMessageDialog(
                this,
                "Password must contain at least 8 characters."
            );

            return;
        }

        if (!password.equals(confirm)) {

            JOptionPane.showMessageDialog(
                this,
                "Passwords do not match."
            );

            return;
        }

        boolean registered =
            AdminDatabase.registerAdmin(
                name,
                email,
                password
            );

        if (registered) {

            JOptionPane.showMessageDialog(
                this,
                "Administrator account created successfully!"
            );

            emailField.setText(email);
            passwordField.setText("");

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Registration failed. Please try again.",
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // TEST THIS WINDOW INDEPENDENTLY
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new AdminLoginGUI().setVisible(true);

        });
    }
}
