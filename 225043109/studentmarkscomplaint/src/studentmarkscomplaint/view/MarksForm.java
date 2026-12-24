
package studentmarkscomplaint.view;

import studentmarkscomplaint.controller.MarksController;
import studentmarkscomplaint.model.Mark;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MarksForm extends JFrame {

    private JTable marksTable;
    private DefaultTableModel tableModel;
    private int studentId;

    public MarksForm(int studentId) {

        this.studentId = studentId;

        setTitle("My Academic Marks");
        setSize(850, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel title = new JLabel(
                "MY ACADEMIC MARKS",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 22));

        String[] columns = {
            "Mark ID",
            "Course Module",
            "Marks Obtained",
            "Academic Year",
            "Semester"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        marksTable = new JTable(tableModel);

        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(marksTable), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadMarks());

        closeButton.addActionListener(e -> dispose());

        loadMarks();
    }

    private void loadMarks() {

        tableModel.setRowCount(0);

        MarksController controller = new MarksController();

        List<Mark> marks = controller.getMarksByStudent(studentId);

        for (Mark mark : marks) {

            Object[] row = {
                mark.getMarkId(),
                mark.getCourseModule(),
                mark.getMarksObtained(),
                mark.getAcademicYear(),
                mark.getSemester()
            };

            tableModel.addRow(row);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new MarksForm(1001).setVisible(true);
        });
    }
}
