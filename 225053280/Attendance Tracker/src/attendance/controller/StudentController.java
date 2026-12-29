package attendance.controller;

import attendance.model.Student;
import attendance.model.StudentDAO;

public class StudentController {

    private StudentDAO dao;

    public StudentController() {
        dao = new StudentDAO();
    }

    public boolean addStudent(Student student) {
        return dao.addStudent(student);
    }

    public boolean studentExists(String regNo) {
        return dao.studentExists(regNo);
    }

    public String getAllStudents() {
        return dao.getAllStudents();
    }

    public boolean deleteStudent(String regNo) {
        return dao.deleteStudent(regNo);
    }
}