
package com.profitline.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JLabel message = new JLabel(" ");
    private final JButton login = new JButton("Sign In");

    public LoginFrame(java.util.function.BiConsumer<String,String> action) {

        setTitle("ProfitLine | Login");
        setSize(480, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(new Color(241,245,250));

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(35,35,35,35));
        card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(360,430));

        JLabel brand = new JLabel("PROFITLINE");
        brand.setFont(new Font("SansSerif",Font.BOLD,27));
        brand.setForeground(new Color(20,35,59));
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("BUSINESS MANAGEMENT SYSTEM");
        subtitle.setFont(new Font("SansSerif",Font.PLAIN,10));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(brand);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(35));

        card.add(new JLabel("Username"));
        username.setMaximumSize(new Dimension(300,40));
        card.add(username);

        card.add(Box.createVerticalStrut(15));
        card.add(new JLabel("Password"));
        password.setMaximumSize(new Dimension(300,40));
        card.add(password);

        card.add(Box.createVerticalStrut(15));

        message.setForeground(Color.RED);
        card.add(message);

        card.add(Box.createVerticalStrut(10));

        login.setBackground(new Color(49,105,190));
        login.setForeground(Color.WHITE);
        login.setFocusPainted(false);
        login.setMaximumSize(new Dimension(300,42));
        card.add(login);

        login.addActionListener(e -> action.accept(
                username.getText().trim(),
                new String(password.getPassword())
        ));

        getRootPane().setDefaultButton(login);

        background.add(card);
        add(background);
    }

    public void showError(String text) {
        message.setText(text);
        password.setText("");
    }

    public void closeWindow() {
        dispose();
    }
}
