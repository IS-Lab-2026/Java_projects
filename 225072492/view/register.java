

package view;

import java.awt.*;
import javax.swing.*;

public class register extends JFrame {

    private JTextField fullNameField;
    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton registerButton;
    private JButton backButton;

    public register() {

        setTitle("WaterWatch - Create Account");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(
                20, 30, 20, 30
        ));

        JLabel title = new JLabel(
                "Create WaterWatch Account",
                SwingConstants.CENTER
        );
        title.setFont(new Font("Tahoma", Font.BOLD, 20));

        JLabel subtitle = new JLabel(
                "Enter your details to register",
                SwingConstants.CENTER
        );

        JPanel heading = new JPanel(new BorderLayout(5, 5));
        heading.add(title, BorderLayout.CENTER);
        heading.add(subtitle, BorderLayout.SOUTH);

        mainPanel.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        fullNameField = new JTextField(18);
        usernameField = new JTextField(18);
        emailField = new JTextField(18);
        passwordField = new JPasswordField(18);
        confirmPasswordField = new JPasswordField(18);

        addField(form, gbc, 0, "Full Name:", fullNameField);
        addField(form, gbc, 1, "Username:", usernameField);
        addField(form, gbc, 2, "Email:", emailField);
        addField(form, gbc, 3, "Password:", passwordField);
        addField(form, gbc, 4, "Confirm Password:", confirmPasswordField);

        registerButton = new JButton("Create Account");
        backButton = new JButton("Back to Login");

        JPanel buttons = new JPanel();
        buttons.add(registerButton);
        buttons.add(backButton);

        mainPanel.add(form, BorderLayout.CENTER);
        mainPanel.add(buttons, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void addField(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            JTextField field) {

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    public String getFullName() {
        return fullNameField.getText().trim();
    }

    public String getUsername() {
        return usernameField.getText().trim();
    }

    public String getEmail() {
        return emailField.getText().trim();
    }

    public String getPassword() {
        return new String(passwordField.getPassword());
    }

    public String getConfirmPassword() {
        return new String(confirmPasswordField.getPassword());
    }

    public JButton getRegisterButton() {
        return registerButton;
    }

    public JButton getBackButton() {
        return backButton;
    }

    public void clearForm() {
        fullNameField.setText("");
        usernameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
    }
}

