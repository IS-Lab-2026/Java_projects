package com.mycompany.mudiclinic;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class StaffDashboard extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainContentPanel;

    public StaffDashboard() {
        setTitle("MUDI CLINIC - Staff Dashboard");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- LEFT SIDEBAR ---
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(27, 73, 101));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel lblBrand = new JLabel("MUDI CLINIC");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblBrand.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        sidebar.add(lblBrand);

        sidebar.add(createMenuButton("Dashboard", "DASHBOARD"));
        sidebar.add(createMenuButton("Patients", "PATIENTS"));
        sidebar.add(createMenuButton("Doctors", "DOCTORS"));
        sidebar.add(createMenuButton("Appointments", "APPOINTMENTS"));
        sidebar.add(createMenuButton("Reports", "REPORTS"));
        sidebar.add(Box.createVerticalGlue());

        JButton btnLogout = createMenuButton("Logout", "LOGOUT");
        btnLogout.setForeground(new Color(255, 180, 180));
        sidebar.add(btnLogout);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        // --- TOP BAR ---
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setPreferredSize(new Dimension(0, 50));
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));

        JLabel lblWelcome = new JLabel("  Welcome, Clinic Staff");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblWelcome.setForeground(new Color(27, 73, 101));
        topBar.add(lblWelcome, BorderLayout.WEST);

        // --- MAIN CONTENT ---
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(new Color(244, 246, 248));

        mainContentPanel.add(new DashboardOverviewPanel(), "DASHBOARD");
        mainContentPanel.add(new PatientPanel(), "PATIENTS");
        mainContentPanel.add(new DoctorPanel(), "DOCTORS");
        mainContentPanel.add(new AppointmentPanel(), "APPOINTMENTS");
        mainContentPanel.add(new ReportsPanel(), "REPORTS");

        add(sidebar, BorderLayout.WEST);
        add(topBar, BorderLayout.NORTH);
        add(mainContentPanel, BorderLayout.CENTER);
    }

    private JButton createMenuButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(27, 73, 101));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setMaximumSize(new Dimension(220, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener((ActionEvent e) -> {
            if (cardName.equals("LOGOUT")) {
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    this.dispose();
                    new LoginFrame().setVisible(true);
                }
            } else {
                cardLayout.show(mainContentPanel, cardName);
            }
        });
        return btn;
    }
}