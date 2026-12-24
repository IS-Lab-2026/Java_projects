package com.mycompany.wastecollectionmanagement;
import com.mycompany.wastecollectionmanagement.loginframe;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ResidentDashboard extends JFrame {
    private final int residentId;
    private final String residentName;

    private final JComboBox<String> typeBox = new JComboBox<>(
            new String[]{"Household Waste", "Organic Waste", "Recyclable Waste", "Hazardous Waste"}
    );
    private final JTextField dateField = new JTextField("2026-12-25");
    private final JTextField locField = new JTextField();
    private final JComboBox<String> qtyBox = new JComboBox<>(
            new String[]{"1 Bag", "2 Bags", "3 Bags", "4 Bags", "5+ Bags"}
    );

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Request ID", "Waste Type", "Pickup Date", "Pickup Location", "Status", "Assigned Worker"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // read-only table
        }
    };
    private final JTable table = new JTable(tableModel);

    public ResidentDashboard(int residentId, String residentName) {
        this.residentId = residentId;
        this.residentName = residentName;

        setTitle("Waste Collection Management System - Resident Dashboard");
        setSize(900, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(12, 16, 10, 16));

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildFooterPanel(), BorderLayout.SOUTH);

        loadRequests();
    }

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
        header.setOpaque(false);

        // Left side: Title & Subtitle
        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel title = new JLabel("WASTE COLLECTION MANAGEMENT SYSTEM");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(new Color(8, 53, 130)); // deep blue accent

        JLabel subtitle = new JLabel("Resident Portal • Welcome, " + residentName);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(Color.DARK_GRAY);

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(subtitle);

        // Right side: Badge & Logout
        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        rightBox.setOpaque(false);

        JLabel badge = new JLabel("Logged in as: " + residentName + " (Resident)");
        badge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                new EmptyBorder(4, 8, 4, 8)
        ));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            new loginframe().setVisible(true);
            dispose();
        });

        rightBox.add(badge);
        rightBox.add(logoutBtn);

        header.add(titleBox, BorderLayout.WEST);
        header.add(rightBox, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(10, 12));
        center.setOpaque(false);

        // 1. Request Waste Collection Service Card
        JPanel formCard = new JPanel(new BorderLayout(10, 10));
        formCard.setBorder(BorderFactory.createTitledBorder("Request Waste Collection Service"));

        JPanel fieldsGrid = new JPanel(new GridLayout(2, 4, 12, 10));
        fieldsGrid.setBorder(new EmptyBorder(8, 10, 4, 10));

        fieldsGrid.add(new JLabel("Waste Type:"));
        fieldsGrid.add(typeBox);
        fieldsGrid.add(new JLabel("Preferred Date (YYYY-MM-DD):"));
        fieldsGrid.add(dateField);

        fieldsGrid.add(new JLabel("Pickup Location / Address:"));
        fieldsGrid.add(locField);
        fieldsGrid.add(new JLabel("Quantity / Number of Bags:"));
        fieldsGrid.add(qtyBox);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        JButton submitBtn = new JButton("Submit Request");
        submitBtn.setBackground(new Color(22, 163, 74)); // green primary button
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);

        JButton schedulesBtn = new JButton("View Collection Schedules");
        JButton refreshBtn = new JButton("Refresh Data");

        submitBtn.addActionListener(e -> submitRequest());
        schedulesBtn.addActionListener(e -> showSchedulesDialog());
        refreshBtn.addActionListener(e -> loadRequests());

        btnRow.add(submitBtn);
        btnRow.add(schedulesBtn);
        btnRow.add(refreshBtn);

        formCard.add(fieldsGrid, BorderLayout.CENTER);
        formCard.add(btnRow, BorderLayout.SOUTH);

        // 2. My Collection Requests & Status History Card
        JPanel tableCard = new JPanel(new BorderLayout(6, 6));
        tableCard.setBorder(BorderFactory.createTitledBorder("My Collection Requests & Status History"));

        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);

        JLabel statusKey = new JLabel("Status Key: [Pending]   [Assigned]   [Completed]");
        statusKey.setFont(new Font("SansSerif", Font.BOLD, 12));
        statusKey.setBorder(new EmptyBorder(4, 6, 4, 6));

        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        tableCard.add(statusKey, BorderLayout.SOUTH);

        center.add(formCard, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        return center;
    }

    private JPanel buildFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));

        JLabel regLabel = new JLabel("REG NUMBER: 225028010  |  DEPARTMENT: INFORMATION SYSTEM", SwingConstants.CENTER);
        regLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        regLabel.setBorder(new EmptyBorder(6, 0, 2, 0));

        footer.add(regLabel, BorderLayout.CENTER);
        return footer;
    }

    private void submitRequest() {
        String wasteType = typeBox.getSelectedItem().toString();
        String date = dateField.getText().trim();
        String location = locField.getText().trim();
        String quantity = qtyBox.getSelectedItem().toString();

        if (date.isEmpty() || location.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in both Preferred Date and Pickup Location.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO requests (resident_id, waste_type, pickup_date, location, quantity) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, residentId);
            pst.setString(2, wasteType);
            pst.setString(3, date);
            pst.setString(4, location);
            pst.setString(5, quantity);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Collection request submitted successfully!");
            locField.setText("");
            loadRequests();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadRequests() {
        tableModel.setRowCount(0);
        String sql = "SELECT r.id, r.waste_type, r.pickup_date, r.location, r.status, " +
                     "COALESCE(w.full_name, 'Waiting Assignment') AS worker_name " +
                     "FROM requests r " +
                     "LEFT JOIN users w ON r.worker_id = w.id " +
                     "WHERE r.resident_id = ? ORDER BY r.id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, residentId);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String worker = rs.getString("worker_name");
                if (!"Waiting Assignment".equals(worker)) {
                    worker = "Worker: " + worker;
                }
                tableModel.addRow(new Object[]{
                        "REQ-" + id,
                        rs.getString("waste_type"),
                        rs.getString("pickup_date"),
                        rs.getString("location"),
                        rs.getString("status"),
                        worker
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading requests: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSchedulesDialog() {
        String schedules =
                "Weekly Collection Schedule:\n\n" +
                "• Household Waste: Monday & Thursday (07:00 - 12:00)\n" +
                "• Organic Waste: Tuesday & Friday (07:00 - 12:00)\n" +
                "• Recyclable Waste: Wednesday (08:00 - 14:00)\n" +
                "• Hazardous Waste: By Special Request Only";
        JOptionPane.showMessageDialog(this, schedules, "Collection Schedules", JOptionPane.INFORMATION_MESSAGE);
    }
}