package com.librarysystem.controller;

import com.librarysystem.dao.StudentDAO;
import com.librarysystem.model.Student;
import java.util.ArrayList;

public class StudentController {

    private StudentDAO studentdao = new StudentDAO();

    public boolean addStudent(String studentid, String firstname,
            String lastname, String department) {

        Student student = new Student(
                studentid, firstname, lastname, department);

        return studentdao.addStudent(student);
    }

    public ArrayList<Student> getAllStudents() {
        return studentdao.getAllStudents();
    }

    public boolean updateStudent(String studentid, String firstname,
            String lastname, String department) {

        Student student = new Student(
                studentid, firstname, lastname, department);

        return studentdao.updateStudent(student);
    }

    public boolean deleteStudent(String studentid) {
        return studentdao.deleteStudent(studentid);
    }
}