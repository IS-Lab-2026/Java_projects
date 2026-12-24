
import javax.swing.*;
import java.awt.*;

public class RegisterGUI extends JFrame {

    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;

    Color darkBlue = new Color(20, 43, 75);
    Color blue = new Color(38, 105, 190);

    public RegisterGUI() {

        setTitle("CampusConnect - Organizer Registration");
        setSize(480, 570);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel();
        main.setBackground(Color.WHITE);
        main.setLayout(null);

        JLabel title = new JLabel("Create Organizer Account");
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setForeground(darkBlue);
        title.setBounds(65, 30, 350, 35);

        JLabel subtitle = new JLabel(
            "Register to publish campus events"
        );
        subtitle.setForeground(Color.GRAY);
        subtitle.setBounds(65, 70, 350, 25);

        JLabel nameLabel = new JLabel("Full Name");
        nameLabel.setBounds(65, 115, 300, 25);

        nameField = new JTextField();
        nameField.setBounds(65, 140, 340, 38);

        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setBounds(65, 190, 300, 25);

        emailField = new JTextField();
        emailField.setBounds(65, 215, 340, 38);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(65, 265, 300, 25);

        passwordField = new JPasswordField();
        passwordField.setBounds(65, 290, 340, 38);

        JLabel confirmLabel = new JLabel("Confirm Password");
        confirmLabel.setBounds(65, 340, 300, 25);

        confirmField = new JPasswordField();
        confirmField.setBounds(65, 365, 340, 38);

        JButton registerButton = new JButton("Create Account");
        registerButton.setBounds(65, 425, 340, 42);
        registerButton.setBackground(blue);
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);

        JButton backButton = new JButton("Back to Login");
        backButton.setBounds(65, 480, 340, 35);

        registerButton.addActionListener(e -> register());

        backButton.addActionListener(e -> {
            dispose();
            new LoginGUI().setVisible(true);
        });

        main.add(title);
        main.add(subtitle);
        main.add(nameLabel);
        main.add(nameField);
        main.add(emailLabel);
        main.add(emailField);
        main.add(passwordLabel);
        main.add(passwordField);
        main.add(confirmLabel);
        main.add(confirmField);
        main.add(registerButton);
        main.add(backButton);

        add(main);
    }

    private void register() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim().toLowerCase();

        String password =
            new String(passwordField.getPassword());

        String confirm =
            new String(confirmField.getPassword());

        if (name.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirm.isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Please fill in all fields."
            );
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            JOptionPane.showMessageDialog(
                this, "Enter a valid email address."
            );
            return;
        }

        if (password.length() < 8) {

            JOptionPane.showMessageDialog(
                this, "Password must have at least 8 characters."
            );
            return;
        }

        if (!password.equals(confirm)) {

            JOptionPane.showMessageDialog(
                this, "Passwords do not match."
            );
            return;
        }

        boolean success = Database.registerOrganizer(
            name, email, password
        );

        if (success) {

            JOptionPane.showMessageDialog(
                this, "Account created successfully!"
            );

            dispose();
            new LoginGUI().setVisible(true);

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Registration failed. This email may already exist."
            );
        }
    }
}
