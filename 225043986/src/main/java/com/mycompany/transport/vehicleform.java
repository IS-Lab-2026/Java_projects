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

public class vehicleform extends JFrame {

    // Theme Colors matching your mockup
    private static final Color BG_DARK = new Color(15, 18, 24);
    private static final Color BANNER_NAVY = new Color(18, 52, 92);
    private static final Color INPUT_BG = new Color(24, 28, 36);
    private static final Color INPUT_BORDER = new Color(52, 60, 74);
    private static final Color BTN_BLUE = new Color(26, 86, 168);
    private static final Color TEXT_LIGHT = new Color(235, 240, 248);
    private static final Color TEXT_SUBTLE = new Color(165, 176, 192);

    // Form Fields (matching variable names in your design)
    private JTextField txtVehicleID;
    private JTextField txtVehicleName;
    private JComboBox<String> cmbTransportType;
    private JTextField txtPlateNumber;
    private JSpinner spnCapacity;
    private JTextField txtPrice;
    private JComboBox<String> cmbAvailability;

    // Table
    private DefaultTableModel tableModel;
    private JTable tblVehicles;

    public vehicleform() {
        initUI();
    }

    private void initUI() {
        setTitle("Vehicle Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(620, 780);
        setMinimumSize(new Dimension(540, 700));
        setLocationRelativeTo(null);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(BG_DARK);
        root.setBorder(new EmptyBorder(20, 22, 20, 22));

        // 1. TOP BANNER CARD
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(BANNER_NAVY);
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
        banner.setBorder(new CompoundBorder(
                new LineBorder(new Color(45, 92, 148), 1, true),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JPanel bannerLeft = new JPanel();
        bannerLeft.setLayout(new BoxLayout(bannerLeft, BoxLayout.Y_AXIS));
        bannerLeft.setOpaque(false);

        JLabel lblTitle = new JLabel("Vehicle Management");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Register and manage transport vehicles");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(195, 212, 232));

        bannerLeft.add(lblTitle);
        bannerLeft.add(Box.createRigidArea(new Dimension(0, 5)));
        bannerLeft.add(lblSubtitle);

        JButton btnBack = new JButton("Back");
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBack.setForeground(Color.WHITE);
        btnBack.setBackground(new Color(28, 68, 118));
        btnBack.setFocusPainted(false);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.setBorder(new CompoundBorder(
                new LineBorder(new Color(80, 125, 180), 1, true),
                new EmptyBorder(6, 14, 6, 14)
        ));
        btnBack.addActionListener(e -> goBackToDashboard());

        JPanel bannerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bannerRight.setOpaque(false);
        bannerRight.add(btnBack);

        banner.add(bannerLeft, BorderLayout.CENTER);
        banner.add(bannerRight, BorderLayout.EAST);

        root.add(banner);
        root.add(Box.createRigidArea(new Dimension(0, 20)));

        // 2. VEHICLE DETAILS SECTION
        JLabel lblDetailsHeading = new JLabel("Vehicle Details");
        lblDetailsHeading.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblDetailsHeading.setForeground(TEXT_LIGHT);
        lblDetailsHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(lblDetailsHeading);
        root.add(Box.createRigidArea(new Dimension(0, 14)));

        // Initialize inputs
        txtVehicleID = createTextField("e.g. VH-001");
        txtVehicleName = createTextField("e.g. Toyota Coaster");
        cmbTransportType = createComboBox(new String[]{"Bus", "Van", "Taxi", "Car", "Moto"});
        txtPlateNumber = createTextField("e.g. RAD 123 A");

        spnCapacity = new JSpinner(new SpinnerNumberModel(14, 1, 100, 1));
        styleSpinner(spnCapacity);

        txtPrice = createTextField("e.g. 25.00");
        cmbAvailability = createComboBox(new String[]{"Available", "In Transit", "Maintenance", "Unavailable"});

        // Grid of 2 columns (3 rows of pairs + 1 row for Availability)
        JPanel formGrid = new JPanel(new GridLayout(4, 2, 14, 12));
        formGrid.setOpaque(false);
        formGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        formGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 275));

        formGrid.add(wrapField("Vehicle ID", txtVehicleID));
        formGrid.add(wrapField("Vehicle Name", txtVehicleName));
        formGrid.add(wrapField("Transport Type", cmbTransportType));
        formGrid.add(wrapField("Plate Number", txtPlateNumber));
        formGrid.add(wrapField("Capacity", spnCapacity));
        formGrid.add(wrapField("Price", txtPrice));
        formGrid.add(wrapField("Availability", cmbAvailability));
        formGrid.add(Box.createGlue()); // Keeps Availability in the left column

        root.add(formGrid);
        root.add(Box.createRigidArea(new Dimension(0, 16)));

        // 3. CRUD ACTION BUTTONS ROW
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JButton btnAdd = createBlueButton("Add Vehicle");
        btnAdd.addActionListener(e -> addVehicle());

        JButton btnUpdate = createBlueButton("Update");
        btnUpdate.addActionListener(e -> updateVehicle());

        JButton btnDelete = createBlueButton("Delete");
        btnDelete.addActionListener(e -> deleteVehicle());

        JButton btnClear = createBlueButton("Clear");
        btnClear.addActionListener(e -> clearForm());

        buttonRow.add(btnAdd);
        buttonRow.add(btnUpdate);
        buttonRow.add(btnDelete);
        buttonRow.add(btnClear);

        root.add(buttonRow);
        root.add(Box.createRigidArea(new Dimension(0, 22)));

        // 4. VEHICLE RECORDS TABLE SECTION
        JLabel lblRecordsHeading = new JLabel("Vehicle Records");
        lblRecordsHeading.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblRecordsHeading.setForeground(TEXT_LIGHT);
        lblRecordsHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(lblRecordsHeading);
        root.add(Box.createRigidArea(new Dimension(0, 10)));

        String[] columns = {"Vehicle ID", "Name", "Type", "Plate", "Capacity", "Price", "Availability"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblVehicles = new JTable(tableModel);
        tblVehicles.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblVehicles.setRowHeight(30);
        tblVehicles.setBackground(INPUT_BG);
        tblVehicles.setForeground(TEXT_LIGHT);
        tblVehicles.setGridColor(INPUT_BORDER);
        tblVehicles.setSelectionBackground(new Color(34, 68, 112));
        tblVehicles.setSelectionForeground(Color.WHITE);
        tblVehicles.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Clicking a row loads its values into the fields above for easy Update/Delete
        tblVehicles.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                populateFieldsFromSelectedRow();
            }
        });

