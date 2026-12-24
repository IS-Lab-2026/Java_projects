package personalexpensetracker.view;

import personalexpensetracker.controller.AuthController;
import personalexpensetracker.model.DataStore;
import javax.swing.*;
import java.awt.*;

public class LoginView extends JFrame {
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final AuthController controller;

    public LoginView() {
        setTitle("Personal Expense Tracker - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(430, 360);
        setLocationRelativeTo(null);
        controller = new AuthController(DataStore.getInstance(), this);

        JTextField confirmUser = new JTextField();
        JPasswordField confirmPassword = new JPasswordField();
        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));
        JLabel title = new JLabel("PERSONAL EXPENSE TRACKER", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 19));
        JButton login = new JButton("Login");
        JButton register = new JButton("Create account");

        panel.add(title);
        panel.add(new JLabel("Username")); panel.add(username);
        panel.add(new JLabel("Password")); panel.add(password);
        panel.add(login); panel.add(register);
        setContentPane(panel);

        login.addActionListener(e -> controller.login(
                username.getText(), new String(password.getPassword())));
        register.addActionListener(e -> {
            JTextField newUser = new JTextField(username.getText());
            JPasswordField newPass = new JPasswordField();
            JPasswordField confirm = new JPasswordField();
            JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
            form.add(new JLabel("Username")); form.add(newUser);
            form.add(new JLabel("Password (at least 6 characters)")); form.add(newPass);
            form.add(new JLabel("Confirm password")); form.add(confirm);
            int result = JOptionPane.showConfirmDialog(this, form, "Create account",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION)
                controller.register(newUser.getText(), new String(newPass.getPassword()),
                        new String(confirm.getPassword()));
        });
    }
    public void openDashboard(String user) {
        new DashboardView(user).setVisible(true);
        dispose();
    }
    public void showMessage(String message, int type) {
        JOptionPane.showMessageDialog(this, message, "Personal Expense Tracker", type);
    }
    public void clearPasswordFields() { password.setText(""); }
}
