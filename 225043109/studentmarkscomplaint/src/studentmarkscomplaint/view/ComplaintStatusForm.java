
package studentmarkscomplaint.view;

import studentmarkscomplaint.controller.ComplaintController;
import studentmarkscomplaint.model.Complaint;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ComplaintStatusForm extends JFrame {

    private JTable complaintTable;
    private DefaultTableModel tableModel;
    private int studentId;

    public ComplaintStatusForm(int studentId) {

        this.studentId = studentId;

        setTitle("My Complaint Status");
        setSize(850, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel title = new JLabel(
                "MY COMPLAINTS AND STATUS",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 22));

        String[] columns = {
            "Complaint ID",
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

        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(complaintTable), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadComplaints());

        closeButton.addActionListener(e -> dispose());

        loadComplaints();
    }

    private void loadComplaints() {

        tableModel.setRowCount(0);

        ComplaintController controller =
                new ComplaintController();

        List<Complaint> complaints =
                controller.getComplaintsByStudent(studentId);

        for (Complaint complaint : complaints) {

            Object[] row = {
                complaint.getComplaintId(),
                complaint.getCourseModule(),
                complaint.getMarksReceived(),
                complaint.getExpectedMarks(),
                complaint.getDescription(),
                complaint.getStatus()
            };

            tableModel.addRow(row);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new ComplaintStatusForm(1001).setVisible(true);
        });
    }
}
