package moviebookingsystem.view;

import moviebookingsystem.controller.RegistrationController;
import moviebookingsystem.model.User;
import javax.swing.*;
import java.awt.*;

public class RegistrationFrame extends JFrame {

    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton registerButton;
    private JButton backButton;
private RegistrationController registrationController =
        new RegistrationController();
    public RegistrationFrame() {

        setTitle("Customer Registration");
        setSize(450, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel titleLabel = new JLabel("Create Your Account");
        JLabel nameLabel = new JLabel("Full Name:");
        nameField = new JTextField();

        JLabel emailLabel = new JLabel("Email:");
        emailField = new JTextField();

        JLabel passwordLabel = new JLabel("Password:");
        passwordField = new JPasswordField();

        registerButton = new JButton("Register");
        backButton = new JButton("Back to Login");

        panel.add(titleLabel);
        panel.add(new JLabel(""));
        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(emailLabel);
        panel.add(emailField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(registerButton);
        panel.add(backButton);

        add(panel);
        registerButton.addActionListener(e -> {

    String fullName = nameField.getText();
    String email = emailField.getText();
    String password = new String(passwordField.getPassword());

    if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
        JOptionPane.showMessageDialog(this,
                "Please fill in all fields.");
        return;
    }

    User user = new User(
            0,
            fullName,
            email,
            password,
            "CUSTOMER"
    );

    boolean success = registrationController.register(user);

    if (success) {
        JOptionPane.showMessageDialog(this,
                "Registration successful! Please log in.");

        new LoginFrame().setVisible(true);
        dispose();

    } else {
        JOptionPane.showMessageDialog(this,
                "Registration failed. Please try again.");
    }
});
    }
}