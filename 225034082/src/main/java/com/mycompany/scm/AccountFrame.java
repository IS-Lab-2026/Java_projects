package com.mycompany.scm;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** My Account: EVERY role can change their own password and their own username here. */
public class AccountFrame extends JFrame implements ActionListener {

    JPasswordField currentField, newPassField, confirmField;
    JTextField newNameField;
    JButton passBtn, nameBtn, backBtn;

    public AccountFrame() {
        setTitle("SCM - My Account  [" + Ui.VERSION + "]");
        setSize(380, 400);
        setLayout(null);
        Ui.theme(this);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        Ui.header(this, "My Account", 380, 60);
        Ui.label(this, "Logged in as:  " + Session.username + "  (" + Session.role + ")", 20, 70, 330);

        Ui.label(this, "Current password", 20, 105, 125);
        currentField = Ui.passwordField(this, 150, 105, 190);
        Ui.label(this, "New password", 20, 140, 125);
        newPassField = Ui.passwordField(this, 150, 140, 190);
        Ui.label(this, "Confirm password", 20, 175, 125);
        confirmField = Ui.passwordField(this, 150, 175, 190);
        passBtn = Ui.button(this, "Change Password", 150, 210, 190, this);

        Ui.label(this, "New username", 20, 265, 125);
        newNameField = Ui.field(this, 150, 265, 190);
        nameBtn = Ui.button(this, "Change Username", 150, 300, 190, this);
        backBtn = Ui.button(this, "Back", 20, 300, 110, this);
    }

    // true if the typed current password is right
    private boolean currentPasswordOk() {
        String current = new String(currentField.getPassword());
        String count = DB.getValue("SELECT COUNT(*) FROM users WHERE username=? AND password=SHA2(?,256)",
                Session.username, current);
        if (count != null && count.equals("1")) {
            return true;
        }
        JOptionPane.showMessageDialog(this, "The current password is wrong.");
        return false;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == backBtn) {
            dispose();
        } else if (source == passBtn) {
            String newPass = new String(newPassField.getPassword());
            String confirm = new String(confirmField.getPassword());
            if (newPass.length() < 4) {
                JOptionPane.showMessageDialog(this, "The new password must have at least 4 characters.");
                return;
            }
            if (!newPass.equals(confirm)) {
                JOptionPane.showMessageDialog(this, "The new password and the confirmation are not the same.");
                return;
            }
            if (!currentPasswordOk()) {
                return;
            }
            DB.run("UPDATE users SET password=SHA2(?,256) WHERE username=?", newPass, Session.username);
            currentField.setText("");
            newPassField.setText("");
            confirmField.setText("");
            JOptionPane.showMessageDialog(this, "Password changed. Use the new one next time you log in.");
        } else if (source == nameBtn) {
            String newName = newNameField.getText().trim();
            if (newName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Type the new username.");
                return;
            }
            if (!currentPasswordOk()) {
                return;
            }
            int rows = DB.renameUser(Session.username, newName);
            if (rows == 1) {
                Session.username = newName;
                newNameField.setText("");
                currentField.setText("");
                JOptionPane.showMessageDialog(this, "Username changed to " + newName + ". Use it next time you log in.");
            } else {
                JOptionPane.showMessageDialog(this, "That username is already used. Choose another one.");
            }
        }
    }
}
