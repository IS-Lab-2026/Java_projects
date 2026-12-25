package stepup;

import java.awt.BorderLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** A new content creator makes an account here. Employees are added by the admin. */
public class RegisterDialog extends JDialog {

    private final JTextField fullName = new JTextField(18);
    private final JTextField phone = new JTextField(18);
    private final JTextField username = new JTextField(18);
    private final JPasswordField password = new JPasswordField(18);

    public RegisterDialog(JFrame parent) {
        super(parent, "Register as content creator", true);
        JButton save = new JButton("Create account");
        save.addActionListener(e -> save());
        getRootPane().setDefaultButton(save);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        content.add(Ui.form("Full name", fullName, "Phone", phone,
                "Username", username, "Password", password), BorderLayout.CENTER);
        content.add(save, BorderLayout.SOUTH);
        setContentPane(content);
        pack();
        setLocationRelativeTo(parent);
    }

    private void save() {
        String name = fullName.getText().trim();
        String user = username.getText().trim();
        String pass = new String(password.getPassword());
        if (name.isEmpty() || user.isEmpty() || pass.length() < 6) {
            Ui.warn(this, "Fill in name and username. The password needs 6 characters or more.");
            return;
        }
        try {
            Database.update("INSERT INTO users (full_name, phone, username, password_hash, role) "
                    + "VALUES (?, ?, ?, ?, 'CREATOR')",
                    name, phone.getText().trim(), user, PasswordUtil.hash(pass));
            Ui.info(this, "Account created. You can login now.");
            dispose();
        } catch (SQLException e) {
            if (Ui.isDuplicate(e)) {
                Ui.warn(this, "This username is already used. Choose another one.");
            } else {
                Ui.dbError(this, e);
            }
        }
    }
}
