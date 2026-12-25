package stepup;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** First window. It checks the user and opens the correct dashboard. */
public class LoginFrame extends JFrame {

    private final JTextField username = new JTextField(18);
    private final JPasswordField password = new JPasswordField(18);

    public LoginFrame() {
        super("Step Up Media - Login");

        JLabel title = new JLabel("Step Up Media", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));

        JButton login = new JButton("Login");
        JButton register = new JButton("Register as creator");
        login.addActionListener(e -> login());
        register.addActionListener(e -> new RegisterDialog(this).setVisible(true));
        getRootPane().setDefaultButton(login);   // the Enter key presses Login

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.add(login);
        buttons.add(register);

        JPanel content = new JPanel(new BorderLayout(10, 16));
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 20, 32));
        content.add(title, BorderLayout.NORTH);
        content.add(Ui.form("Username", username, "Password", password), BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);   // middle of the screen
    }

    private void login() {
        String sql = "SELECT user_id, full_name, password_hash, role, active FROM users WHERE username = ?";
        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username.getText().trim());
            try (ResultSet rs = ps.executeQuery()) {
                String typed = new String(password.getPassword());
                if (!rs.next() || !PasswordUtil.matches(typed, rs.getString("password_hash"))) {
                    Ui.warn(this, "Wrong username or password.");
                    return;
                }
                if (!rs.getBoolean("active")) {
                    Ui.warn(this, "This account is disabled. Ask the administrator.");
                    return;
                }
                openDashboard(rs.getInt("user_id"), rs.getString("full_name"), rs.getString("role"));
            }
        } catch (SQLException e) {
            Ui.dbError(this, e);
        }
    }

    private void openDashboard(int userId, String name, String role) {
        JFrame next;
        if (role.equals("ADMIN")) {
            next = new AdminFrame(name);
        } else if (role.equals("EMPLOYEE")) {
            next = new EmployeeFrame(userId, name);
        } else {
            next = new CreatorFrame(userId, name);
        }
        next.setVisible(true);
        dispose();   // close the login window
    }
}
