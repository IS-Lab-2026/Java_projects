package com.mycompany.transport;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class bookedform extends JFrame {

    private static final Color DEEP_BLUE = new Color(0x08, 0x35, 0x82);
    private static final Color SOFT_BG = new Color(0xE8, 0xF2, 0xFC);
    private static final Color BORDER_BLUE = new Color(0x6C, 0xA3, 0xDF);

    private final JFrame previousFrame;

    private JTable tblBookings;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField txtSearch;
    private JComboBox<String> cmbStatusFilter;
    private JComboBox<String> cmbNewStatus;
    private JLabel lblCount;

    public bookedform() {
        this(null);
    }

    public bookedform(JFrame previousFrame) {
        this.previousFrame = previousFrame;

        setTitle("Admin - All Bookings");
        setSize(1120, 620);
        setMinimumSize(new Dimension(880, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initUI();

        if (!isAdminSession()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Access denied: Only Admin users can view all bookings.",
                    "Admin Access Required",
                    JOptionPane.WARNING_MESSAGE
            );
            SwingUtilities.invokeLater(this::handleBack);
            return;
        }

        loadBookingsFromDatabase();
    }

    private boolean isAdminSession() {
        String role = AppContext.getInstance().getCurrentRole();
        return role != null && "admin".equalsIgnoreCase(role.trim());
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(SOFT_BG);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));
        setContentPane(root);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DEEP_BLUE);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel lblTitle = new JLabel("Booked Passengers (Admin View)");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));

        lblCount = new JLabel("Total: 0");
        lblCount.setForeground(new Color(0xE0, 0xF2, 0xFE));
        lblCount.setFont(new Font("Segoe UI", Font.BOLD, 14));

        header.add(lblTitle, BorderLayout.WEST);
        header.add(lblCount, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // Filter Bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterBar.setOpaque(false);

        filterBar.add(new JLabel("Search:"));
        txtSearch = new JTextField(24);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_BLUE, 1),
                new EmptyBorder(5, 8, 5, 8)
        ));
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                applyFilters();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                applyFilters();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                applyFilters();
            }
        });
        filterBar.add(txtSearch);

        filterBar.add(new JLabel("Status:"));
        cmbStatusFilter = new JComboBox<>(new String[]{"All", "Pending", "Confirmed", "Cancelled"});
        cmbStatusFilter.addActionListener(e -> applyFilters());
        filterBar.add(cmbStatusFilter);

        JButton btnRefresh = createButton("Refresh", DEEP_BLUE, Color.WHITE);
        btnRefresh.addActionListener(e -> loadBookingsFromDatabase());
        filterBar.add(btnRefresh);

        // Table
        String[] columns = {
                "Booking ID", "Code", "Passenger Name", "Phone", "Transport",
                "Vehicle", "Departure", "Destination", "Travel Date", "Travel Time",
                "Passengers", "Total (RWF)", "Status", "Booked At"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblBookings = new JTable(tableModel);
        tblBookings.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblBookings.setRowHeight(26);
        tblBookings.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblBookings.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblBookings.getTableHeader().setBackground(DEEP_BLUE);
        tblBookings.getTableHeader().setForeground(Color.WHITE);

        sorter = new TableRowSorter<>(tableModel);
        tblBookings.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(tblBookings);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_BLUE, 1));

        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setOpaque(false);
        centerPanel.add(filterBar, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        root.add(centerPanel, BorderLayout.CENTER);

        // Bottom Actions
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        statusPanel.setOpaque(false);
        statusPanel.add(new JLabel("Set Selected Status:"));
        cmbNewStatus = new JComboBox<>(new String[]{"Confirmed", "Pending", "Cancelled"});
        statusPanel.add(cmbNewStatus);

        JButton btnUpdateStatus = createButton("Update Status", new Color(0x16, 0x65, 0x34), Color.WHITE);
        btnUpdateStatus.addActionListener(e -> updateSelectedStatus());
        statusPanel.add(btnUpdateStatus);

        JButton btnBack = createButton("Back ", DEEP_BLUE, Color.WHITE);
        btnBack.addActionListener(e -> handleBack());

        bottomBar.add(statusPanel, BorderLayout.WEST);
        bottomBar.add(btnBack, BorderLayout.EAST);
        root.add(bottomBar, BorderLayout.SOUTH);
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        return btn;
    }

    private void loadBookingsFromDatabase() {
        tableModel.setRowCount(0);

        String sql = "SELECT * FROM bookings ORDER BY booking_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            Set<String> cols = new HashSet<>();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                cols.add(meta.getColumnLabel(i).toLowerCase(Locale.ROOT));
            }

            int rowCount = 0;
            while (rs.next()) {
                Object bookingId = getFirstAvailable(rs, cols, "booking_id", "id");
                Object code = getFirstAvailable(rs, cols, "booking_code");
                Object passenger = getFirstAvailable(rs, cols, "passenger_name");
                Object phone = getFirstAvailable(rs, cols, "phone_number");
                Object transport = getFirstAvailable(rs, cols, "transport_type");
                Object vehicle = getFirstAvailable(rs, cols, "vehicle_label", "vehicle_id");
                Object departure = getFirstAvailable(rs, cols, "departure");
                Object destination = getFirstAvailable(rs, cols, "destination");
                Object travelDate = getFirstAvailable(rs, cols, "travel_date");
                Object travelTime = getFirstAvailable(rs, cols, "travel_time");
                Object passengers = getFirstAvailable(rs, cols, "passenger_count");
                Object total = getFirstAvailable(rs, cols, "total_price_rwf", "total_price");
                Object status = getFirstAvailable(rs, cols, "status");
                Object createdAt = getFirstAvailable(rs, cols, "created_at");

                tableModel.addRow(new Object[]{
                        bookingId,
                        code != null ? code : "",
                        passenger != null ? passenger : "",
                        phone != null ? phone : "",
                        transport != null ? transport : "",
                        vehicle != null ? vehicle : "",
                        departure != null ? departure : "",
                        destination != null ? destination : "",
                        travelDate != null ? travelDate.toString() : "",
                        travelTime != null ? travelTime.toString() : "",
                        passengers != null ? passengers : 1,
                        total != null ? total : 0,
                        status != null ? status : "Pending",
                        createdAt != null ? createdAt.toString() : ""
                });
                rowCount++;
            }

            lblCount.setText("Total: " + rowCount);
            applyFilters();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load bookings:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private Object getFirstAvailable(ResultSet rs, Set<String> cols, String... candidates) throws SQLException {
        for (String c : candidates) {
            if (cols.contains(c.toLowerCase(Locale.ROOT))) {
                return rs.getObject(c);
            }
        }
        return null;
    }

    private void applyFilters() {
        String query = txtSearch.getText().trim();
        String statusFilter = String.valueOf(cmbStatusFilter.getSelectedItem());

        java.util.List<RowFilter<Object, Object>> filters = new java.util.ArrayList<>();

        if (!query.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(query)));
        }
        if (statusFilter != null && !"All".equalsIgnoreCase(statusFilter)) {
            filters.add(RowFilter.regexFilter("(?i)^" + java.util.regex.Pattern.quote(statusFilter) + "$", 12));
        }

        if (filters.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.andFilter(filters));
        }
        lblCount.setText("Showing: " + tblBookings.getRowCount() + " / " + tableModel.getRowCount());
    }

    private void updateSelectedStatus() {
        int viewRow = tblBookings.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a booking row first.");
            return;
        }

        int modelRow = tblBookings.convertRowIndexToModel(viewRow);
        Object idObj = tableModel.getValueAt(modelRow, 0);
        if (idObj == null) {
            return;
        }

        String newStatus = String.valueOf(cmbNewStatus.getSelectedItem());
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setObject(2, idObj);
            ps.executeUpdate();
            loadBookingsFromDatabase();
            JOptionPane.showMessageDialog(this, "Booking #" + idObj + " updated to " + newStatus + ".");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to update status:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void handleBack() {
        if (previousFrame != null) {
            previousFrame.setLocationRelativeTo(this);
            previousFrame.setVisible(true);
            dispose();
            return;
        }
        String user = AppContext.getInstance().getCurrentUsername();
        AppContext.getInstance().openDashboard(this, (user == null || user.isBlank()) ? "Admin" : user);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new bookedform().setVisible(true));
    }
}