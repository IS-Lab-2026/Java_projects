package com.mycompany.scm;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JTextPane;

/** Admin only: add users, reset passwords, enable / disable accounts. */
public class UsersFrame extends JFrame implements ActionListener {

    JTextField usernameField, fullNameField, newNameField;
    JPasswordField passField;
    JComboBox<String> roleBox;
    JButton addBtn, resetBtn, toggleBtn, renameBtn, listBtn, backBtn;
    JTextPane list;

    String listSql = "SELECT username AS Username, full_name AS `Full name`, role AS Role, "
            + "IF(active=1,'Active','Disabled') AS Status FROM users ORDER BY user_id";

    public UsersFrame() {
        setTitle("SCM - Users  [" + Ui.VERSION + "]");
        setSize(760, 420);
        setLayout(null);
        Ui.theme(this);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        usernameField = Ui.row(this, "Username", 20);
        fullNameField = Ui.row(this, "Full name", 55);
        Ui.label(this, "Password", 20, 90, 125);
        passField = new JPasswordField();
        passField.setBounds(150, 90, 185, 25);
        add(passField);
        Ui.label(this, "Role", 20, 125, 125);
        roleBox = Ui.combo(this, Session.ROLES, 150, 125, 185);
        newNameField = Ui.row(this, "New username", 160);

        addBtn    = Ui.button(this, "Add User",       20, 210, 150, this);
        resetBtn  = Ui.button(this, "Reset Password", 185, 210, 150, this);
        toggleBtn = Ui.button(this, "Enable/Disable", 20, 250, 150, this);
        listBtn   = Ui.button(this, "Show Users",     185, 250, 150, this);
        renameBtn = Ui.button(this, "Rename User",    20, 290, 150, this);
        backBtn   = Ui.button(this, "Back",           185, 290, 150, this);

        list = Ui.listPane(this, 360, 20, 370, 340);
        DB.showTable(list, listSql);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        String username = usernameField.getText().trim();
        String password = new String(passField.getPassword());

        // second lock: only Admin may change users (the menu already hides this screen from others)
        if (!Session.isRole("Admin")) {
            JOptionPane.showMessageDialog(this, "Only Admin can manage users.");
            dispose();
            return;
        }

        if (source == backBtn) {
            dispose();
        } else if (source == listBtn) {
            DB.showTable(list, listSql);
        } else if (source == addBtn) {
            String fullName = fullNameField.getText().trim();
            if (username.isEmpty() || fullName.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill username, full name and password.");
                return;
            }
            int rows = DB.run("INSERT INTO users (username, password, full_name, role) VALUES (?, SHA2(?,256), ?, ?)",
                    username, password, fullName, roleBox.getSelectedItem().toString());
            if (rows == -1) {
                JOptionPane.showMessageDialog(this, "Could not add user (username may already exist).");
            } else {
                JOptionPane.showMessageDialog(this, "User added.");
                DB.showTable(list, listSql);
            }
        } else if (source == resetBtn) {
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Type the username and the new password.");
                return;
            }
            int rows = DB.run("UPDATE users SET password=SHA2(?,256) WHERE username=?", password, username);
            if (rows == 1) {
                JOptionPane.showMessageDialog(this, "Password changed.");
            } else {
                JOptionPane.showMessageDialog(this, "User not found.");
            }
        } else if (source == renameBtn) {
            renameUser(username, newNameField.getText().trim());
        } else if (source == toggleBtn) {
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Type the username.");
                return;
            }
            if (username.equals(Session.username)) {
                JOptionPane.showMessageDialog(this, "You cannot disable your own account.");
                return;
            }
            int rows = DB.run("UPDATE users SET active = 1 - active WHERE username=?", username);
            if (rows == 1) {
                DB.showTable(list, listSql);
            } else {
                JOptionPane.showMessageDialog(this, "User not found.");
            }
        }
    }

    // Changes a username. Old records keep working because we also update the
    // "who did it" columns in the other tables.
    private void renameUser(String oldName, String newName) {
        if (oldName.isEmpty() || newName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Type the current username and the New username.");
            return;
        }
        int rows = DB.renameUser(oldName, newName);
        if (rows == -1) {
            JOptionPane.showMessageDialog(this, "That username is already used. Choose another one.");
            return;
        }
        if (rows == 0) {
            JOptionPane.showMessageDialog(this, "User not found.");
            return;
        }
        if (oldName.equals(Session.username)) {
            Session.username = newName;        // we renamed ourselves
        }
        newNameField.setText("");
        usernameField.setText(newName);
        JOptionPane.showMessageDialog(this, "Username changed to " + newName + ".");
        DB.showTable(list, listSql);
    }
}
