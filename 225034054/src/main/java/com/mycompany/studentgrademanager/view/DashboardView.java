package com.mycompany.studentgrademanager.view;

import com.mycompany.studentgrademanager.controller.LoginController;
import com.mycompany.studentgrademanager.model.User;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class DashboardView extends JFrame {

    private final User currentUser;
    private final JPanel contentPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();

    public DashboardView(User currentUser) {
        this.currentUser = currentUser;
        initUI();
    }

    private void initUI() {
        setTitle("Student Grade Manager - Enterprise Portal");
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(15, 23, 42));
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setLayout(null);

        JLabel lblLogo = new JLabel("PORTAL");
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblLogo.setBounds(30, 30, 150, 30);
        sidebar.add(lblLogo);

        JLabel lblRole = new JLabel(currentUser.getRole() + " DASHBOARD");
        lblRole.setForeground(new Color(148, 163, 184));
        lblRole.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblRole.setBounds(30, 60, 150, 20);
        sidebar.add(lblRole);

        String role = currentUser.getRole();
        int yPos = 110;

        if ("ADMIN".equals(role)) {
            addSidebarButton(sidebar, "Manage System", yPos, "admin");
            addSidebarButton(sidebar, "Audit Log", yPos + 50, "audit");
        } else if ("LECTURER".equals(role)) {
            addSidebarButton(sidebar, "My Modules & Marks", yPos, "lecturer");
        } else if ("STUDENT".equals(role)) {
            addSidebarButton(sidebar, "My Dashboard", yPos, "student");
        }

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBounds(30, 550, 170, 35);
        btnLogout.setBackground(new Color(220, 53, 69));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setBorderPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginView loginView = new LoginView();
                new LoginController(loginView);
                loginView.setVisible(true);
            });
        });
        sidebar.add(btnLogout);

        add(sidebar, BorderLayout.WEST);

        contentPanel.setLayout(cardLayout);
        contentPanel.setBackground(new Color(248, 250, 252));

        if ("ADMIN".equals(role)) {
            contentPanel.add(new AdminPanel(), "admin");
            contentPanel.add(new AuditPanel(), "audit");
            cardLayout.show(contentPanel, "admin");
        } else if ("LECTURER".equals(role)) {
            contentPanel.add(new LecturerPanel(currentUser), "lecturer");
            cardLayout.show(contentPanel, "lecturer");
        } else if ("STUDENT".equals(role)) {
            contentPanel.add(new StudentPanel(currentUser), "student");
            cardLayout.show(contentPanel, "student");
        }

        add(contentPanel, BorderLayout.CENTER);
    }

    private void addSidebarButton(JPanel sidebar, String text, int y, String cardName) {
        JButton btn = new JButton(text);
        btn.setBounds(20, y, 190, 40);
        btn.setBackground(new Color(30, 41, 59));
        btn.setForeground(new Color(203, 213, 225));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> cardLayout.show(contentPanel, cardName));
        sidebar.add(btn);
    }
}