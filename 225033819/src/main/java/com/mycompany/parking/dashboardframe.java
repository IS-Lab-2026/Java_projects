/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.parking;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.WindowConstants;

/**
 *
 * @author alain
 */
public class dashboardframe extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(dashboardframe.class.getName());

    private static final int TOTAL_SLOTS = 50;

    private final maindashboardframe parentFrame;

    /**
     * Creates new form dashboardframe
     */
    public dashboardframe() {
        this(null);
    }

    public dashboardframe(maindashboardframe parentFrame) {
        this.parentFrame = parentFrame;
        initComponents();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parentFrame != null ? parentFrame : null);
        styleDashboardCards();
        refreshDashboardStats();
        attachCloseReturnHandler();
    }

    private void attachCloseReturnHandler() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                returnToMainDashboard();
            }
        });
    }

    private void returnToMainDashboard() {
        if (parentFrame != null) {
            parentFrame.setLocationRelativeTo(this);
            parentFrame.setVisible(true);
            parentFrame.toFront();
        } else {
            maindashboardframe main = new maindashboardframe();
            main.setLocationRelativeTo(this);
            main.setVisible(true);
        }
        dispose();
    }

    private void styleDashboardCards() {
        Color navy = new Color(8, 53, 130);
        Color green = new Color(22, 163, 74);
        Color amber = new Color(217, 119, 6);
        Color cardBg = Color.WHITE;

        pnlTotalParked.setBackground(cardBg);
        pnlTotalParked.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, navy),
                BorderFactory.createLineBorder(new Color(220, 226, 236), 1)
        ));

        pnlAvailableSlots.setBackground(cardBg);
        pnlAvailableSlots.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, green),
                BorderFactory.createLineBorder(new Color(220, 226, 236), 1)
        ));

        pnlActiveSessions.setBackground(cardBg);
        pnlActiveSessions.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, amber),
                BorderFactory.createLineBorder(new Color(220, 226, 236), 1)
        ));

        lblTotalParkedTitle.setForeground(new Color(90, 102, 122));
        lblAvailableSlotsTitle.setForeground(new Color(90, 102, 122));
        lblActiveSessionsTitle.setForeground(new Color(90, 102, 122));

        lblTotalParked.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTotalParked.setForeground(navy);

        lblAvailableSlots.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblAvailableSlots.setForeground(green);

        lblActiveSessions.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblActiveSessions.setForeground(amber);

        prgOccupancy.setStringPainted(true);
        prgOccupancy.setForeground(navy);
    }

    private int getParkedVehicleCount() {
        try {
            return new ParkingDAO().getParkedVehicleCount();
        } catch (java.sql.SQLException ex) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Failed to load parked vehicle count:\n" + ex.getMessage(),
                    "Database Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
            return 0;
        }
    }

    private void refreshDashboardStats() {
        int parked = getParkedVehicleCount();
        int available = Math.max(0, TOTAL_SLOTS - parked);
        int active = parked;
        int occupancyPercent = (TOTAL_SLOTS > 0)
                ? (int) Math.round((parked * 100.0) / TOTAL_SLOTS)
                : 0;

        lblTotalParked.setText(String.valueOf(parked));
        lblAvailableSlots.setText(String.valueOf(available));
        lblActiveSessions.setText(String.valueOf(active));

        prgOccupancy.setValue(occupancyPercent);
        prgOccupancy.setString("Lot Occupancy: " + occupancyPercent + "% (" + parked + " / " + TOTAL_SLOTS + " slots)");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        pnlTotalParked = new javax.swing.JPanel();
        lblTotalParkedTitle = new javax.swing.JLabel();
        lblTotalParked = new javax.swing.JLabel();
        pnlAvailableSlots = new javax.swing.JPanel();
        lblAvailableSlotsTitle = new javax.swing.JLabel();
        lblAvailableSlots = new javax.swing.JLabel();
        pnlActiveSessions = new javax.swing.JPanel();
        lblActiveSessionsTitle = new javax.swing.JLabel();
        lblActiveSessions = new javax.swing.JLabel();
        prgOccupancy = new javax.swing.JProgressBar();
        btnRefresh = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("PARKEASE - Dashboard");
        getContentPane().setBackground(new java.awt.Color(241, 245, 249));

        pnlHeader.setBackground(new java.awt.Color(8, 53, 130));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(255, 255, 255));
        lblTitle.setText("PARKEASE OVERVIEW");

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(203, 213, 225));
        lblSubtitle.setText("Live parking summary and slot availability");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitle)
                    .addComponent(lblSubtitle))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblTitle)
                .addGap(2, 2, 2)
                .addComponent(lblSubtitle)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        lblTotalParkedTitle.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTotalParkedTitle.setText("TOTAL PARKED");

        lblTotalParked.setText("0");

        javax.swing.GroupLayout pnlTotalParkedLayout = new javax.swing.GroupLayout(pnlTotalParked);
        pnlTotalParked.setLayout(pnlTotalParkedLayout);
        pnlTotalParkedLayout.setHorizontalGroup(
            pnlTotalParkedLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalParkedLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlTotalParkedLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTotalParkedTitle)
                    .addComponent(lblTotalParked))
                .addContainerGap(86, Short.MAX_VALUE))
        );
        pnlTotalParkedLayout.setVerticalGroup(
            pnlTotalParkedLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalParkedLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblTotalParkedTitle)
                .addGap(8, 8, 8)
                .addComponent(lblTotalParked)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        lblAvailableSlotsTitle.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAvailableSlotsTitle.setText("AVAILABLE SLOTS");

        lblAvailableSlots.setText("50");

        javax.swing.GroupLayout pnlAvailableSlotsLayout = new javax.swing.GroupLayout(pnlAvailableSlots);
        pnlAvailableSlots.setLayout(pnlAvailableSlotsLayout);
        pnlAvailableSlotsLayout.setHorizontalGroup(
            pnlAvailableSlotsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAvailableSlotsLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlAvailableSlotsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblAvailableSlotsTitle)
                    .addComponent(lblAvailableSlots))
                .addContainerGap(80, Short.MAX_VALUE))
        );
        pnlAvailableSlotsLayout.setVerticalGroup(
            pnlAvailableSlotsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAvailableSlotsLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblAvailableSlotsTitle)
                .addGap(8, 8, 8)
                .addComponent(lblAvailableSlots)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        lblActiveSessionsTitle.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblActiveSessionsTitle.setText("ACTIVE SESSIONS");

        lblActiveSessions.setText("0");

        javax.swing.GroupLayout pnlActiveSessionsLayout = new javax.swing.GroupLayout(pnlActiveSessions);
        pnlActiveSessions.setLayout(pnlActiveSessionsLayout);
        pnlActiveSessionsLayout.setHorizontalGroup(
            pnlActiveSessionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlActiveSessionsLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlActiveSessionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblActiveSessionsTitle)
                    .addComponent(lblActiveSessions))
                .addContainerGap(80, Short.MAX_VALUE))
        );
        pnlActiveSessionsLayout.setVerticalGroup(
            pnlActiveSessionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlActiveSessionsLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblActiveSessionsTitle)
                .addGap(8, 8, 8)
                .addComponent(lblActiveSessions)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        prgOccupancy.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N

        btnRefresh.setBackground(new java.awt.Color(8, 53, 130));
        btnRefresh.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(255, 255, 255));
        btnRefresh.setText("Refresh");
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);

        btnBack.setBackground(new java.awt.Color(226, 232, 240));
        btnBack.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnBack.setForeground(new java.awt.Color(30, 41, 59));
        btnBack.setText("Back");
        btnBack.setFocusPainted(false);
        btnBack.addActionListener(this::btnBackActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(prgOccupancy, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pnlTotalParked, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(pnlAvailableSlots, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(pnlActiveSessions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(20, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTotalParked, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlAvailableSlots, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlActiveSessions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addComponent(prgOccupancy, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {
        refreshDashboardStats();
    }

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {
        returnToMainDashboard();
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new dashboardframe().setVisible(true));
    }

    // Variables declaration - do not modify
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JLabel lblActiveSessions;
    private javax.swing.JLabel lblActiveSessionsTitle;
    private javax.swing.JLabel lblAvailableSlots;
    private javax.swing.JLabel lblAvailableSlotsTitle;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotalParked;
    private javax.swing.JLabel lblTotalParkedTitle;
    private javax.swing.JPanel pnlActiveSessions;
    private javax.swing.JPanel pnlAvailableSlots;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTotalParked;
    private javax.swing.JProgressBar prgOccupancy;
    // End of variables declaration
}