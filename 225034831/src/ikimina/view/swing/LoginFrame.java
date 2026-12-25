package ikimina.view.swing;

import ikimina.controller.Controllers;
import ikimina.i18n.I18n;
import ikimina.i18n.Lang;
import ikimina.model.Member;

import javax.swing.*;
import java.awt.*;

/** VIEW: login window, with a language switch. */
public class LoginFrame {
    private final JFrame frame = new JFrame(I18n.t("login.title") + "  [" + ikimina.db.Storage.status() + "]");

    public LoginFrame(Controllers c, Runnable onSuccess, Runnable onLanguageChange) {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JTextField userField = new JTextField(16);
        JPasswordField passField = new JPasswordField(16);
        JLabel msg = new JLabel(" ");
        msg.setForeground(Color.RED);
        JButton login = new JButton(I18n.t("login.button"));

        JComboBox<Lang> langBox = new JComboBox<>(Lang.values());
        langBox.setSelectedItem(I18n.lang());
        langBox.addActionListener(e -> {
            I18n.set((Lang) langBox.getSelectedItem());
            frame.dispose();
            onLanguageChange.run();
        });

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        JLabel title = new JLabel(I18n.t("app.title"), SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        p.add(title, g);
        g.gridwidth = 1; g.gridy = 1; p.add(new JLabel(I18n.t("login.username")), g);
        g.gridx = 1; p.add(userField, g);
        g.gridx = 0; g.gridy = 2; p.add(new JLabel(I18n.t("login.password")), g);
        g.gridx = 1; p.add(passField, g);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; p.add(msg, g);
        g.gridy = 4; p.add(login, g);
        g.gridy = 5; p.add(new JLabel(I18n.t("login.hint"), SwingConstants.CENTER), g);
        g.gridy = 6; g.gridwidth = 1; p.add(new JLabel(I18n.t("lang.label")), g);
        g.gridx = 1; p.add(langBox, g);

        Runnable doLogin = () -> {
            Member m = c.auth.login(userField.getText(), new String(passField.getPassword()));
            if (m == null) {
                msg.setText(I18n.t("login.wrong"));
                passField.setText("");
            } else {
                frame.dispose();
                onSuccess.run();
            }
        };
        login.addActionListener(e -> doLogin.run());
        passField.addActionListener(e -> doLogin.run());
        frame.setContentPane(p);
        frame.getRootPane().setDefaultButton(login);
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    public void show() { frame.setVisible(true); }
}
