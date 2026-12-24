
package studentmarkscomplaint.view;

import studentmarkscomplaint.model.Complaint;
import studentmarkscomplaint.controller.ComplaintController;

import javax.swing.*;
import java.awt.*;

public class complaintForm extends JFrame {

    private JTextField studentIdField;
    private JTextField courseField;
    private JTextField marksReceivedField;
    private JTextField expectedMarksField;
    private JTextArea descriptionArea;

    private final int loggedInStudentId;

    public complaintForm(int studentId) {

        this.loggedInStudentId = studentId;

        setTitle("Submit Marks Complaint");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        JLabel titleLabel = new JLabel(
                "MARKS COMPLAINT FORM",
                SwingConstants.CENTER
        );

        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));

        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));

        studentIdField = new JTextField(
                String.valueOf(loggedInStudentId)
        );

        studentIdField.setEditable(false);

        courseField = new JTextField();
        marksReceivedField = new JTextField();
        expectedMarksField = new JTextField();
        descriptionArea = new JTextArea(3, 20);

        formPanel.add(new JLabel("Student ID:"));
        formPanel.add(studentIdField);

        formPanel.add(new JLabel("Course / Module:"));
        formPanel.add(courseField);

        formPanel.add(new JLabel("Marks Received:"));
        formPanel.add(marksReceivedField);

        formPanel.add(new JLabel("Expected Marks:"));
        formPanel.add(expectedMarksField);

        formPanel.add(new JLabel("Complaint Description:"));
        formPanel.add(new JScrollPane(descriptionArea));

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JButton submitButton = new JButton("Submit Complaint");
        JButton clearButton = new JButton("Clear");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(submitButton);
        buttonPanel.add(clearButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        add(mainPanel);

        // SUBMIT COMPLAINT
        submitButton.addActionListener(e -> {

            String course = courseField.getText().trim();
            String description = descriptionArea.getText().trim();

            try {

                if (course.isEmpty() || description.isEmpty()
                        || marksReceivedField.getText().trim().isEmpty()
                        || expectedMarksField.getText().trim().isEmpty()) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Please complete all fields."
                    );

                    return;
                }

                double marksReceived = Double.parseDouble(
                        marksReceivedField.getText().trim()
                );

                double expectedMarks = Double.parseDouble(
                        expectedMarksField.getText().trim()
                );

                if (marksReceived < 0 || marksReceived > 100
                        || expectedMarks < 0 || expectedMarks > 100) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Marks must be between 0 and 100."
                    );

                    return;
                }

                Complaint complaint = new Complaint(
                        0,
                        loggedInStudentId,
                        course,
                        marksReceived,
                        expectedMarks,
                        description
                );

                ComplaintController controller =
                        new ComplaintController();

                if (controller.submitComplaint(complaint)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Complaint submitted successfully!"
                    );

                    courseField.setText("");
                    marksReceivedField.setText("");
                    expectedMarksField.setText("");
                    descriptionArea.setText("");

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Complaint submission failed. Please try again."
                    );
                }

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter valid numbers for the marks."
                );
            }
        });

        // CLEAR BUTTON
        clearButton.addActionListener(e -> {

            courseField.setText("");
            marksReceivedField.setText("");
            expectedMarksField.setText("");
            descriptionArea.setText("");
        });
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new complaintForm(1001).setVisible(true);
        });
    }
}
