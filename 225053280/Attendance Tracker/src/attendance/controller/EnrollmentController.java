package attendance.controller;

import attendance.model.EnrollmentDAO;

public class EnrollmentController {

    private EnrollmentDAO dao;

    public EnrollmentController() {
        dao = new EnrollmentDAO();
    }

    public boolean enrollStudent(String regNo, String courseCode) {
        return dao.enrollStudent(regNo, courseCode);
    }

    public boolean isEnrolled(String regNo, String courseCode) {
        return dao.isEnrolled(regNo, courseCode);
    }

    public String getAllEnrollments() {
        return dao.getAllEnrollments();
    }
}