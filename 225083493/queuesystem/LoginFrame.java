package queuesystem;

import java.sql.SQLException;
import javax.swing.*;

/** First screen. The role decides which screen opens next. */
public class LoginFrame extends JFrame {
    private final Database db;
    private final QueueController controller;
    private final JRadioButton visitorRadio = new JRadioButton("Visitor", true);
    private final JRadioButton staffRadio = new JRadioButton("Staff");
    private final JTextField userField = new JTextField();
    private final JPasswordField passField = new JPasswordField();
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);

    public LoginFrame(Database db, QueueController controller) {
        super("Smart Queue System - Login");
        this.db = db;
        this.controller = controller;
        ButtonGroup group = new ButtonGroup();
        group.add(visitorRadio);
        group.add(staffRadio);
        JPanel roles = new JPanel();
        roles.add(visitorRadio);
        roles.add(staffRadio);
        userField.setEnabled(false);
        visitorRadio.addActionListener(e -> userField.setEnabled(false));
        staffRadio.addActionListener(e -> userField.setEnabled(true));
        JButton login = new JButton("Log in");
        login.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(login);

        JPanel p = new JPanel(new java.awt.GridLayout(0, 1, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        p.add(new JLabel("I am a:", SwingConstants.CENTER));
        p.add(roles);
        p.add(new JLabel("Staff username (staff only)"));
        p.add(userField);
        p.add(new JLabel("Password"));
        p.add(passField);
        p.add(login);
        p.add(message);
        add(p);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        String name = visitorRadio.isSelected() ? "visitor" : userField.getText().trim();
        try {
            User user = db.login(name, new String(passField.getPassword()));
            if (user == null) {
                message.setText("Wrong username or password.");
                passField.setText("");
                return;
            }
            new MainFrame(controller, user, () -> new LoginFrame(db, controller).setVisible(true)).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            message.setText("Database error: " + ex.getMessage());
        }
    }
}
