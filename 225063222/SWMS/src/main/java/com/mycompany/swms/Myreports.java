/*
 * Smart Waste Management System - Smart Waste Management System
 */
package com.mycompany.swms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;

/**
 *
 * @author hp
 */
public class Myreports extends javax.swing.JFrame {
    private int userId;

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Myreports.class.getName());

    /**
     * Creates new form Myreports
     */
  
public Myreports(int userId) {
    this.userId = userId;

    initComponents();
    
    tblReports.addMouseListener(new java.awt.event.MouseAdapter() {
    @Override
    public void mouseClicked(java.awt.event.MouseEvent evt) {

        int row = tblReports.rowAtPoint(evt.getPoint());
        int column = tblReports.columnAtPoint(evt.getPoint());

        if (row >= 0 && column == 5) {

            int reportId = (int) tblReports.getValueAt(row, 0);

            viewReport(reportId);
        }
    }
});
    

    // All reports
    chipAll.addActionListener(e -> {
        setActiveFilter(chipAll);
        loadReports("All");
    });

    // Pending reports
    chipPending.addActionListener(e -> {
        setActiveFilter(chipPending);
        loadReports("Pending");
    });

    // Scheduled reports
    chipScheduled.addActionListener(e -> {
        setActiveFilter(chipScheduled);
        loadReports("Scheduled");
    });

    // Collected reports
    chipCollected.addActionListener(e -> {
        setActiveFilter(chipCollected);
        loadReports("Collected");
    });

    setActiveFilter(chipAll);
    loadReports("All");

    Theme.sidebar(new javax.swing.JButton[]{
        btnHome, btnReport, btnMyReports, btnCollection
    }, btnLogout, lblLogo, 2);

    Theme.card(tableCard);
    Theme.table(tblReports, scrollReports);
    Theme.primaryButton(btnNewReport, 14);

    setMinimumSize(new java.awt.Dimension(1000, 620));
    setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
    setLocationRelativeTo(null);
}

// Highlight selected filter button
private void setActiveFilter(javax.swing.JButton active) {

    javax.swing.JButton[] chips = {
        chipAll, chipPending, chipScheduled, chipCollected
    };

    for (javax.swing.JButton chip : chips) {
        Theme.chip(chip, chip == active);
    }
}

