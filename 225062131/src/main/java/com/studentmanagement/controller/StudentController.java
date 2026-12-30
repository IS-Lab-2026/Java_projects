/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.controller;
import com.studentmanagement.model.Student;
import com.studentmanagement.database.FileManager;
import java.util.ArrayList;

public class StudentController {

    private ArrayList<Student> students = new ArrayList<>();

    private final String fileName = "students.txt";

    // Load saved students when the controller starts
    public StudentController() {
        loadStudents();
    }

    // Register student
    public boolean registerStudent(Student student) {

        for (Student s : students) {
            if (s.getStudentId() == student.getStudentId()) {
                return false;
            }
        }

        students.add(student);
        saveStudents();

        return true;
    }

    // View all students
    public ArrayList<Student> getAllStudents() {
        return students;
    }

    // Search student
    public Student searchStudent(int id) {

        for (Student s : students) {
            if (s.getStudentId() == id) {
                return s;
            }
        }

        return null;
    }

    // Delete student
    public boolean deleteStudent(int id) {

        Student student = searchStudent(id);

        if (student != null) {
            students.remove(student);
            saveStudents();
            return true;
        }

        return false;
    }

    // Update student
    public boolean updateStudent(int id, String firstName,
                                 String lastName, String email) {

        Student student = searchStudent(id);

        if (student != null) {
            student.setFirstName(firstName);
            student.setLastName(lastName);
            student.setEmail(email);

            saveStudents();
            return true;
        }

        return false;
    }

    // Save students into file
    private void saveStudents() {

        ArrayList<String> data = new ArrayList<>();

        for (Student s : students) {

            String record = s.getStudentId() + "|"
                    + s.getFirstName() + "|"
                    + s.getLastName() + "|"
                    + s.getGender() + "|"
                    + s.getEmail() + "|"
                    + s.getPhone() + "|"
                    + s.getDepartment();

            data.add(record);
        }

        FileManager.saveData(fileName, data);
    }

    // Load students from file
    private void loadStudents() {

        ArrayList<String> data = FileManager.readData(fileName);

        for (String record : data) {

            String[] details = record.split("\\|", -1);

            if (details.length == 7) {

                try {
                    Student student = new Student(
                            Integer.parseInt(details[0]),
                            details[1],
                            details[2],
                            details[3],
                            details[4],
                            details[5],
                            details[6]
                    );

                    students.add(student);

                } catch (NumberFormatException e) {
                    System.out.println("Invalid student record: " + record);
                }
            }
        }
    }
    
}
