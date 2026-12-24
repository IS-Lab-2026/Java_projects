/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

/**
 *
 * @author maria
 */

    

import javax.swing.*;
import java.awt.*;

public class LoginView extends JFrame {
    public JTextField txtUsername = new JTextField(15);
    public JPasswordField txtPassword = new JPasswordField(15);
    public JButton btnLogin = new JButton("Login");

    public LoginView() {
        setTitle("POS System - Login");
        setSize(340, 180);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Username:"));
        panel.add(txtUsername);
        panel.add(new JLabel("Password:"));
        panel.add(txtPassword);
        panel.add(new JLabel(""));
        panel.add(btnLogin);

        add(panel);
    }
}

