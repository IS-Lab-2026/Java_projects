
package com.studentclearance.controller;

import com.studentclearance.model.Student;
import com.studentclearance.model.StudentDAO;
import com.studentclearance.view.StudentView;

import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.table.DefaultTableModel;

public class StudentController {

    private StudentView view;
    private StudentDAO studentDAO;

    public StudentController(StudentView view) {
        this.view = view;
        this.studentDAO = new StudentDAO();
    }

    public void saveStudent() {

        String regNumber = view.getRegNumber();
        String firstName = view.getFirstName();
        String lastName = view.getLastName();
        String email = view.getEmail();

        if (regNumber.isEmpty() || firstName.isEmpty()
                || lastName.isEmpty() || email.isEmpty()) {

            JOptionPane.showMessageDialog(view,
                    "Please fill in all fields.");
            return;
        }

        Student student = new Student(
                regNumber, firstName, lastName, email
        );

        boolean saved = studentDAO.saveStudent(student);

        if (saved) {
            JOptionPane.showMessageDialog(view,
                    "Student saved successfully!");
        } else {
            JOptionPane.showMessageDialog(view,
                    "Could not save student. Check the database "
                    + "connection or registration number.");
        }
    }

    public void viewStudents() {

        List<Student> students = studentDAO.getAllStudents();

        String[] columns = {
            "Registration Number",
            "First Name",
            "Last Name",
            "Email"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Student student : students) {

            model.addRow(new Object[]{
                student.getRegNumber(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail()
            });
        }

        JTable table = new JTable(model);

        JOptionPane.showMessageDialog(
                view,
                new JScrollPane(table),
                "Registered Students",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
