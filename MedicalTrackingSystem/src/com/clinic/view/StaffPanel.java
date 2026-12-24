package com.clinic.view;

import com.clinic.controller.StaffController;
import com.clinic.model.User;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.*;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

public class StaffPanel extends JPanel {

    private int selectedUserId = -1;
    private boolean autoRefreshing = false;

    private final JTextField txtFullName = new JTextField(16);
    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);
    private final JComboBox<String> cmbRole = new JComboBox<>(new String[]{"DOCTOR", "NURSE", "ACCOUNTANT", "ADMIN"});

    private final JButton btnAdd = new JButton("Create Staff User");
    private final JButton btnUpdate = new JButton("Update Name/Role");
    private final JButton btnResetPass = new JButton("Reset Password");
    private final JButton btnDelete = new JButton("Delete User");
    private final JButton btnClear = new JButton("Clear");

    private final DefaultTableModel userModel;
    private final JTable tblUsers;

    private final JTextField txtAuditSearch = new JTextField(18);
    private final JButton btnAuditSearch = new JButton("Search Logs");
    private final JButton btnAuditRefresh = new JButton("Refresh Logs");
    private final DefaultTableModel auditModel;
    private final JTable tblAuditLogs;

    public StaffPanel(User currentUser) {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ================= LEFT PANEL (Staff Form) =================
        JPanel formContainer = new JPanel(new BorderLayout(8, 8));
        formContainer.setPreferredSize(new Dimension(340, 0));
        formContainer.setBorder(BorderFactory.createTitledBorder("Register / Manage Staff Account"));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int r = 0;
        addField(form, gbc, r++, "Full Name:", txtFullName);
        addField(form, gbc, r++, "Username:", txtUsername);
        addField(form, gbc, r++, "Password:", txtPassword);
        addField(form, gbc, r++, "Role:", cmbRole);

        JPanel btnPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(8, 6, 6, 6));

        btnAdd.setBackground(new Color(22, 128, 72));
        btnAdd.setForeground(Color.WHITE);
        btnUpdate.setBackground(new Color(15, 82, 130));
        btnUpdate.setForeground(Color.WHITE);
        btnResetPass.setBackground(new Color(200, 120, 0));
        btnResetPass.setForeground(Color.WHITE);
        btnDelete.setBackground(new Color(180, 45, 45));
        btnDelete.setForeground(Color.WHITE);

        btnUpdate.setEnabled(false);
        btnResetPass.setEnabled(false);
        btnDelete.setEnabled(false);

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnResetPass);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        formContainer.add(form, BorderLayout.NORTH);
        formContainer.add(btnPanel, BorderLayout.SOUTH);
        add(formContainer, BorderLayout.WEST);

        // ================= RIGHT PANEL (Staff Table + Audit Logs) =================
        userModel = new DefaultTableModel(new String[]{"User ID", "Username", "Full Name", "Role"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblUsers = new JTable(userModel);
        tblUsers.setRowHeight(24);
        tblUsers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Registered Staff (Click a row to update or reset password)"));
        tablePanel.add(new JScrollPane(tblUsers), BorderLayout.CENTER);

        // Audit Logs Section
        JPanel auditPanel = new JPanel(new BorderLayout(6, 6));
        auditPanel.setBorder(BorderFactory.createTitledBorder("System Audit Logs (Latest 200 Actions)"));

        JPanel auditTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        auditTop.add(new JLabel("Filter (Staff / Action / Ref):"));
        auditTop.add(txtAuditSearch);
        auditTop.add(btnAuditSearch);
        auditTop.add(btnAuditRefresh);

        auditModel = new DefaultTableModel(new String[]{"Log ID", "Timestamp", "Staff Name", "Role", "Action", "Record Ref"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblAuditLogs = new JTable(auditModel);
        tblAuditLogs.setRowHeight(22);

        auditPanel.add(auditTop, BorderLayout.NORTH);
        auditPanel.add(new JScrollPane(tblAuditLogs), BorderLayout.CENTER);

        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tablePanel, auditPanel);
        rightSplit.setResizeWeight(0.45);
        add(rightSplit, BorderLayout.CENTER);

        new StaffController(this, currentUser);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        panel.add(comp, gbc);
    }

    public void displayUsers(List<User> users, int preserveSelectedId) {
        autoRefreshing = true;
        try {
            userModel.setRowCount(0);
            for (User u : users) {
                userModel.addRow(new Object[]{u.getUserId(), u.getUsername(), u.getFullName(), u.getRole()});
                if (preserveSelectedId != -1 && u.getUserId() == preserveSelectedId) {
                    int lastRow = userModel.getRowCount() - 1;
                    tblUsers.setRowSelectionInterval(lastRow, lastRow);
                }
            }
        } finally {
            autoRefreshing = false;
        }
    }

    public void displayAuditLogs(List<Object[]> logs) {
        auditModel.setRowCount(0);
        for (Object[] row : logs) {
            auditModel.addRow(row);
        }
    }

    public void populateFormFromSelectedRow() {
        int r = tblUsers.getSelectedRow();
        if (r < 0) return;

        selectedUserId = Integer.parseInt(userModel.getValueAt(r, 0).toString());
        txtUsername.setText(userModel.getValueAt(r, 1).toString());
        txtUsername.setEditable(false);
        txtFullName.setText(userModel.getValueAt(r, 2).toString());
        cmbRole.setSelectedItem(userModel.getValueAt(r, 3).toString());
        txtPassword.setText("");

        btnAdd.setEnabled(false);
        btnUpdate.setEnabled(true);
        btnResetPass.setEnabled(true);
        btnDelete.setEnabled(true);
    }

    public void clearForm() {
        selectedUserId = -1;
        txtFullName.setText("");
        txtUsername.setText("");
        txtUsername.setEditable(true);
        txtPassword.setText("");
        cmbRole.setSelectedIndex(0);
        tblUsers.clearSelection();

        btnAdd.setEnabled(true);
        btnUpdate.setEnabled(false);
        btnResetPass.setEnabled(false);
        btnDelete.setEnabled(false);
    }

    public boolean isAutoRefreshing() { return autoRefreshing; }
    public int getSelectedUserId() { return selectedUserId; }
    public String getFullName() { return txtFullName.getText().trim(); }
    public String getUsername() { return txtUsername.getText().trim(); }
    public String getPassword() { return new String(txtPassword.getPassword()); }
    public String getSelectedRole() { return (String) cmbRole.getSelectedItem(); }
    public String getAuditKeyword() { return txtAuditSearch.getText().trim(); }

    public void addCreateListener(ActionListener l) { btnAdd.addActionListener(l); }
    public void addUpdateListener(ActionListener l) { btnUpdate.addActionListener(l); }
    public void addResetPasswordListener(ActionListener l) { btnResetPass.addActionListener(l); }
    public void addDeleteListener(ActionListener l) { btnDelete.addActionListener(l); }
    public void addClearListener(ActionListener l) { btnClear.addActionListener(l); }
    public void addUserSelectionListener(ListSelectionListener l) { tblUsers.getSelectionModel().addListSelectionListener(l); }
    public void addAuditSearchListener(ActionListener l) {
        btnAuditSearch.addActionListener(l);
        txtAuditSearch.addActionListener(l);
    }
    public void addAuditRefreshListener(ActionListener l) { btnAuditRefresh.addActionListener(l); }

    public void showInfo(String msg) { JOptionPane.showMessageDialog(this, msg); }
    public void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    public boolean confirmAction(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}