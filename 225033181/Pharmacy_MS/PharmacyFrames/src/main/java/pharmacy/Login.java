package pharmacy;

import java.awt.*;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Login page used for both roles. The Welcome page decides which role is being asked for. */
public class Login extends JFrame {
    private final PharmacyDAO dao = new PharmacyDAO();
    private final Session.Role role;
    private final JTextField userField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JCheckBox showPassword = new JCheckBox("Show password");
    private final JButton loginButton = Theme.primary("Login");
    private final JButton backButton = Theme.danger("Back");
    private final JLabel status = new JLabel(" ");
    private final char defaultEcho = passwordField.getEchoChar();

    public Login(Session.Role role) {
        this.role = role;
        String label = role == Session.Role.ADMIN ? "Admin" : "Worker";
        setTitle(label + " Login - Pharmacy Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.GREEN_PANEL);
        form.setBorder(new EmptyBorder(20, 40, 20, 40));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = Theme.title(label + " Login", 19);
        heading.setHorizontalAlignment(SwingConstants.CENTER);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        form.add(heading, c);

        c.gridwidth = 1; c.gridy = 1; c.weightx = 0;
        form.add(new JLabel("Username"), c);
        c.gridx = 1; c.weightx = 1;
        form.add(userField, c);

        c.gridx = 0; c.gridy = 2; c.weightx = 0;
        form.add(new JLabel("Password"), c);
        c.gridx = 1; c.weightx = 1;
        form.add(passwordField, c);

        showPassword.setOpaque(false);
        c.gridx = 1; c.gridy = 3;
        form.add(showPassword, c);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);
        buttons.add(loginButton);
        buttons.add(backButton);
        c.gridx = 0; c.gridy = 4; c.gridwidth = 2;
        c.insets = new Insets(15, 5, 5, 5);
        form.add(buttons, c);

        JPanel page = Theme.content(this);
        page.add(Theme.title("Pharmacy Management System", 24), BorderLayout.NORTH);
        page.add(form, BorderLayout.CENTER);
        page.add(status, BorderLayout.SOUTH);

        showPassword.addActionListener(e ->
                passwordField.setEchoChar(showPassword.isSelected() ? (char) 0 : defaultEcho));
        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());
        userField.addActionListener(e -> passwordField.requestFocusInWindow());
        backButton.addActionListener(e -> {
            new Welcome().setVisible(true);
            dispose();
        });
        getRootPane().setDefaultButton(loginButton);

        pack();
        setLocationRelativeTo(null);
    }

    private void setBusy(boolean busy) {
        for (Component component : new Component[]{userField, passwordField, showPassword, loginButton, backButton}) {
            component.setEnabled(!busy);
        }
    }

    private void attemptLogin() {
        String username = userField.getText().strip();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter your username and password.");
            return;
        }
        setBusy(true);
        status.setText("Checking...");
        // Database work stays off the Swing event thread, like the other screens.
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                return dao.authenticate(username, password, role);
            }

            @Override protected void done() {
                if (!isDisplayable()) return;
                setBusy(false);
                try {
                    String name = get();
                    if (name == null) {
                        status.setText("Wrong username, password or role.");
                        passwordField.setText("");
                        passwordField.requestFocusInWindow();
                        return;
                    }
                    Session.start(name, role);
                    new MainMenu().setVisible(true);
                    dispose();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    status.setText("Interrupted. Try again.");
                } catch (ExecutionException ex) {
                    status.setText("Check XAMPP MySQL and database.properties, then try again.");
                    JOptionPane.showMessageDialog(Login.this, ex.getCause().getMessage(),
                            "Database message", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();
    }
}
