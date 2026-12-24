
package marketbridge;

import java.awt.GridLayout;
import javax.swing.*;
import java.awt.Color;
import java.awt.Font;

public class LoginView extends JFrame {

    JTextField usernameField = new JTextField();

    JPasswordField passwordField = new JPasswordField();

    JComboBox<String> roleBox = new JComboBox<>(
        new String[]{"BUYER", "SELLER", "ADMIN"}
    );

    JButton loginButton = new JButton("Login");

    JButton registerButton = new JButton("Create Account");

    public LoginView() {

        setTitle("Market Bridge Login");

        setSize(420, 300);
        

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));

        panel.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );
panel.setBackground(new Color(243, 246, 250));
loginButton.setBackground(new Color(38, 117, 201));
loginButton.setForeground(Color.WHITE);
loginButton.setFont(new Font("Arial", Font.BOLD, 15));
loginButton.setFocusPainted(false);
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        panel.add(new JLabel("Login as:"));
        panel.add(roleBox);

        panel.add(loginButton);
        panel.add(registerButton);

        add(panel);
    }
}
