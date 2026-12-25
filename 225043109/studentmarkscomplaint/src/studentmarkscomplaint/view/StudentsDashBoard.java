
package studentmarkscomplaint.view;

import javax.swing.*;
import java.awt.*;

public class StudentsDashBoard extends JFrame {

    private int studentId;

    public StudentsDashBoard(int studentId) {

        this.studentId = studentId;

        setTitle("Student Dashboard");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        JLabel titleLabel = new JLabel(
                "STUDENT DASHBOARD",
                SwingConstants.CENTER
        );

        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(
                new GridLayout(4, 1, 10, 10)
        );

        JButton viewMarksButton = new JButton("View My Marks");
        JButton submitComplaintButton =
                new JButton("Submit Marks Complaint");
        JButton complaintStatusButton =
                new JButton("Check Complaint Status");
        JButton logoutButton = new JButton("Logout");

        viewMarksButton.addActionListener(e -> {
    new MarksForm(studentId).setVisible(true);
});
        submitComplaintButton.addActionListener(e -> {
    new complaintForm(studentId).setVisible(true);
});
        

        complaintStatusButton.addActionListener(e -> {
            new ComplaintStatusForm(studentId).setVisible(true);
        });

        logoutButton.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });

        buttonPanel.add(viewMarksButton);
        buttonPanel.add(submitComplaintButton);
        buttonPanel.add(complaintStatusButton);
        buttonPanel.add(logoutButton);

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 50, 30, 50)
        );

        add(mainPanel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new StudentsDashBoard(1001).setVisible(true);
        });
    }
}
