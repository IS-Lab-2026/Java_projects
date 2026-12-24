
package studentmarkscomplaint.view;

import studentmarkscomplaint.AdminComplaintForm;
import javax.swing.*;
import java.awt.*;

import studentmarkscomplaint.model.Student;
import studentmarkscomplaint.controller.StudentController;

public class LoginForm extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    private JButton loginButton;
    private JButton registerButton;
    private JButton clearButton;

    public LoginForm() {

        setTitle("Students Marks Complaint System");
        setSize(550, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));

        JLabel titleLabel = new JLabel(
                "STUDENTS MARKS COMPLAINT SYSTEM",
                SwingConstants.CENTER
        );

        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));

        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 15));

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        formPanel.add(new JLabel("Username:"));
        formPanel.add(usernameField);

        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        loginButton = new JButton("Login");
        registerButton = new JButton("Register");
        clearButton = new JButton("Clear");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(clearButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        add(mainPanel);

        // LOGIN BUTTON
        loginButton.addActionListener(e -> loginUser());

        // REGISTER BUTTON
        registerButton.addActionListener(e -> registerUser());

        // CLEAR BUTTON
        clearButton.addActionListener(e -> {
            usernameField.setText("");
            passwordField.setText("");
        });
    }

    private void loginUser() {

        String username = usernameField.getText().trim();

        String password =
                new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter username and password."
            );

            return;
        }

        // ADMINISTRATOR LOGIN
        if (username.equals("admin")
                && password.equals("1234")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Administrator login successful!"
            );

            new AdminComplaintForm().setVisible(true);
            dispose();

            return;
        }

        // STUDENT LOGIN FROM MYSQL
        StudentController controller = new StudentController();

        Student student = controller.authenticateStudent(
                username,
                password
        );

        if (student != null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Welcome " + student.getStudentName() + "!"
            );

            new StudentsDashBoard(
                    student.getStudentId()
            ).setVisible(true);

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password."
            );
        }
    }

    // STUDENT REGISTRATION
    private void registerUser() {

        try {

            String idText = JOptionPane.showInputDialog(
                    this, "Enter Student ID:"
            );

            if (idText == null) return;

            int studentId = Integer.parseInt(idText.trim());

            String name = JOptionPane.showInputDialog(
                    this, "Enter Student Name:"
            );

            if (name == null || name.trim().isEmpty()) return;

            String course = JOptionPane.showInputDialog(
                    this, "Enter Course:"
            );

            if (course == null || course.trim().isEmpty()) return;

            String username = JOptionPane.showInputDialog(
                    this, "Create Username:"
            );

            if (username == null || username.trim().isEmpty()) return;

            String password = JOptionPane.showInputDialog(
                    this, "Create Password:"
            );

            if (password == null || password.trim().isEmpty()) return;

            Student student = new Student(
                    studentId,
                    name.trim(),
                    username.trim(),
                    password,
                    course.trim()
            );

            StudentController controller = new StudentController();

            if (controller.registerStudent(student)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Student registered successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Registration failed. Check whether the Student ID or Username already exists."
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Student ID must be a valid number."
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}
