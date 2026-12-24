package com.mycompany.wastecollectionmanagement;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class AdminDashboard extends JFrame {

    private static final Color HEADER_BLUE = new Color(0x1E, 0x3A, 0x8A);
    private static final Color ACTION_GREEN = new Color(0x16, 0xA3, 0x4A);

    private final int adminId;
    private final String adminName;

    private final DefaultTableModel tableModel;
    private final JTable requestsTable;
    private final JComboBox<String> cmbStatusFilter;
    private final JComboBox<String> cmbNewStatus;
    private final JComboBox<WorkerItem> cmbWorkers;

    private record WorkerItem(Integer id, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    public AdminDashboard(int adminId, String adminName) {
        this.adminId = adminId;
        this.adminName = adminName;

        setTitle("Waste Collection Management - Admin Dashboard");
        setSize(980, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Top Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(HEADER_BLUE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel lblTitle = new JLabel("Admin Dashboard — Requests & Worker Assignment");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel lblAdmin = new JLabel("Admin: " + adminName + " (#" + adminId + ")");
        lblAdmin.setForeground(new Color(0xDB, 0xEA, 0xFE));
        lblAdmin.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            loginframe login = new loginframe();
            login.setLocationRelativeTo(this);
            login.setVisible(true);
            dispose();
        });

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightHeader.setOpaque(false);
        rightHeader.add(lblAdmin);
        rightHeader.add(btnLogout);

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Filter Bar
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        cmbStatusFilter = new JComboBox<>(new String[]{
                "All", "Pending", "Assigned", "In Progress", "Completed", "Cancelled"
        });
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadRequests());
        cmbStatusFilter.addActionListener(e -> loadRequests());

        filterPanel.add(new JLabel("Filter Status:"));
        filterPanel.add(cmbStatusFilter);
        filterPanel.add(btnRefresh);

        // Table
        String[] columns = {
                "Request ID", "Resident", "Waste Type", "Pickup Date",
                "Location", "Status", "Worker ID", "Assigned Worker"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        requestsTable = new JTable(tableModel);
        requestsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        requestsTable.setRowHeight(24);
        requestsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                syncControlsWithSelectedRow();
            }
        });

        JPanel centerPanel = new JPanel(new BorderLayout(6, 6));
        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(requestsTable), BorderLayout.CENTER);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        add(centerPanel, BorderLayout.CENTER);

        // Bottom Controls: Change Status + Assign Worker
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(4, 12, 10, 12));

        cmbNewStatus = new JComboBox<>(new String[]{
                "Pending", "Assigned", "In Progress", "Completed", "Cancelled"
        });
        cmbNewStatus.setPreferredSize(new Dimension(140, 28));

        cmbWorkers = new JComboBox<>();
        cmbWorkers.setPreferredSize(new Dimension(240, 28));

        JButton btnSave = new JButton("Update Status & Worker");
        btnSave.setBackground(ACTION_GREEN);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.addActionListener(e -> saveAssignment());

        actionPanel.add(new JLabel("New Status:"));
        actionPanel.add(cmbNewStatus);
        actionPanel.add(new JLabel("Assign Worker:"));
        actionPanel.add(cmbWorkers);
        actionPanel.add(btnSave);

        add(actionPanel, BorderLayout.SOUTH);

        loadWorkers();
        loadRequests();
    }

    private void loadWorkers() {
        cmbWorkers.removeAllItems();
        cmbWorkers.addItem(new WorkerItem(null, "-- Unassigned --"));

        String sql = "SELECT id, full_name FROM users WHERE role = 'Worker' AND is_active = 1 ORDER BY full_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            List<WorkerItem> workers = new ArrayList<>();
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("full_name");
                workers.add(new WorkerItem(id, name + " (ID: " + id + ")"));
            }
            for (WorkerItem w : workers) {
                cmbWorkers.addItem(w);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load workers:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadRequests() {
        tableModel.setRowCount(0);
        String filter = (String) cmbStatusFilter.getSelectedItem();

        StringBuilder sql = new StringBuilder("""
                SELECT r.id,
                       res.full_name AS resident_name,
                       r.waste_type,
                       r.pickup_date,
                       r.location,
                       r.status,
                       r.worker_id,
                       wrk.full_name AS worker_name
                FROM requests r
                JOIN users res ON r.resident_id = res.id
                LEFT JOIN users wrk ON r.worker_id = wrk.id
                """);

        boolean hasFilter = filter != null && !"All".equals(filter);
        if (hasFilter) {
            sql.append(" WHERE r.status = ? ");
        }
        sql.append(" ORDER BY r.id DESC");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql.toString())) {

            if (hasFilter) {
                pst.setString(1, filter);
            }

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Object workerIdObj = rs.getObject("worker_id");
                    String workerName = rs.getString("worker_name");
                    tableModel.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("resident_name"),
                            rs.getString("waste_type"),
                            rs.getString("pickup_date"),
                            rs.getString("location"),
                            rs.getString("status"),
                            workerIdObj == null ? "" : workerIdObj.toString(),
                            workerName == null ? "Unassigned" : workerName
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load requests:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void syncControlsWithSelectedRow() {
        int row = requestsTable.getSelectedRow();
        if (row == -1) {
            return;
        }

        String status = String.valueOf(tableModel.getValueAt(row, 5));
        cmbNewStatus.setSelectedItem(status);

        String workerIdText = String.valueOf(tableModel.getValueAt(row, 6)).trim();
        Integer targetWorkerId = workerIdText.isEmpty() ? null : Integer.valueOf(workerIdText);

        for (int i = 0; i < cmbWorkers.getItemCount(); i++) {
            WorkerItem item = cmbWorkers.getItemAt(i);
            if ((targetWorkerId == null && item.id() == null)
                    || (targetWorkerId != null && targetWorkerId.equals(item.id()))) {
                cmbWorkers.setSelectedIndex(i);
                break;
            }
        }
    }

    private void saveAssignment() {
        int row = requestsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a request row first.");
            return;
        }

        int requestId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        String newStatus = (String) cmbNewStatus.getSelectedItem();
        WorkerItem selectedWorker = (WorkerItem) cmbWorkers.getSelectedItem();
        Integer workerId = selectedWorker == null ? null : selectedWorker.id();

        String sql = """
                UPDATE requests
                SET status = ?,
                    worker_id = ?,
                    assigned_at = CASE WHEN ? IS NOT NULL THEN COALESCE(assigned_at, CURRENT_TIMESTAMP) ELSE NULL END,
                    completed_at = CASE WHEN ? = 'Completed' THEN COALESCE(completed_at, CURRENT_TIMESTAMP) ELSE NULL END
                WHERE id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, newStatus);
            if (workerId == null) {
                pst.setNull(2, Types.INTEGER);
                pst.setNull(3, Types.INTEGER);
            } else {
                pst.setInt(2, workerId);
                pst.setInt(3, workerId);
            }
            pst.setString(4, newStatus);
            pst.setInt(5, requestId);

            int updated = pst.executeUpdate();
            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "Request #" + requestId + " updated.");
                loadRequests();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Update failed:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}