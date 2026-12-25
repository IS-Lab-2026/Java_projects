package com.clinic.view;

import com.clinic.controller.PatientController;
import com.clinic.model.Patient;
import com.clinic.model.User;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.*;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

public class PatientPanel extends JPanel {

    private int selectedPatientId = -1;
    private boolean isAutoRefreshing = false;

    private final JTextField txtCode = new JTextField(15);
    private final JTextField txtName = new JTextField(15);
    private final JTextField txtDob = new JTextField(15);
    private final JComboBox<String> cmbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JTextField txtPhone = new JTextField(15);
    private final JComboBox<String> cmbBlood = new JComboBox<>(new String[]{"Unknown", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
    private final JTextArea txtAllergies = new JTextArea(3, 15);
    private final JTextField txtEmergency = new JTextField(15);

    private final JTextField txtSearch = new JTextField(20);
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JButton btnSave = new JButton("Save New");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnClear = new JButton("Clear");
    private final JButton btnSearch = new JButton("Search");
    private final JButton btnShowAll = new JButton("Show All");

    public PatientPanel(User currentUser) {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] cols = {"ID", "Code", "Full Name", "DOB", "Gender", "Phone", "Blood", "Allergies", "Emergency Contact"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        initForm();
        initTableSection();
        new PatientController(this, currentUser);
    }

    private void initForm() {
        JPanel formContainer = new JPanel(new BorderLayout(8, 8));
        formContainer.setPreferredSize(new Dimension(350, 0));
        formContainer.setBorder(BorderFactory.createTitledBorder("Patient Profile"));

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtCode.setEditable(false);
        txtCode.setBackground(new Color(240, 240, 240));
        txtDob.setToolTipText("Format: YYYY-MM-DD (e.g., 1995-04-20)");

        int row = 0;
        addField(fieldsPanel, gbc, row++, "Patient Code:", txtCode);
        addField(fieldsPanel, gbc, row++, "Full Name *:", txtName);
        addField(fieldsPanel, gbc, row++, "DOB (YYYY-MM-DD) *:", txtDob);
        addField(fieldsPanel, gbc, row++, "Gender:", cmbGender);
        addField(fieldsPanel, gbc, row++, "Phone *:", txtPhone);
        addField(fieldsPanel, gbc, row++, "Blood Group:", cmbBlood);

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        fieldsPanel.add(new JLabel("Known Allergies:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        txtAllergies.setLineWrap(true);
        txtAllergies.setWrapStyleWord(true);
        fieldsPanel.add(new JScrollPane(txtAllergies), gbc);
        row++;

        addField(fieldsPanel, gbc, row, "Emergency Contact:", txtEmergency);
        formContainer.add(fieldsPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(8, 6, 6, 6));

        btnSave.setBackground(new Color(22, 128, 72));
        btnSave.setForeground(Color.WHITE);
        btnUpdate.setBackground(new Color(15, 82, 130));
        btnUpdate.setForeground(Color.WHITE);
        btnDelete.setBackground(new Color(180, 45, 45));
        btnDelete.setForeground(Color.WHITE);

        btnPanel.add(btnSave);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        formContainer.add(btnPanel, BorderLayout.SOUTH);
        add(formContainer, BorderLayout.WEST);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        panel.add(comp, gbc);
    }

    private void initTableSection() {
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Registered Patients"));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchPanel.add(new JLabel("Search (Code / Name / Phone):"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);
        rightPanel.add(searchPanel, BorderLayout.NORTH);

        rightPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(rightPanel, BorderLayout.CENTER);
    }

    public void displayPatients(List<Patient> patients, int preserveSelectedId) {
        isAutoRefreshing = true;
        try {
            tableModel.setRowCount(0);
            for (Patient p : patients) {
                tableModel.addRow(new Object[]{
                    p.getPatientId(), p.getPatientCode(), p.getFullName(),
                    p.getDateOfBirth(), p.getGender(), p.getPhone(),
                    p.getBloodGroup(), p.getAllergies(), p.getEmergencyContact()
                });
                if (preserveSelectedId != -1 && p.getPatientId() == preserveSelectedId) {
                    int lastRow = tableModel.getRowCount() - 1;
                    table.setRowSelectionInterval(lastRow, lastRow);
                }
            }
        } finally {
            isAutoRefreshing = false;
        }
    }

    public void populateFormFromSelectedRow() {
        int r = table.getSelectedRow();
        if (r == -1) return;
        selectedPatientId = Integer.parseInt(tableModel.getValueAt(r, 0).toString());
        txtCode.setText(str(tableModel.getValueAt(r, 1)));
        txtName.setText(str(tableModel.getValueAt(r, 2)));
        txtDob.setText(str(tableModel.getValueAt(r, 3)));
        cmbGender.setSelectedItem(str(tableModel.getValueAt(r, 4)));
        txtPhone.setText(str(tableModel.getValueAt(r, 5)));
        cmbBlood.setSelectedItem(str(tableModel.getValueAt(r, 6)));
        txtAllergies.setText(str(tableModel.getValueAt(r, 7)));
        txtEmergency.setText(str(tableModel.getValueAt(r, 8)));
        btnSave.setEnabled(false);
        btnUpdate.setEnabled(true);
    }

    public void resetFormFields(String nextCode) {
        selectedPatientId = -1;
        txtCode.setText(nextCode);
        txtName.setText("");
        txtDob.setText("");
        cmbGender.setSelectedIndex(0);
        txtPhone.setText("");
        cmbBlood.setSelectedIndex(0);
        txtAllergies.setText("");
        txtEmergency.setText("");
        table.clearSelection();
        btnSave.setEnabled(true);
        btnUpdate.setEnabled(false);
    }

    // View Getters & Listener Hooks
    public boolean isAutoRefreshing() { return isAutoRefreshing; }
    public int getSelectedTableRow() { return table.getSelectedRow(); }
    public int getSelectedPatientId() { return selectedPatientId; }
    public String getPatientCode() { return txtCode.getText().trim(); }
    public String getFullName() { return txtName.getText().trim(); }
    public String getDobText() { return txtDob.getText().trim(); }
    public String getGender() { return (String) cmbGender.getSelectedItem(); }
    public String getPhone() { return txtPhone.getText().trim(); }
    public String getBloodGroup() { return (String) cmbBlood.getSelectedItem(); }
    public String getAllergies() { return txtAllergies.getText().trim(); }
    public String getEmergencyContact() { return txtEmergency.getText().trim(); }
    public String getSearchKeyword() { return txtSearch.getText().trim(); }
    public void clearSearch() { txtSearch.setText(""); }
    public void setDeleteEnabled(boolean enabled) { btnDelete.setEnabled(enabled); }

    public void addSaveListener(ActionListener l) { btnSave.addActionListener(l); }
    public void addUpdateListener(ActionListener l) { btnUpdate.addActionListener(l); }
    public void addDeleteListener(ActionListener l) { btnDelete.addActionListener(l); }
    public void addClearListener(ActionListener l) { btnClear.addActionListener(l); }
    public void addSearchListener(ActionListener l) {
        btnSearch.addActionListener(l);
        txtSearch.addActionListener(l);
    }
    public void addShowAllListener(ActionListener l) { btnShowAll.addActionListener(l); }
    public void addRowSelectionListener(ListSelectionListener l) { table.getSelectionModel().addListSelectionListener(l); }

    public void showInfo(String msg) { JOptionPane.showMessageDialog(this, msg); }
    public void showWarning(String msg) { JOptionPane.showMessageDialog(this, msg, "Validation", JOptionPane.WARNING_MESSAGE); }
    public void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    public boolean confirmDelete(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "Confirm Delete", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private String str(Object obj) { return obj == null ? "" : obj.toString(); }
}