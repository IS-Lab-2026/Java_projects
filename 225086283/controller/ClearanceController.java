
package com.studentclearance.controller;

import com.studentclearance.model.Clearance;
import com.studentclearance.model.ClearanceDAO;
import com.studentclearance.view.ClearanceView;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.List;

public class ClearanceController {

    private ClearanceView view;
    private ClearanceDAO dao;

    public ClearanceController(ClearanceView view) {
        this.view = view;
        this.dao = new ClearanceDAO();
    }

    // SAVE CLEARANCE
    public void saveClearance() {

        try {

            int studentId =
                    Integer.parseInt(view.getStudentId());

            int departmentId =
                    Integer.parseInt(view.getDepartmentId());

            String decision = view.getDecision();
            String remarks = view.getRemarks();

            if (studentId <= 0 || departmentId <= 0) {

                JOptionPane.showMessageDialog(
                        view,
                        "Student ID and Department ID must be positive numbers."
                );

                return;
            }

            Clearance clearance = new Clearance(
                    studentId,
                    departmentId,
                    decision,
                    remarks
            );

            boolean saved = dao.saveClearance(clearance);

            if (saved) {

                JOptionPane.showMessageDialog(
                        view,
                        "Clearance saved successfully!"
                );

                view.clearFields();

            } else {

                JOptionPane.showMessageDialog(
                        view,
                        "Could not save clearance. Check the IDs and database connection."
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    view,
                    "Please enter valid numeric Student and Department IDs."
            );
        }
    }

    // VIEW CLEARANCE RECORDS
    public void viewClearanceRecords() {

        try {

            List<String[]> records =
                    dao.getAllClearanceRecords();

            String[] columns = {
                "Record ID",
                "Student ID",
                "Student Name",
                "Department",
                "Decision",
                "Remarks",
                "Request Date"
            };

            DefaultTableModel model =
                    new DefaultTableModel(columns, 0) {

                @Override
                public boolean isCellEditable(
                        int row, int column) {
                    return false;
                }
            };

            for (String[] record : records) {
                model.addRow(record);
            }

            JTable table = new JTable(model);

            table.setAutoResizeMode(
                    JTable.AUTO_RESIZE_OFF);

            table.setRowHeight(25);

            JScrollPane scrollPane =
                    new JScrollPane(table);

            scrollPane.setPreferredSize(
                    new java.awt.Dimension(850, 300));

            if (records.isEmpty()) {

                JOptionPane.showMessageDialog(
                        view,
                        "No clearance records found."
                );

            } else {

                JOptionPane.showMessageDialog(
                        view,
                        scrollPane,
                        "All Clearance Records",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    view,
                    "Error retrieving clearance records: "
                    + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}
