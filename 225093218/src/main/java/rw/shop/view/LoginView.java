package rw.shop.view;

import java.awt.*;
import javax.swing.*;

public class LoginView extends JFrame {
    public final JTextField username = new JTextField(14);
    public final JPasswordField password = new JPasswordField(14);
    public final JButton login = new JButton("Log in");

    public LoginView() {
        super("Shop Credit - Login");
        var p = new JPanel(new GridLayout(0, 2, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        for (var c : new JComponent[]{new JLabel("Username"), username, new JLabel("Password"), password, new JLabel(), login}) p.add(c);
        add(p);
        getRootPane().setDefaultButton(login);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }
}
