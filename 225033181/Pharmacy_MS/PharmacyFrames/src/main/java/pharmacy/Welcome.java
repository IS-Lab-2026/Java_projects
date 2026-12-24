package pharmacy;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Welcome extends JFrame {
    public Welcome() {
        setTitle("Pharmacy Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel heading = Theme.title("Welcome", 19);
        heading.setHorizontalAlignment(SwingConstants.CENTER);

        JButton adminLogin = Theme.primary("Admin Login");
        JButton workerLogin = Theme.primary("Worker Login");
        JButton exitButton = Theme.soft("Exit");
        for (JButton button : new JButton[]{adminLogin, workerLogin, exitButton}) {
            button.setPreferredSize(new Dimension(220, 42));
        }
        adminLogin.addActionListener(e -> openLogin(Session.Role.ADMIN));
        workerLogin.addActionListener(e -> openLogin(Session.Role.WORKER));
        exitButton.addActionListener(e -> System.exit(0));

        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 12));
        menu.setBackground(Theme.GREEN_PANEL);
        menu.setBorder(new EmptyBorder(20, 90, 24, 90));
        menu.add(heading);
        menu.add(adminLogin);
        menu.add(workerLogin);
        menu.add(exitButton);

        JPanel page = Theme.content(this);
        page.add(Theme.title("Pharmacy Management System", 24), BorderLayout.NORTH);
        page.add(menu, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }

    private void openLogin(Session.Role role) {
        new Login(role).setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Welcome().setVisible(true));
    }
}
