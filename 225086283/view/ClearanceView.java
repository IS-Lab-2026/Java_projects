
package com.studentclearance.view;

import com.studentclearance.controller.ClearanceController;

import javax.swing.*;
import java.awt.*;

public class ClearanceView extends JFrame {

    private JTextField txtStudentId;
    private JTextField txtDepartmentId;
    private JComboBox<String> cmbDecision;
    private JTextArea txtRemarks;

    private JButton btnSave;
    private JButton btnClear;
    private JButton btnView;

    private ClearanceController controller;

    public ClearanceView() {

        setTitle("Student Clearance Management");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        controller = new ClearanceController(this);

        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(15, 15));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 25, 20, 25));

        // Heading
        JLabel heading =
                new JLabel("Clearance Management");

        heading.setFont(
                new Font("Arial", Font.BOLD, 26));

        heading.setHorizontalAlignment(
                SwingConstants.CENTER);

        mainPanel.add(heading, BorderLayout.NORTH);

        // Form panel
        JPanel formPanel = new JPanel(
                new GridLayout(4, 2, 15, 15));

        JLabel lblStudentId =
                new JLabel("Student ID:");

        txtStudentId = new JTextField();

        JLabel lblDepartmentId =
                new JLabel("Department ID:");

        txtDepartmentId = new JTextField();

        JLabel lblDecision =
                new JLabel("Decision:");

        cmbDecision = new JComboBox<>(
                new String[]{
                    "Pending",
                    "Approved",
                    "Rejected"
                });

        JLabel lblRemarks =
                new JLabel("Remarks:");

        txtRemarks = new JTextArea(3, 20);

        txtRemarks.setLineWrap(true);
        txtRemarks.setWrapStyleWord(true);

        JScrollPane remarksScroll =
                new JScrollPane(txtRemarks);

        formPanel.add(lblStudentId);
        formPanel.add(txtStudentId);

        formPanel.add(lblDepartmentId);
        formPanel.add(txtDepartmentId);

        formPanel.add(lblDecision);
        formPanel.add(cmbDecision);

        formPanel.add(lblRemarks);
        formPanel.add(remarksScroll);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(
                new GridLayout(1, 3, 15, 10));

        btnSave = new JButton("Save Clearance");
        btnClear = new JButton("Clear");
        btnView = new JButton("View Records");

        buttonPanel.add(btnSave);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnView);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Button actions
        btnSave.addActionListener(
                e -> controller.saveClearance());

        btnClear.addActionListener(
                e -> clearFields());

        btnView.addActionListener(
                e -> controller.viewClearanceRecords());

        add(mainPanel);
    }

    // GET STUDENT ID
    public String getStudentId() {
        return txtStudentId.getText().trim();
    }

    // GET DEPARTMENT ID
    public String getDepartmentId() {
        return txtDepartmentId.getText().trim();
    }

    // GET DECISION
    public String getDecision() {
        return cmbDecision.getSelectedItem().toString();
    }

    // GET REMARKS
    public String getRemarks() {
        return txtRemarks.getText().trim();
    }

    // CLEAR FORM
    public void clearFields() {

        txtStudentId.setText("");
        txtDepartmentId.setText("");
        txtRemarks.setText("");

        cmbDecision.setSelectedIndex(0);
    }

    // RUN CLEARANCE WINDOW
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new ClearanceView().setVisible(true);
        });
    }
}
