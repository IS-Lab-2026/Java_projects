package com.mycompany.mudiclinic;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PatientPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private PatientDAO patientDAO;

    public PatientPanel() {
        patientDAO = new PatientDAO();
        setLayout(new BorderLayout());
        setBackground(new Color(244, 246, 248));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- TOP BAR ---
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(244, 246, 248));

        JLabel lblTitle = new JLabel("Patient Records");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(27, 73, 101));
        topPanel.add(lblTitle, BorderLayout.WEST);

        // Buttons Panel (Delete + Add)
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setBackground(new Color(244, 246, 248));

        JButton btnDelete = new JButton("Delete Selected");
        btnDelete.setBackground(new Color(214, 69, 69));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnDelete.setFocusPainted(false);

        JButton btnAdd = new JButton("+ Add Patient");
        btnAdd.setBackground(new Color(14, 124, 123));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAdd.setFocusPainted(false);

        btnPanel.add(btnDelete);
        btnPanel.add(btnAdd);
        topPanel.add(btnPanel, BorderLayout.EAST);

        // --- TABLE ---
        String[] columns = {"ID", "Full Name", "Gender", "DOB", "Phone", "Blood Group"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(27, 73, 101));
        table.getTableHeader().setForeground(Color.WHITE);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- LOAD DATA & ACTIONS ---
        loadPatients();
        btnAdd.addActionListener(e -> showAddPatientDialog());

        btnDelete.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Click a patient row first to delete!", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int patientId = (int) tableModel.getValueAt(selectedRow, 0);
            String patientName = (String) tableModel.getValueAt(selectedRow, 1);

            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete patient: " + patientName + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (patientDAO.deletePatient(patientId)) {
                    JOptionPane.showMessageDialog(this, "Patient deleted successfully.");
                    loadPatients();
                } else {
                    JOptionPane.showMessageDialog(this, "Cannot delete: patient has existing appointments/records.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    private void loadPatients() {
        tableModel.setRowCount(0);
        List<Object[]> patients = patientDAO.getAllPatients();
        for (Object[] row : patients) {
            tableModel.addRow(row);
        }
    }

    private void showAddPatientDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Register New Patient", true);
        dialog.setSize(400, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(8, 2, 10, 10));

        JTextField txtName = new JTextField();
        JComboBox<String> cbGender = new JComboBox<>(new String[]{"MALE", "FEMALE"});
        JTextField txtDob = new JTextField();
        JTextField txtPhone = new JTextField();
        JTextField txtBlood = new JTextField();
        JTextField txtAddress = new JTextField();
        JTextField txtAllergies = new JTextField();

        dialog.add(new JLabel(" Full Name:")); dialog.add(txtName);
        dialog.add(new JLabel(" Gender:")); dialog.add(cbGender);
        dialog.add(new JLabel(" DOB (YYYY-MM-DD):")); dialog.add(txtDob);
        dialog.add(new JLabel(" Phone:")); dialog.add(txtPhone);
        dialog.add(new JLabel(" Blood Group:")); dialog.add(txtBlood);
        dialog.add(new JLabel(" Address:")); dialog.add(txtAddress);
        dialog.add(new JLabel(" Allergies:")); dialog.add(txtAllergies);

        JButton btnSave = new JButton("Save Patient");
        btnSave.setBackground(new Color(46, 158, 91));
        btnSave.setForeground(Color.WHITE);
        dialog.add(new JLabel(""));
        dialog.add(btnSave);

        btnSave.addActionListener(e -> {
            String name = txtName.getText().trim();
            String gender = (String) cbGender.getSelectedItem();
            String dob = txtDob.getText().trim();
            String phone = txtPhone.getText().trim();
            String blood = txtBlood.getText().trim();
            String address = txtAddress.getText().trim();
            String allergies = txtAllergies.getText().trim();

            if (name.isEmpty() || dob.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Name and DOB are required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (patientDAO.addPatient(name, gender, dob, phone, blood, address, allergies)) {
                JOptionPane.showMessageDialog(dialog, "Patient Registered Successfully!");
                dialog.dispose();
                loadPatients();
            } else {
                JOptionPane.showMessageDialog(dialog, "Error saving patient. Check date format (YYYY-MM-DD).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setVisible(true);
    }
}