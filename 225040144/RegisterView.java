
package marketbridge;

import java.awt.GridLayout;
import javax.swing.*;

public class RegisterView extends JFrame {

    JTextField fullNameField = new JTextField();
    JTextField usernameField = new JTextField();

    JPasswordField passwordField = new JPasswordField();
    JPasswordField confirmPasswordField = new JPasswordField();

    JComboBox<String> roleBox = new JComboBox<>(
        new String[]{"BUYER", "SELLER"}
    );

    JButton registerButton = new JButton("Create Account");
    JButton backButton = new JButton("Back to Login");

    public RegisterView() {

        setTitle("Market Bridge - Create Account");
        setSize(420, 350);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));

        panel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        panel.add(new JLabel("Full Name:"));
        panel.add(fullNameField);

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        panel.add(new JLabel("Confirm Password:"));
        panel.add(confirmPasswordField);

        panel.add(new JLabel("Account Type:"));
        panel.add(roleBox);

        panel.add(registerButton);
        panel.add(backButton);

        add(panel);
    }
}

