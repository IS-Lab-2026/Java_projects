
package com.mycompany.swms;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ADMIN extends JFrame {

    private int adminId;

    private final Color SIDEBAR = new Color(15, 61, 54);
    private final Color BACKGROUND = new Color(243, 246, 245);
    private final Color GREEN = new Color(18, 128, 95);
    private final Color TEXT = new Color(28, 43, 39);
    private final Color MUTED = new Color(93, 111, 105);

    private JTable tblReports;
    private DefaultTableModel model;

    private JLabel lblTotal, lblPending, lblScheduled, lblCollected;
    private JComboBox<String> cmbStatus;

    // CONSTRUCTOR
    public ADMIN(int adminId) {

        this.adminId = adminId;

        // CHECK ADMIN PERMISSION
        if (!isAdmin()) {
            JOptionPane.showMessageDialog(
                    null,
                    "Access denied! Admin permission required."
            );

            new LOGIN().setVisible(true);
            dispose();
            return;
        }

        setTitle("SWMS - Admin Dashboard");
        setSize(1200, 700);
        setMinimumSize(new Dimension(1000, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        getContentPane().setBackground(BACKGROUND);

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 16, 20, 16));

        JLabel logo = new JLabel("SWMS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 27));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel brand = new JLabel("Waste Management");
        brand.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        brand.setForeground(new Color(207, 230, 222));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(3));
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(55));

        JLabel menuTitle = new JLabel("ADMIN MENU");
        menuTitle.setForeground(new Color(160, 190, 180));
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(menuTitle);
        sidebar.add(Box.createVerticalStrut(15));

        JButton btnDashboard = createSidebarButton("Dashboard");
        JButton btnReports = createSidebarButton("Manage Reports");

        sidebar.add(btnDashboard);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnReports);

        sidebar.add(Box.createVerticalGlue());

        JButton btnLogout = createSidebarButton("Logout");
        sidebar.add(btnLogout);

        add(sidebar, BorderLayout.WEST);

        // MAIN CONTENT
        JPanel main = new JPanel(new BorderLayout(0, 22));
        main.setBackground(BACKGROUND);
        main.setBorder(BorderFactory.createEmptyBorder(30, 30, 25, 30));

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setBackground(BACKGROUND);

        JLabel title = new JLabel("Admin Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Monitor and manage all waste collection reports"
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        // STATISTICS
        JPanel stats = new JPanel(new GridLayout(1, 4, 15, 0));
        stats.setBackground(BACKGROUND);

        lblTotal = new JLabel("0");
        lblPending = new JLabel("0");
        lblScheduled = new JLabel("0");
        lblCollected = new JLabel("0");

        stats.add(createStatCard("Total Reports", lblTotal));
        stats.add(createStatCard("Pending", lblPending));
        stats.add(createStatCard("Scheduled", lblScheduled));
        stats.add(createStatCard("Collected", lblCollected));

        JPanel top = new JPanel(new BorderLayout(0, 22));
        top.setBackground(BACKGROUND);
        top.add(heading, BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);

        main.add(top, BorderLayout.NORTH);

        // REPORTS TABLE
        JPanel tableCard = new JPanel(new BorderLayout(0, 15));
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 233, 229)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JPanel tableHeading = new JPanel(new BorderLayout());
        tableHeading.setBackground(Color.WHITE);

        JLabel tableTitle = new JLabel("All Waste Reports");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(TEXT);

        JButton btnRefresh = new JButton("Refresh");
        styleButton(btnRefresh);

        tableHeading.add(tableTitle, BorderLayout.WEST);
        tableHeading.add(btnRefresh, BorderLayout.EAST);

        model = new DefaultTableModel(
                new String[]{
                    "Report ID", "User ID", "Waste Type",
                    "Location", "Collection Date", "Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblReports = new JTable(model);
        tblReports.setRowHeight(42);
        tblReports.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblReports.setForeground(TEXT);
        tblReports.setGridColor(new Color(235, 240, 237));
        tblReports.setShowVerticalLines(false);
        tblReports.setSelectionBackground(new Color(220, 240, 231));
        tblReports.setSelectionForeground(TEXT);

        tblReports.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );
        tblReports.getTableHeader().setBackground(
                new Color(243, 246, 245)
        );
        tblReports.getTableHeader().setForeground(TEXT);
        tblReports.getTableHeader().setPreferredSize(
                new Dimension(0, 42)
        );

        JScrollPane scroll = new JScrollPane(tblReports);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel updatePanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );
        updatePanel.setBackground(Color.WHITE);

        JLabel statusLabel = new JLabel("Update selected report:");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statusLabel.setForeground(TEXT);

        cmbStatus = new JComboBox<>(
                new String[]{"Pending", "Scheduled", "Collected"}
        );
        cmbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbStatus.setPreferredSize(new Dimension(150, 36));

        JButton btnUpdate = new JButton("Update Status");
        styleButton(btnUpdate);

        updatePanel.add(statusLabel);
        updatePanel.add(cmbStatus);
        updatePanel.add(btnUpdate);

        tableCard.add(tableHeading, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);
        tableCard.add(updatePanel, BorderLayout.SOUTH);

        main.add(tableCard, BorderLayout.CENTER);

        add(main, BorderLayout.CENTER);

        // BUTTON ACTIONS
        btnRefresh.addActionListener(e -> loadReports());
        btnUpdate.addActionListener(e -> updateStatus());

        btnReports.addActionListener(e -> loadReports());

        btnDashboard.addActionListener(e -> loadReports());

        btnLogout.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to logout?",
                    "Logout",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                new LOGIN().setVisible(true);
                dispose();
            }
        });

        loadReports();

        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    // VERIFY ADMIN ROLE FROM DATABASE
    private boolean isAdmin() {

        String sql = "SELECT role FROM users WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {

                pst.setInt(1, adminId);

                try (ResultSet rs = pst.executeQuery()) {

                    if (rs.next()) {
                        String role = rs.getString("role");

                        return role != null
                                && role.equalsIgnoreCase("admin");
                    }
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Authorization error: " + e.getMessage()
            );
        }

        return false;
    }

    private JButton createSidebarButton(String text) {

        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(new Color(207, 230, 222));
        button.setBackground(SIDEBAR);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(13, 15, 13, 10));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        return button;
    }

    private JPanel createStatCard(String name, JLabel value) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 233, 229)),
                BorderFactory.createEmptyBorder(17, 17, 17, 17)
        ));

        JLabel label = new JLabel(name);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(MUTED);

        value.setFont(new Font("Segoe UI", Font.BOLD, 27));
        value.setForeground(GREEN);

        card.add(label);
        card.add(Box.createVerticalStrut(12));
        card.add(value);

        return card;
    }

    private void styleButton(JButton button) {

        button.setBackground(GREEN);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // LOAD ALL REPORTS
    private void loadReports() {

        if (!isAdmin()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Access denied! Admin permission required."
            );
            new LOGIN().setVisible(true);
            dispose();
            return;
        }

        model.setRowCount(0);

        String sql = "SELECT report_id, user_id, waste_category, "
                + "waste_location, collection_date, status "
                + "FROM waste_reports ORDER BY report_id DESC";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Database connection failed."
                );
                return;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {

                int total = 0;
                int pending = 0;
                int scheduled = 0;
                int collected = 0;

                while (rs.next()) {

                    String status = rs.getString("status");

                    model.addRow(new Object[]{
                        rs.getInt("report_id"),
                        rs.getInt("user_id"),
                        rs.getString("waste_category"),
                        rs.getString("waste_location"),
                        rs.getDate("collection_date"),
                        status
                    });

                    total++;

                    if ("Pending".equalsIgnoreCase(status)) {
                        pending++;
                    } else if ("Scheduled".equalsIgnoreCase(status)) {
                        scheduled++;
                    } else if ("Collected".equalsIgnoreCase(status)) {
                        collected++;
                    }
                }

                lblTotal.setText(String.valueOf(total));
                lblPending.setText(String.valueOf(pending));
                lblScheduled.setText(String.valueOf(scheduled));
                lblCollected.setText(String.valueOf(collected));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error loading reports: " + e.getMessage()
            );
        }
    }

    // UPDATE REPORT STATUS
    private void updateStatus() {

        if (!isAdmin()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Access denied! Admin permission required."
            );
            new LOGIN().setVisible(true);
            dispose();
            return;
        }

        int selectedRow = tblReports.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a report first."
            );
            return;
        }

        int reportId = (int) model.getValueAt(selectedRow, 0);
        String newStatus = (String) cmbStatus.getSelectedItem();

        String sql = "UPDATE waste_reports SET status = ? "
                + "WHERE report_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Database connection failed."
                );
                return;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {

                pst.setString(1, newStatus);
                pst.setInt(2, reportId);

                int result = pst.executeUpdate();

                if (result > 0) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Report status updated successfully!"
                    );
                    loadReports();
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error updating status: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new LOGIN().setVisible(true);
        });
    }
}
