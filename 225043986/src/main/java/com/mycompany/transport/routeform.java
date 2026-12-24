package com.mycompany.transport;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class routeform extends JFrame {

    private static final Color BG_DARK = new Color(15, 18, 24);
    private static final Color HEADER_BLUE = new Color(205, 228, 250);
    private static final Color CARD_BLUE = new Color(186, 217, 247);
    private static final Color FIELD_BG = Color.WHITE;
    private static final Color FIELD_BORDER = new Color(156, 186, 218);
    private static final Color BTN_ADD = new Color(33, 128, 214);
    private static final Color BTN_UPDATE = new Color(46, 152, 232);
    private static final Color BTN_DELETE = new Color(208, 76, 86);
    private static final Color BTN_CLEAR = new Color(78, 162, 224);
    private static final Color BTN_BACK = new Color(56, 142, 218);
    private static final Color TEXT_DARK = new Color(22, 34, 48);
    private static final Color TEXT_MUTED = new Color(75, 92, 112);

    // Form Controls matching your design
    private JTextField txtRouteID;
    private JTextField txtRouteName;
    private JComboBox<String> cmbDeparture;
    private JComboBox<String> cmbDestination;
    private JComboBox<String> cmbTransportType;
    private JTextField txtDistance;
    private JTextField txtDuration;
    private JTextField txtPrice;

    // Table
    private DefaultTableModel tableModel;
    private JTable tblRoutes;

    public routeform() {
        initUI();
    }

    private void initUI() {
        setTitle("Route Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(640, 820);
        setMinimumSize(new Dimension(560, 740));
        setLocationRelativeTo(null);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(BG_DARK);
        root.setBorder(new EmptyBorder(18, 20, 18, 20));

        // 1. HEADER CARD
        JPanel headerCard = new JPanel(new BorderLayout());
        headerCard.setBackground(HEADER_BLUE);
        headerCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        headerCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(145, 182, 218), 1, true),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel lblTitle = new JLabel("Route Management");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(TEXT_DARK);

        JLabel lblSubtitle = new JLabel("Add, update and manage transport routes");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitle.setForeground(TEXT_MUTED);

        titleBox.add(lblTitle);
        titleBox.add(Box.createRigidArea(new Dimension(0, 4)));
        titleBox.add(lblSubtitle);

        JButton btnBack = new JButton("Back");
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBack.setForeground(Color.WHITE);
        btnBack.setBackground(BTN_BACK);
        btnBack.setFocusPainted(false);
        btnBack.setOpaque(true);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnBack.addActionListener(e -> goBackToDashboard());

        JPanel rightBack = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        rightBack.setOpaque(false);
        rightBack.add(btnBack);

        headerCard.add(titleBox, BorderLayout.CENTER);
        headerCard.add(rightBack, BorderLayout.EAST);

        root.add(headerCard);
        root.add(Box.createRigidArea(new Dimension(0, 16)));

        // 2. ROUTE DETAILS CARD
        JPanel detailsCard = new JPanel();
        detailsCard.setLayout(new BoxLayout(detailsCard, BoxLayout.Y_AXIS));
        detailsCard.setBackground(CARD_BLUE);
        detailsCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 360));
        detailsCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(145, 182, 218), 1, true),
                new EmptyBorder(16, 18, 18, 18)
        ));

        JLabel lblDetails = new JLabel("Route Details");
        lblDetails.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblDetails.setForeground(Color.WHITE);
        lblDetails.setAlignmentX(Component.LEFT_ALIGNMENT);

        detailsCard.add(lblDetails);
        detailsCard.add(Box.createRigidArea(new Dimension(0, 14)));

        txtRouteID = createTextField("e.g. RT-001");
        txtRouteName = createTextField("e.g. Kigali - Huye Express");

        cmbDeparture = createComboBox(new String[]{
            "Select Departure", "Kigali", "Huye", "Musanze", "Rubavu", "Muhanga", "Rusizi", "Nyagatare"
        });
        cmbDestination = createComboBox(new String[]{
            "Select Destination", "Huye", "Kigali", "Musanze", "Rubavu", "Muhanga", "Rusizi", "Nyagatare"
        });
        cmbTransportType = createComboBox(new String[]{
            "Bus", "Van", "Taxi", "Car", "Moto"
        });

        txtDistance = createTextField("e.g. 135");
        txtDuration = createTextField("e.g. 2h 30m");
        txtPrice = createTextField("e.g. 3500");

        JPanel grid = new JPanel(new GridLayout(4, 2, 16, 12));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        grid.add(wrapField("Route ID", txtRouteID));
        grid.add(wrapField("Route Name", txtRouteName));
        grid.add(wrapField("Departure", cmbDeparture));
        grid.add(wrapField("Destination", cmbDestination));
        grid.add(wrapField("Transport Type", cmbTransportType));
        grid.add(wrapField("Distance (km)", txtDistance));
        grid.add(wrapField("Duration", txtDuration));
        grid.add(wrapField("Price (RWF)", txtPrice));

        detailsCard.add(grid);
        root.add(detailsCard);
        root.add(Box.createRigidArea(new Dimension(0, 14)));

        // 3. ACTION BUTTONS ROW
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JButton btnAdd = createActionButton("Add Route", BTN_ADD);
        btnAdd.addActionListener(e -> addRoute());

        JButton btnUpdate = createActionButton("Update", BTN_UPDATE);
        btnUpdate.addActionListener(e -> updateRoute());

        JButton btnDelete = createActionButton("Delete", BTN_DELETE);
        btnDelete.addActionListener(e -> deleteRoute());

        JButton btnClear = createActionButton("Clear", BTN_CLEAR);
        btnClear.addActionListener(e -> clearForm());

        btnRow.add(btnAdd);
        btnRow.add(btnUpdate);
        btnRow.add(btnDelete);
        btnRow.add(btnClear);

        root.add(btnRow);
        root.add(Box.createRigidArea(new Dimension(0, 16)));

        // 4. ROUTES TABLE CARD (tblRoutes)
        String[] columns = {
            "Route ID", "Name", "Departure", "Destination", "Transport", "Distance", "Price"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblRoutes = new JTable(tableModel);
        tblRoutes.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblRoutes.setRowHeight(30);
        tblRoutes.setBackground(Color.WHITE);
        tblRoutes.setForeground(TEXT_DARK);
        tblRoutes.setGridColor(new Color(220, 226, 234));
        tblRoutes.setSelectionBackground(new Color(205, 228, 250));
        tblRoutes.setSelectionForeground(TEXT_DARK);
        tblRoutes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tblRoutes.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                populateFieldsFromSelectedRow();
            }
        });

        JTableHeader th = tblRoutes.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 12));
        th.setBackground(Color.WHITE);
        th.setForeground(new Color(24, 66, 118));

        JScrollPane scrollPane = new JScrollPane(tblRoutes);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(new CompoundBorder(
                new LineBorder(new Color(145, 182, 218), 1, true),
                new EmptyBorder(6, 6, 6, 6)
        ));
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        root.add(scrollPane);
        setContentPane(root);
    }

    // --- UI Helpers ---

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

    private JTextField createTextField(String tooltip) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(FIELD_BG);
        tf.setForeground(TEXT_DARK);
        tf.setCaretColor(TEXT_DARK);
        tf.setToolTipText(tooltip);
        tf.setBorder(new CompoundBorder(
                new LineBorder(FIELD_BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return tf;
    }

    private JComboBox<String> createComboBox(String[] options) {
        JComboBox<String> cmb = new JComboBox<>(options);
        cmb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmb.setBackground(FIELD_BG);
        cmb.setForeground(TEXT_DARK);
        cmb.setBorder(new LineBorder(FIELD_BORDER, 1, true));
        return cmb;
    }

    private JButton createActionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));
        return btn;
    }

    // --- CRUD Actions ---

    private void addRoute() {
        String id = txtRouteID.getText().trim();
        String name = txtRouteName.getText().trim();
        String departure = cmbDeparture.getSelectedItem().toString();
        String destination = cmbDestination.getSelectedItem().toString();
        String transport = cmbTransportType.getSelectedItem().toString();
        String distance = txtDistance.getText().trim();
        String duration = txtDuration.getText().trim();
        String price = txtPrice.getText().trim();

        if (id.isEmpty() || name.isEmpty()
                || cmbDeparture.getSelectedIndex() == 0
                || cmbDestination.getSelectedIndex() == 0
                || distance.isEmpty() || price.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please complete Route ID, Route Name, Departure, Destination, Distance, and Price.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (departure.equalsIgnoreCase(destination)) {
            JOptionPane.showMessageDialog(this,
                    "Departure and Destination cannot be the same.",
                    "Invalid Route", JOptionPane.WARNING_MESSAGE);
            return;
        }

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (tableModel.getValueAt(i, 0).toString().equalsIgnoreCase(id)) {
                JOptionPane.showMessageDialog(this,
                        "Route ID already exists. Use Update instead.",
                        "Duplicate ID", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        String formattedDistance = distance.toLowerCase().endsWith("km") ? distance : distance + " km";
        String formattedPrice = price.toUpperCase().endsWith("RWF") ? price : price + " RWF";

        tableModel.addRow(new Object[]{
            id, name, departure, destination, transport, formattedDistance, formattedPrice
        });
        clearForm();
    }

    private void updateRoute() {
        int selectedRow = tblRoutes.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a route in the table to update.");
            return;
        }

        String id = txtRouteID.getText().trim();
        String name = txtRouteName.getText().trim();
        String departure = cmbDeparture.getSelectedItem().toString();
        String destination = cmbDestination.getSelectedItem().toString();
        String transport = cmbTransportType.getSelectedItem().toString();
        String distance = txtDistance.getText().trim();
        String price = txtPrice.getText().trim();

        if (id.isEmpty() || name.isEmpty()
                || cmbDeparture.getSelectedIndex() == 0
                || cmbDestination.getSelectedIndex() == 0
                || distance.isEmpty() || price.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required route fields.");
            return;
        }

        String formattedDistance = distance.toLowerCase().endsWith("km") ? distance : distance + " km";
        String formattedPrice = price.toUpperCase().endsWith("RWF") ? price : price + " RWF";

        tableModel.setValueAt(id, selectedRow, 0);
        tableModel.setValueAt(name, selectedRow, 1);
        tableModel.setValueAt(departure, selectedRow, 2);
        tableModel.setValueAt(destination, selectedRow, 3);
        tableModel.setValueAt(transport, selectedRow, 4);
        tableModel.setValueAt(formattedDistance, selectedRow, 5);
        tableModel.setValueAt(formattedPrice, selectedRow, 6);

        JOptionPane.showMessageDialog(this, "Route updated successfully.");
        clearForm();
    }

    private void deleteRoute() {
        int selectedRow = tblRoutes.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a route in the table to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete selected route?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            tableModel.removeRow(selectedRow);
            clearForm();
        }
    }

    private void clearForm() {
        txtRouteID.setText("");
        txtRouteName.setText("");
        cmbDeparture.setSelectedIndex(0);
        cmbDestination.setSelectedIndex(0);
        cmbTransportType.setSelectedIndex(0);
        txtDistance.setText("");
        txtDuration.setText("");
        txtPrice.setText("");
        tblRoutes.clearSelection();
    }

    private void populateFieldsFromSelectedRow() {
        int row = tblRoutes.getSelectedRow();
        if (row >= 0) {
            txtRouteID.setText(tableModel.getValueAt(row, 0).toString());
            txtRouteName.setText(tableModel.getValueAt(row, 1).toString());
            cmbDeparture.setSelectedItem(tableModel.getValueAt(row, 2).toString());
            cmbDestination.setSelectedItem(tableModel.getValueAt(row, 3).toString());
            cmbTransportType.setSelectedItem(tableModel.getValueAt(row, 4).toString());
            txtDistance.setText(tableModel.getValueAt(row, 5).toString().replace(" km", ""));
            txtPrice.setText(tableModel.getValueAt(row, 6).toString().replace(" RWF", ""));
        }
    }

    private void goBackToDashboard() {
        new dashboard().setVisible(true);
        this.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new routeform().setVisible(true));
    }
}
