
package moviebookingsystem.view;

import moviebookingsystem.controller.LoginController;
import moviebookingsystem.model.User;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;

    private LoginController loginController = new LoginController();

    public LoginFrame() {

        setTitle("Movie Ticket Booking System");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel titleLabel = new JLabel("Movie Ticket Booking System");
        titleLabel.setHorizontalAlignment(JLabel.CENTER);

        emailField = new JTextField();
        passwordField = new JPasswordField();

        loginButton = new JButton("Login");
        registerButton = new JButton("Register");

        panel.add(titleLabel);
        panel.add(new JLabel(""));
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(loginButton);
        panel.add(registerButton);

        add(panel);

        loginButton.addActionListener(e -> {

            String email = emailField.getText();
            String password = new String(passwordField.getPassword());

            User user = loginController.login(email, password);

            if (user != null) {

                JOptionPane.showMessageDialog(this, "Login successful!");

                if (user.getRole().equalsIgnoreCase("ADMIN")) {
                    new AdminDashboard().setVisible(true);
                } else {
                    new CustomerDashboard(user).setVisible(true);
                }

                dispose();

            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid email or password!");
            }
        });

        registerButton.addActionListener(e -> {
            new RegistrationFrame().setVisible(true);
            dispose();
        });
    }
}
