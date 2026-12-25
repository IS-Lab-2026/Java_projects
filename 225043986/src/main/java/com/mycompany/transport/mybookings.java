package com.mycompany.transport;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class mybookings extends JFrame {

    private static final Color BG_DARK = new Color(15, 18, 24);
    private static final Color HEADER_BLUE = new Color(205, 228, 250);
    private static final Color CARD_BLUE = new Color(186, 217, 247);
    private static final Color FIELD_BG = Color.WHITE;
    private static final Color FIELD_BORDER = new Color(156, 186, 218);
    private static final Color BTN_BLUE = new Color(33, 128, 214);
    private static final Color BTN_BACK = new Color(158, 206, 248);
    private static final Color TEXT_DARK = new Color(22, 34, 48);
    private static final Color TEXT_MUTED = new Color(75, 92, 112);

    private static final Object[][] SAMPLE_ROWS = {
        {"BK-101", "Kigali -> Huye", "Bus (BUS-01)", "2026-12-20", "4,500", "Confirmed"},
        {"BK-102", "Kigali -> Musanze", "Van (VAN-04)", "2026-12-22", "3,500", "Pending"},
        {"BK-103", "Kigali -> Rubavu", "Bus (BUS-03)", "2026-12-18", "6,000", "Cancelled"}
    };

    private JComboBox<String> cmbStatusFilter;
    private JTextField txtSearch;
    private DefaultTableModel tableModel;
    private JTable tblBookings;
    private JLabel lblSummary;

    private final String activeUsername;

    public mybookings() {
        this(resolveSessionUser());
    }

    public mybookings(String username) {
        String sessionUser = resolveSessionUser();
        this.activeUsername = (username == null || username.trim().isEmpty())
                ? sessionUser
                : username.trim();
        initUI();
        loadSampleBookings();
        updateSummary();
    }

    private static String resolveSessionUser() {
        String sessionUser = AppContext.getInstance().getCurrentUsername();
        return (sessionUser == null || sessionUser.trim().isEmpty()) ? "User" : sessionUser.trim();
    }

    private void initUI() {
        setTitle("My Bookings");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(820, 660);
        setMinimumSize(new Dimension(680, 560));
        setLocationRelativeTo(null);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(BG_DARK);
        root.setBorder(new EmptyBorder(18, 20, 18, 20));

        // 1. HEADER CARD WITH BACK BUTTON
        JPanel headerCard = new JPanel(new BorderLayout());
        headerCard.setBackground(HEADER_BLUE);
        headerCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 94));
        headerCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(145, 182, 218), 1, true),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel lblTitle = new JLabel("My Bookings");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(TEXT_DARK);

        JLabel lblSubtitle = new JLabel("View and manage transport reservations for " + activeUsername);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitle.setForeground(TEXT_MUTED);

        titleBox.add(lblTitle);
        titleBox.add(Box.createRigidArea(new Dimension(0, 4)));
        titleBox.add(lblSubtitle);

        JButton btnBack = new JButton("Back");
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBack.setForeground(new Color(22, 82, 138));
        btnBack.setBackground(BTN_BACK);
        btnBack.setFocusPainted(false);
        btnBack.setOpaque(true);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.setBorder(new CompoundBorder(
                new LineBorder(new Color(130, 182, 232), 1, true),
                new EmptyBorder(7, 16, 7, 16)
        ));
        btnBack.addActionListener(e -> goBackToDashboard());

        JPanel rightBack = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        rightBack.setOpaque(false);
        rightBack.add(btnBack);

        headerCard.add(titleBox, BorderLayout.CENTER);
        headerCard.add(rightBack, BorderLayout.EAST);

        root.add(headerCard);
        root.add(Box.createRigidArea(new Dimension(0, 14)));

        // 2. FILTER & SEARCH CARD
        JPanel filterCard = new JPanel();
        filterCard.setLayout(new BoxLayout(filterCard, BoxLayout.Y_AXIS));
        filterCard.setBackground(CARD_BLUE);
        filterCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 128));
        filterCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(145, 182, 218), 1, true),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JPanel topControls = new JPanel(new GridLayout(1, 2, 16, 0));
        topControls.setOpaque(false);
        topControls.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtSearch = new JTextField();
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBackground(FIELD_BG);
        txtSearch.setForeground(TEXT_DARK);
        txtSearch.setBorder(new CompoundBorder(
                new LineBorder(FIELD_BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        txtSearch.addActionListener(e -> filterBookings());
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterBookings();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterBookings();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterBookings();
            }
        });

        JButton btnSearch = createActionButton("Search");
        btnSearch.addActionListener(e -> filterBookings());

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchRow.add(txtSearch, BorderLayout.CENTER);
        searchRow.add(btnSearch, BorderLayout.EAST);

        cmbStatusFilter = new JComboBox<>(new String[]{"All", "Confirmed", "Pending", "Cancelled"});
        cmbStatusFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbStatusFilter.setBackground(FIELD_BG);
        cmbStatusFilter.setForeground(TEXT_DARK);
        cmbStatusFilter.setBorder(new LineBorder(FIELD_BORDER, 1, true));
        cmbStatusFilter.addActionListener(e -> filterBookings());

        topControls.add(wrapField("Search (Booking ID, Route, or Vehicle)", searchRow));
        topControls.add(wrapField("Status Filter", cmbStatusFilter));

        filterCard.add(topControls);
        root.add(filterCard);
        root.add(Box.createRigidArea(new Dimension(0, 14)));

        // 3. ACTION BUTTONS ROW
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JButton btnNewBooking = createActionButton("+ New Booking");
        btnNewBooking.addActionListener(e -> openNewBooking());

        JButton btnCancelBooking = createActionButton("Cancel Booking");
        btnCancelBooking.addActionListener(e -> cancelSelectedBooking());

        JButton btnRefresh = createActionButton("Refresh");
        btnRefresh.addActionListener(e -> refreshBookings());

        btnRow.add(btnNewBooking);
        btnRow.add(btnCancelBooking);
        btnRow.add(btnRefresh);

        root.add(btnRow);
        root.add(Box.createRigidArea(new Dimension(0, 14)));

        // 4. BOOKINGS TABLE
        String[] columns = {"Booking ID", "Route", "Vehicle", "Travel Date", "Fare (RWF)", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblBookings = new JTable(tableModel);
        tblBookings.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblBookings.setRowHeight(30);
        tblBookings.setBackground(Color.WHITE);
        tblBookings.setForeground(TEXT_DARK);
        tblBookings.setGridColor(new Color(220, 226, 234));
        tblBookings.setSelectionBackground(new Color(205, 228, 250));
        tblBookings.setSelectionForeground(TEXT_DARK);
        tblBookings.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tblBookings.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showSelectedBookingDetails();
                }
            }
        });

        JTableHeader th = tblBookings.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 12));
        th.setBackground(Color.WHITE);
        th.setForeground(new Color(24, 66, 118));

        JScrollPane scrollPane = new JScrollPane(tblBookings);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(new CompoundBorder(
                new LineBorder(new Color(145, 182, 218), 1, true),
                new EmptyBorder(6, 6, 6, 6)
        ));
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        root.add(scrollPane);
        root.add(Box.createRigidArea(new Dimension(0, 10)));

        // 5. SUMMARY FOOTER
        lblSummary = new JLabel("Total Bookings: 0");
        lblSummary.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSummary.setForeground(new Color(190, 212, 238));
        lblSummary.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(lblSummary);

        setContentPane(root);
    }

    private JPanel wrapField(String labelText, JComponent field) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(TEXT_DARK);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setPreferredSize(new Dimension(240, 36));

        p.add(lbl);
        p.add(Box.createRigidArea(new Dimension(0, 5)));
        p.add(field);
        return p;
    }

    private JButton createActionButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(BTN_BLUE);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));
        return btn;
    }

    private void loadSampleBookings() {
        tableModel.setRowCount(0);
        for (Object[] row : SAMPLE_ROWS) {
            tableModel.addRow(row.clone());
        }
    }

    private void filterBookings() {
        String query = txtSearch.getText().trim().toLowerCase();
        String status = (String) cmbStatusFilter.getSelectedItem();

        tableModel.setRowCount(0);
        for (Object[] r : SAMPLE_ROWS) {
            boolean matchesStatus = "All".equals(status) || r[5].toString().equalsIgnoreCase(status);
            boolean matchesQuery = query.isEmpty()
                    || r[0].toString().toLowerCase().contains(query)
                    || r[1].toString().toLowerCase().contains(query)
                    || r[2].toString().toLowerCase().contains(query);
            if (matchesStatus && matchesQuery) {
                tableModel.addRow(r.clone());
            }
        }
        updateSummary();
    }

    private void cancelSelectedBooking() {
        int row = tblBookings.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a booking row to cancel.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String bookingId = tableModel.getValueAt(row, 0).toString();
        String currentStatus = tableModel.getValueAt(row, 5).toString();
        if ("Cancelled".equalsIgnoreCase(currentStatus)) {
            JOptionPane.showMessageDialog(this,
                    "Booking " + bookingId + " is already cancelled.",
                    "Already Cancelled", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel booking " + bookingId + "?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            tableModel.setValueAt("Cancelled", row, 5);
            updateSummary();
            JOptionPane.showMessageDialog(this,
                    "Booking " + bookingId + " has been cancelled.",
                    "Booking Cancelled", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showSelectedBookingDetails() {
        int row = tblBookings.getSelectedRow();
        if (row >= 0) {
            String details = "Booking ID : " + tableModel.getValueAt(row, 0) + "\n"
                    + "Route      : " + tableModel.getValueAt(row, 1) + "\n"
                    + "Vehicle    : " + tableModel.getValueAt(row, 2) + "\n"
                    + "Date       : " + tableModel.getValueAt(row, 3) + "\n"
                    + "Fare (RWF) : " + tableModel.getValueAt(row, 4) + "\n"
                    + "Status     : " + tableModel.getValueAt(row, 5);
            JOptionPane.showMessageDialog(this, details, "Booking Details", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void refreshBookings() {
        txtSearch.setText("");
        cmbStatusFilter.setSelectedItem("All");
        loadSampleBookings();
        updateSummary();
    }

    private void updateSummary() {
        lblSummary.setText("Showing " + tableModel.getRowCount() + " booking(s) for " + activeUsername);
    }

    private void openNewBooking() {
        new bookingform().setVisible(true);
        this.dispose();
    }

    private void goBackToDashboard() {
        AppContext.getInstance().openDashboard(this, activeUsername);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new mybookings("User").setVisible(true));
    }
}