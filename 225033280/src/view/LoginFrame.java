/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

/**
 *
 * @author Gueest
 */
import controller.AuthController;
import model.User;
import java.awt.*;
import javax.swing.*;
public class LoginFrame extends JFrame {
    private final AuthController auth = new AuthController();

    public LoginFrame() {
        setTitle("Blood Bank Management System - Login");
        setSize(420, 320);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Login", buildLoginPanel());
        tabs.add("Register", buildRegisterPanel());
        add(tabs);
    }

    private JPanel buildLoginPanel() {
        JPanel p = new JPanel(new GridLayout(4, 2, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        JButton btnLogin = new JButton("Sign In");
        JLabel lblMsg = new JLabel("");

        p.add(new JLabel("Username:")); p.add(txtUser);
        p.add(new JLabel("Password:")); p.add(txtPass);
        p.add(btnLogin); p.add(lblMsg);

        btnLogin.addActionListener(e -> {
            try {
                User u = auth.login(txtUser.getText(), new String(txtPass.getPassword()));
                if (u == null) {
                    lblMsg.setText("Invalid credentials");
                    return;
                }
                new MainDashboardFrame(u).setVisible(true);
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        return p;
    }

    private JPanel buildRegisterPanel() {
        JPanel p = new JPanel(new GridLayout(6, 2, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        JTextField txtName = new JTextField();
        JTextField txtFacility = new JTextField();
        JComboBox<String> cmbRole = new JComboBox<>(new String[]{"ADMIN", "STAFF", "HOSPITAL", "DONOR"});
        JButton btnReg = new JButton("Create Account");

        p.add(new JLabel("Username:")); p.add(txtUser);
        p.add(new JLabel("Password:")); p.add(txtPass);
        p.add(new JLabel("Full Name:")); p.add(txtName);
        p.add(new JLabel("Facility/Org:")); p.add(txtFacility);
        p.add(new JLabel("Role:")); p.add(cmbRole);
        p.add(new JLabel("")); p.add(btnReg);

        try {
            if (!auth.hasAnyUsers()) {
                cmbRole.setSelectedItem("ADMIN");
            }
        } catch (Exception ignored) { }

        btnReg.addActionListener(e -> {
            try {
                boolean ok = auth.register(
                    txtUser.getText(), new String(txtPass.getPassword()),
                    (String) cmbRole.getSelectedItem(), txtName.getText(), txtFacility.getText()
                );
                JOptionPane.showMessageDialog(this, ok ? "Account created. Switch to Login." : "Registration failed.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        return p;
    }
}
