
package studentmarkscomplaint;

import studentmarkscomplaint.controller.ComplaintController;
import studentmarkscomplaint.model.Complaint;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminComplaintForm extends JFrame {

    private JTable complaintTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusBox;

    private ComplaintController controller =
            new ComplaintController();

    public AdminComplaintForm() {

        setTitle("Administrator - Manage Complaints");
        setSize(1000, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel title = new JLabel(
                "ADMINISTRATOR - COMPLAINT MANAGEMENT",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 22));

        String[] columns = {
            "Complaint ID",
            "Student ID",
            "Course",
            "Marks Received",
            "Expected Marks",
            "Description",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        complaintTable = new JTable(tableModel);

        statusBox = new JComboBox<>(
                new String[]{"Pending", "Reviewed", "Resolved"}
        );

        JButton updateButton = new JButton("Update Status");
        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        JPanel controlPanel = new JPanel();

        controlPanel.add(new JLabel("New Status:"));
        controlPanel.add(statusBox);
        controlPanel.add(updateButton);
        controlPanel.add(refreshButton);
        controlPanel.add(closeButton);

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(complaintTable), BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);

        updateButton.addActionListener(e -> updateStatus());

        refreshButton.addActionListener(e -> loadComplaints());

        closeButton.addActionListener(e -> dispose());

        loadComplaints();
    }

    private void loadComplaints() {

        tableModel.setRowCount(0);

        List<Complaint> complaints =
                controller.getAllComplaints();

        for (Complaint complaint : complaints) {

            Object[] row = {
                complaint.getComplaintId(),
                complaint.getStudentId(),
                complaint.getCourseModule(),
                complaint.getMarksReceived(),
                complaint.getExpectedMarks(),
                complaint.getDescription(),
                complaint.getStatus()
            };

            tableModel.addRow(row);
        }
    }

    private void updateStatus() {

        int selectedRow = complaintTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a complaint first."
            );
            return;
        }

        int complaintId = Integer.parseInt(
                tableModel.getValueAt(selectedRow, 0).toString()
        );

        String newStatus = statusBox.getSelectedItem().toString();

        boolean updated = controller.updateComplaintStatus(
                complaintId,
                newStatus
        );

        if (updated) {
            JOptionPane.showMessageDialog(
                    this,
                    "Complaint status updated successfully!"
            );
            loadComplaints();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to update complaint status."
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new AdminComplaintForm().setVisible(true);
        });
    }
}