        JTableHeader th = tblVehicles.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 12));
        th.setBackground(BG_DARK);
        th.setForeground(TEXT_SUBTLE);

        JScrollPane scrollPane = new JScrollPane(tblVehicles);
        scrollPane.getViewport().setBackground(INPUT_BG);
        scrollPane.setBorder(new LineBorder(INPUT_BORDER, 1, true));
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        root.add(scrollPane);
        setContentPane(root);
    }

    // --- Helper UI Builders ---

    private JPanel wrapField(String labelText, JComponent field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_LIGHT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setPreferredSize(new Dimension(240, 36));

        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(field);
        return panel;
    }

    private JTextField createTextField(String tooltip) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(INPUT_BG);
        tf.setForeground(TEXT_LIGHT);
        tf.setCaretColor(Color.WHITE);
        tf.setToolTipText(tooltip);
        tf.setBorder(new CompoundBorder(
                new LineBorder(INPUT_BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return tf;
    }

    private JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> cmb = new JComboBox<>(items);
        cmb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmb.setBackground(INPUT_BG);
        cmb.setForeground(TEXT_LIGHT);
        cmb.setBorder(new LineBorder(INPUT_BORDER, 1, true));
        return cmb;
    }

    private void styleSpinner(JSpinner spinner) {
        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        spinner.setBorder(new LineBorder(INPUT_BORDER, 1, true));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setBackground(INPUT_BG);
            tf.setForeground(TEXT_LIGHT);
            tf.setCaretColor(Color.WHITE);
            tf.setHorizontalAlignment(SwingConstants.LEFT);
            tf.setBorder(new EmptyBorder(4, 10, 4, 10));
        }
    }

    private JButton createBlueButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(BTN_BLUE);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 15, 9, 15));
        return btn;
    }

    // --- CRUD Operations ---

    private void addVehicle() {
        String id = txtVehicleID.getText().trim();
        String name = txtVehicleName.getText().trim();
        String type = cmbTransportType.getSelectedItem().toString();
        String plate = txtPlateNumber.getText().trim();
        String capacity = spnCapacity.getValue().toString();
        String price = txtPrice.getText().trim();
        String availability = cmbAvailability.getSelectedItem().toString();

        if (id.isEmpty() || name.isEmpty() || plate.isEmpty() || price.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in Vehicle ID, Name, Plate Number, and Price.",
                    "Missing Fields", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Prevent duplicate Vehicle ID
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (tableModel.getValueAt(i, 0).toString().equalsIgnoreCase(id)) {
                JOptionPane.showMessageDialog(this, "Vehicle ID already exists. Use Update instead.",
                        "Duplicate ID", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        tableModel.addRow(new Object[]{id, name, type, plate, capacity, price, availability});
        clearForm();
    }

    private void updateVehicle() {
        int selectedRow = tblVehicles.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a vehicle row in the table to update.");
            return;
        }

        String id = txtVehicleID.getText().trim();
        String name = txtVehicleName.getText().trim();
        String type = cmbTransportType.getSelectedItem().toString();
        String plate = txtPlateNumber.getText().trim();
        String capacity = spnCapacity.getValue().toString();
        String price = txtPrice.getText().trim();
        String availability = cmbAvailability.getSelectedItem().toString();

        if (id.isEmpty() || name.isEmpty() || plate.isEmpty() || price.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All text fields must be filled to update.");
            return;
        }

        tableModel.setValueAt(id, selectedRow, 0);
        tableModel.setValueAt(name, selectedRow, 1);
        tableModel.setValueAt(type, selectedRow, 2);
        tableModel.setValueAt(plate, selectedRow, 3);
        tableModel.setValueAt(capacity, selectedRow, 4);
        tableModel.setValueAt(price, selectedRow, 5);
        tableModel.setValueAt(availability, selectedRow, 6);

        JOptionPane.showMessageDialog(this, "Vehicle updated successfully.");
        clearForm();
    }

    private void deleteVehicle() {
        int selectedRow = tblVehicles.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a vehicle row to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete selected vehicle?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            tableModel.removeRow(selectedRow);
            clearForm();
        }
    }

    private void clearForm() {
        txtVehicleID.setText("");
        txtVehicleName.setText("");
        cmbTransportType.setSelectedIndex(0);
        txtPlateNumber.setText("");
        spnCapacity.setValue(14);
        txtPrice.setText("");
        cmbAvailability.setSelectedIndex(0);
        tblVehicles.clearSelection();
    }

    private void populateFieldsFromSelectedRow() {
        int row = tblVehicles.getSelectedRow();
        if (row >= 0) {
            txtVehicleID.setText(tableModel.getValueAt(row, 0).toString());
            txtVehicleName.setText(tableModel.getValueAt(row, 1).toString());
            cmbTransportType.setSelectedItem(tableModel.getValueAt(row, 2).toString());
            txtPlateNumber.setText(tableModel.getValueAt(row, 3).toString());
            spnCapacity.setValue(Integer.parseInt(tableModel.getValueAt(row, 4).toString()));
            txtPrice.setText(tableModel.getValueAt(row, 5).toString());
            cmbAvailability.setSelectedItem(tableModel.getValueAt(row, 6).toString());
        }
    }

    private void goBackToDashboard() {
        dashboard d = new dashboard();
        d.setVisible(true);
        this.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new vehicleform().setVisible(true));
    }
}