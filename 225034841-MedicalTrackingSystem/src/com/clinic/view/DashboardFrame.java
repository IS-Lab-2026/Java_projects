package com.clinic.view;

import com.clinic.model.User;
import java.awt.*;
import javax.swing.*;

public class DashboardFrame extends JFrame {

    private final User currentUser;
    private final JTabbedPane tabbedPane = new JTabbedPane();
    private PatientPanel patientPanel;
    private VisitTreatmentPanel visitTreatmentPanel;
    private HistoryPanel historyPanel;
    private BillingPanel billingPanel;

    public DashboardFrame(User user) {
        this.currentUser = user;
        setTitle("Medical Tracking & Treatment History Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 740);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Top navigation bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(15, 82, 130));
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel lblApp = new JLabel("Medical Tracking & Treatment History System");
        lblApp.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblApp.setForeground(Color.WHITE);

        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightInfo.setOpaque(false);

        JLabel lblUser = new JLabel("Logged in: " + currentUser.getFullName() + " [" + currentUser.getRole() + "]");
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        rightInfo.add(lblUser);
        rightInfo.add(btnLogout);

        topBar.add(lblApp, BorderLayout.WEST);
        topBar.add(rightInfo, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Tabs based on user role
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        String role = currentUser.getRole();

        if ("ACCOUNTANT".equalsIgnoreCase(role)) {
            billingPanel = new BillingPanel(currentUser);
            tabbedPane.addTab("Billing & Accounting", billingPanel);
        } else {
            patientPanel = new PatientPanel(currentUser);
            visitTreatmentPanel = new VisitTreatmentPanel(currentUser);
            historyPanel = new HistoryPanel(currentUser);

            tabbedPane.addTab("Patient Management", patientPanel);
            tabbedPane.addTab("Visits & Treatments", visitTreatmentPanel);
            tabbedPane.addTab("Treatment History & Reports", historyPanel);

            if ("ADMIN".equalsIgnoreCase(role)) {
                billingPanel = new BillingPanel(currentUser);
                tabbedPane.addTab("Billing & Accounting", billingPanel);
                tabbedPane.addTab("Staff Management", new StaffPanel(currentUser));
            }
        }

        tabbedPane.addChangeListener(e -> {
            Component selected = tabbedPane.getSelectedComponent();
            if (selected == visitTreatmentPanel && visitTreatmentPanel != null) {
                visitTreatmentPanel.refreshData();
            } else if (selected == historyPanel && historyPanel != null) {
                historyPanel.refreshPatients();
            } else if (selected == billingPanel && billingPanel != null) {
                billingPanel.refreshData();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
    }
}