// Load reports according to selected status
private void loadReports(String status) {

    DefaultTableModel model =
            (DefaultTableModel) tblReports.getModel();

    model.setRowCount(0);

    String sql = "SELECT report_id, waste_category, waste_location, "
            + "collection_date, status FROM waste_reports WHERE user_id = ?";

    if (!status.equals("All")) {
        sql += " AND status = ?";
    }

    try (Connection conn = DBConnection.getConnection()) {

        if (conn == null) {
            JOptionPane.showMessageDialog(this,
                    "Database connection failed.");
            return;
        }

        try (PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);

            if (!status.equals("All")) {
                pst.setString(2, status);
            }

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("report_id"),
                        rs.getString("waste_category"),
                        rs.getString("waste_location"),
                        rs.getDate("collection_date"),
                        rs.getString("status"),
                        "View"
                    });
                }
            }
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this,
                "Error loading reports: " + e.getMessage());
    }
}
private void viewReport(int reportId) {

    String sql = "SELECT report_id, waste_category, waste_location, "
            + "description, collection_date, status "
            + "FROM waste_reports WHERE report_id = ? AND user_id = ?";

    try (Connection conn = DBConnection.getConnection()) {

        if (conn == null) {
            JOptionPane.showMessageDialog(this,
                    "Database connection failed.");
            return;
        }

        try (PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, reportId);
            pst.setInt(2, userId);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    String details =
                            "Report ID: " + rs.getInt("report_id")
                            + "\nWaste Category: " + rs.getString("waste_category")
                            + "\nLocation: " + rs.getString("waste_location")
                            + "\nDescription: " + rs.getString("description")
                            + "\nCollection Date: " + rs.getDate("collection_date")
                            + "\nStatus: " + rs.getString("status");

                    JOptionPane.showMessageDialog(
                            this,
                            details,
                            "Waste Report Details",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } else {
                    JOptionPane.showMessageDialog(this,
                            "Report not found.");
                }
            }
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this,
                "Error viewing report: " + e.getMessage());
    }
}


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        sidebar = new javax.swing.JPanel();
        sideTop = new javax.swing.JPanel();
        brandPanel = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        brandText = new javax.swing.JPanel();
        lblBrand = new javax.swing.JLabel();
        lblBrandSub = new javax.swing.JLabel();
        navPanel = new javax.swing.JPanel();
        btnHome = new javax.swing.JButton();
        btnReport = new javax.swing.JButton();
        btnMyReports = new javax.swing.JButton();
        btnCollection = new javax.swing.JButton();
        sideBottom = new javax.swing.JPanel();
        btnLogout = new javax.swing.JButton();
        contentPanel = new javax.swing.JPanel();
        headerPanel = new javax.swing.JPanel();
        titleBox = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        btnNewReport = new javax.swing.JButton();
        reportsBody = new javax.swing.JPanel();
        filterBar = new javax.swing.JPanel();
        chipRow = new javax.swing.JPanel();
        chipAll = new javax.swing.JButton();
        chipPending = new javax.swing.JButton();
        chipScheduled = new javax.swing.JButton();
        chipCollected = new javax.swing.JButton();
        tableCard = new javax.swing.JPanel();
        scrollReports = new javax.swing.JScrollPane();
        tblReports = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Smart Waste Management System");

        mainPanel.setBackground(new java.awt.Color(243, 246, 245));
        mainPanel.setLayout(new java.awt.BorderLayout(0, 0));
        mainPanel.add(sidebar, java.awt.BorderLayout.WEST);
        mainPanel.add(contentPanel, java.awt.BorderLayout.CENTER);

        sidebar.setBackground(new java.awt.Color(15, 61, 54));
        sidebar.setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 16, 22, 16));
        sidebar.setPreferredSize(new java.awt.Dimension(230, 0));
        sidebar.setLayout(new java.awt.BorderLayout(0, 0));
        sidebar.add(sideTop, java.awt.BorderLayout.NORTH);
        sidebar.add(sideBottom, java.awt.BorderLayout.SOUTH);

        sideTop.setBackground(new java.awt.Color(15, 61, 54));
        sideTop.setLayout(new java.awt.BorderLayout(0, 0));
        sideTop.add(brandPanel, java.awt.BorderLayout.NORTH);
        sideTop.add(navPanel, java.awt.BorderLayout.CENTER);

        brandPanel.setBackground(new java.awt.Color(15, 61, 54));
        brandPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 26, 6));
        brandPanel.setLayout(new java.awt.BorderLayout(10, 0));
        brandPanel.add(lblLogo, java.awt.BorderLayout.WEST);
        brandPanel.add(brandText, java.awt.BorderLayout.CENTER);

        lblLogo.setPreferredSize(new java.awt.Dimension(38, 38));

        brandText.setBackground(new java.awt.Color(15, 61, 54));
        brandText.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        brandText.add(lblBrand);
        brandText.add(lblBrandSub);

        lblBrand.setForeground(new java.awt.Color(255, 255, 255));
        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblBrand.setText("SWMS");

        lblBrandSub.setForeground(new java.awt.Color(207, 230, 222));
        lblBrandSub.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblBrandSub.setText("Waste Management");

        navPanel.setBackground(new java.awt.Color(15, 61, 54));
        navPanel.setLayout(new java.awt.GridLayout(4, 1, 0, 6));
        navPanel.add(btnHome);
        navPanel.add(btnReport);
        navPanel.add(btnMyReports);
        navPanel.add(btnCollection);

        btnHome.setBackground(new java.awt.Color(15, 61, 54));
        btnHome.setForeground(new java.awt.Color(207, 230, 222));
        btnHome.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnHome.setFocusPainted(false);
        btnHome.setPreferredSize(new java.awt.Dimension(190, 44));
        btnHome.setText("Home");
        btnHome.addActionListener(this::btnHomeActionPerformed);

        btnReport.setBackground(new java.awt.Color(15, 61, 54));
        btnReport.setForeground(new java.awt.Color(207, 230, 222));
        btnReport.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnReport.setFocusPainted(false);
        btnReport.setPreferredSize(new java.awt.Dimension(190, 44));
        btnReport.setText("Report Waste");
        btnReport.addActionListener(this::btnReportActionPerformed);

        btnMyReports.setBackground(new java.awt.Color(15, 61, 54));
        btnMyReports.setForeground(new java.awt.Color(207, 230, 222));
        btnMyReports.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnMyReports.setFocusPainted(false);
        btnMyReports.setPreferredSize(new java.awt.Dimension(190, 44));
        btnMyReports.setText("My Reports");
        btnMyReports.addActionListener(this::btnMyReportsActionPerformed);

        btnCollection.setBackground(new java.awt.Color(15, 61, 54));
        btnCollection.setForeground(new java.awt.Color(207, 230, 222));
        btnCollection.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCollection.setFocusPainted(false);
        btnCollection.setPreferredSize(new java.awt.Dimension(190, 44));
        btnCollection.setText("Collection Status");
        btnCollection.addActionListener(this::btnCollectionActionPerformed);

        sideBottom.setBackground(new java.awt.Color(15, 61, 54));
        sideBottom.setLayout(new java.awt.GridLayout(1, 1, 0, 0));
        sideBottom.add(btnLogout);

        btnLogout.setBackground(new java.awt.Color(15, 61, 54));
        btnLogout.setForeground(new java.awt.Color(207, 230, 222));
        btnLogout.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLogout.setFocusPainted(false);
        btnLogout.setPreferredSize(new java.awt.Dimension(190, 44));
        btnLogout.setText("Logout");
        btnLogout.addActionListener(this::btnLogoutActionPerformed);

        contentPanel.setBackground(new java.awt.Color(243, 246, 245));
        contentPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(26, 32, 26, 32));
        contentPanel.setLayout(new java.awt.BorderLayout(0, 20));
        contentPanel.add(headerPanel, java.awt.BorderLayout.NORTH);
        contentPanel.add(reportsBody, java.awt.BorderLayout.CENTER);

        headerPanel.setBackground(new java.awt.Color(243, 246, 245));
        headerPanel.setPreferredSize(new java.awt.Dimension(0, 54));
        headerPanel.setLayout(new java.awt.BorderLayout(0, 0));
        headerPanel.add(titleBox, java.awt.BorderLayout.WEST);
        headerPanel.add(btnNewReport, java.awt.BorderLayout.EAST);

        titleBox.setBackground(new java.awt.Color(243, 246, 245));
        titleBox.setLayout(new java.awt.GridLayout(2, 1, 0, 2));
        titleBox.add(lblTitle);
        titleBox.add(lblSubtitle);

        lblTitle.setForeground(new java.awt.Color(28, 43, 39));
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        lblTitle.setText("My reports");

        lblSubtitle.setForeground(new java.awt.Color(93, 111, 105));
        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitle.setText("Follow the status of everything you have reported");

        btnNewReport.setBackground(new java.awt.Color(18, 128, 95));
        btnNewReport.setForeground(new java.awt.Color(255, 255, 255));
        btnNewReport.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNewReport.setFocusPainted(false);
        btnNewReport.setPreferredSize(new java.awt.Dimension(160, 42));
        btnNewReport.setText("+ Report Waste");
        btnNewReport.addActionListener(this::btnNewReportActionPerformed);

        reportsBody.setBackground(new java.awt.Color(243, 246, 245));
        reportsBody.setLayout(new java.awt.BorderLayout(0, 14));
        reportsBody.add(filterBar, java.awt.BorderLayout.NORTH);
        reportsBody.add(tableCard, java.awt.BorderLayout.CENTER);

        filterBar.setBackground(new java.awt.Color(243, 246, 245));
        filterBar.setPreferredSize(new java.awt.Dimension(0, 36));
        filterBar.setLayout(new java.awt.BorderLayout(0, 0));
        filterBar.add(chipRow, java.awt.BorderLayout.WEST);

        chipRow.setBackground(new java.awt.Color(243, 246, 245));
        chipRow.setPreferredSize(new java.awt.Dimension(470, 36));
        chipRow.setLayout(new java.awt.GridLayout(1, 4, 10, 0));
        chipRow.add(chipAll);
        chipRow.add(chipPending);
        chipRow.add(chipScheduled);
        chipRow.add(chipCollected);

        chipAll.setBackground(new java.awt.Color(18, 128, 95));
        chipAll.setForeground(new java.awt.Color(255, 255, 255));
        chipAll.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        chipAll.setFocusPainted(false);
        chipAll.setText("All");

        chipPending.setBackground(new java.awt.Color(255, 255, 255));
        chipPending.setForeground(new java.awt.Color(93, 111, 105));
        chipPending.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        chipPending.setFocusPainted(false);
        chipPending.setText("Pending");

        chipScheduled.setBackground(new java.awt.Color(255, 255, 255));
        chipScheduled.setForeground(new java.awt.Color(93, 111, 105));
        chipScheduled.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        chipScheduled.setFocusPainted(false);
        chipScheduled.setText("Scheduled");

        chipCollected.setBackground(new java.awt.Color(255, 255, 255));
        chipCollected.setForeground(new java.awt.Color(93, 111, 105));
        chipCollected.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        chipCollected.setFocusPainted(false);
        chipCollected.setText("Collected");

        tableCard.setBackground(new java.awt.Color(255, 255, 255));
        tableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 6, 6, 6));
        tableCard.setLayout(new java.awt.BorderLayout(0, 0));
        tableCard.add(scrollReports, java.awt.BorderLayout.CENTER);

        scrollReports.setViewportView(tblReports);

        tblReports.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Report ID", "Waste Type", "Location", "Date", "Status", "Action"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnHomeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHomeActionPerformed
       HOME form = new HOME(userId);
        form.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnHomeActionPerformed

    private void btnReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportActionPerformed
        REPORTWASTE form = new REPORTWASTE(userId);
        form.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnReportActionPerformed

    private void btnMyReportsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMyReportsActionPerformed
        // already on this page
    }//GEN-LAST:event_btnMyReportsActionPerformed

    private void btnCollectionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCollectionActionPerformed
        collection form = new collection(userId);
        form.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnCollectionActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        logout form = new logout(userId);
        form.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnNewReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNewReportActionPerformed
        REPORTWASTE form = new REPORTWASTE(userId);
        form.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnNewReportActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Myreports(0).setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel brandPanel;
    private javax.swing.JPanel brandText;
    private javax.swing.JButton btnCollection;
    private javax.swing.JButton btnHome;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnMyReports;
    private javax.swing.JButton btnNewReport;
    private javax.swing.JButton btnReport;
    private javax.swing.JButton chipAll;
    private javax.swing.JButton chipCollected;
    private javax.swing.JButton chipPending;
    private javax.swing.JPanel chipRow;
    private javax.swing.JButton chipScheduled;
    private javax.swing.JPanel contentPanel;
    private javax.swing.JPanel filterBar;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblBrandSub;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel navPanel;
    private javax.swing.JPanel reportsBody;
    private javax.swing.JScrollPane scrollReports;
    private javax.swing.JPanel sidebar;
    private javax.swing.JPanel sideBottom;
    private javax.swing.JPanel sideTop;
    private javax.swing.JPanel tableCard;
    private javax.swing.JTable tblReports;
    private javax.swing.JPanel titleBox;
    // End of variables declaration//GEN-END:variables
}
