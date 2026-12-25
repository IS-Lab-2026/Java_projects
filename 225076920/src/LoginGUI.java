
import javax.swing.*;
import java.awt.*;

public class LoginGUI extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    private final Color darkBlue =
            new Color(20, 43, 75);

    private final Color blue =
            new Color(38, 105, 190);

    public LoginGUI() {

        setTitle("CampusConnect - Organizer Login");
        setSize(480, 430);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel();
        main.setLayout(null);
        main.setBackground(Color.WHITE);

        JLabel title = new JLabel("Organizer Login");

        title.setFont(
            new Font("Arial", Font.BOLD, 27)
        );

        title.setForeground(darkBlue);
        title.setBounds(65, 35, 350, 40);

        JLabel subtitle = new JLabel(
            "Login to manage your campus events"
        );

        subtitle.setForeground(Color.GRAY);
        subtitle.setBounds(65, 80, 350, 25);

        JLabel emailLabel =
            new JLabel("Email Address");

        emailLabel.setBounds(65, 130, 300, 25);

        emailField = new JTextField();
        emailField.setBounds(65, 155, 340, 38);

        JLabel passwordLabel =
            new JLabel("Password");

        passwordLabel.setBounds(65, 210, 300, 25);

        passwordField = new JPasswordField();
        passwordField.setBounds(65, 235, 340, 38);

        JButton loginButton =
            new JButton("Login");

        loginButton.setBounds(65, 295, 340, 40);
        loginButton.setBackground(blue);
        loginButton.setForeground(Color.WHITE);

        JButton registerButton =
            new JButton("Create Organizer Account");

        registerButton.setBounds(65, 345, 340, 35);

        loginButton.addActionListener(
            e -> login()
        );

        registerButton.addActionListener(e -> {

            dispose();

            new RegisterGUI().setVisible(true);
        });

        main.add(title);
        main.add(subtitle);
        main.add(emailLabel);
        main.add(emailField);
        main.add(passwordLabel);
        main.add(passwordField);
        main.add(loginButton);
        main.add(registerButton);

        add(main);
    }

    private void login() {

        String email =
            emailField.getText().trim().toLowerCase();

        String password =
            new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter your email and password."
            );

            return;
        }

        String organizerName =
            Database.loginOrganizer(email, password);

        if (organizerName != null) {

            int organizerId =
                Database.getOrganizerId(email);

            if (organizerId == -1) {

                JOptionPane.showMessageDialog(
                    this,
                    "Could not identify your account."
                );

                return;
            }

            JOptionPane.showMessageDialog(
                this,
                "Welcome back, " + organizerName + "!"
            );

            dispose();

            new OrganizerDashboardGUI(
                organizerName,
                organizerId
            ).setVisible(true);

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Incorrect email or password."
            );
        }
    }
}
