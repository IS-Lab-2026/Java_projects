package attendance.controller;

import attendance.model.AttendanceDAO;

public class AttendanceController {

    private AttendanceDAO dao;

    public AttendanceController() {
        dao = new AttendanceDAO();
    }

    public boolean markAttendance(String regNo, String courseCode, String status) {
        return dao.markAttendance(regNo, courseCode, status);
    }

    public String getAllAttendance() {
        return dao.getAllAttendance();
    }

    public String getReport(String courseCode, boolean showEligibility) {
        return dao.getReport(courseCode, showEligibility);
    }
}