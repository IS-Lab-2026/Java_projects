package com.mycompany.scm;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Login screen: checks username + password in the database, then opens the main menu. */
public class LoginFrame extends JFrame implements ActionListener {

    JTextField userField;
    JPasswordField passField;
    JButton loginButton, exitButton;

    public LoginFrame() {
        setTitle("SCM - Login  [" + Ui.VERSION + "]");
        setSize(380, 300);
        setLayout(null);
        Ui.theme(this);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Ui.header(this, "Supply Chain Management", 380, 70);

        Ui.label(this, "Username", 40, 100, 80);
        userField = Ui.field(this, 130, 100, 190);
        Ui.label(this, "Password", 40, 140, 80);
        passField = new JPasswordField();
        passField.setBounds(130, 140, 190, 25);
        add(passField);

        loginButton = Ui.button(this, "Login", 130, 190, 90, this);
        exitButton = Ui.button(this, "Exit", 230, 190, 90, this);
        passField.addActionListener(this);      // Enter key in the password box = Login
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == exitButton) {
            System.exit(0);
        } else {
            login();
        }
    }

    private void login() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username and password.");
            return;
        }
        String[] user = DB.getRow(
                "SELECT username, full_name, role FROM users WHERE username=? AND password=SHA2(?,256) AND active=1",
                username, password);
        if (user == null) {
            if (DB.error.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Wrong username or password.");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Cannot reach the database.\nIs XAMPP MySQL started and scm_db imported?\n\n" + DB.error);
            }
            return;
        }
        Session.username = user[0];
        Session.fullName = user[1];
        Session.role = user[2];
        new MainMenuFrame().setVisible(true);
        dispose();
    }
}
