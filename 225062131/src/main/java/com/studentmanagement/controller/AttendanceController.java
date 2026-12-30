/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.controller;
import com.studentmanagement.model.Attendance;
import com.studentmanagement.database.FileManager;
import java.util.ArrayList;

public class AttendanceController {

    private ArrayList<Attendance> attendanceRecords;
    private final String fileName = "attendance.txt";

    public AttendanceController() {
        attendanceRecords = new ArrayList<>();
        loadAttendance();
    }

    // Add Attendance
    public boolean addAttendance(Attendance attendance) {

        for (Attendance a : attendanceRecords) {
            if (a.getAttendanceId() == attendance.getAttendanceId()) {
                return false;
            }
        }

        attendanceRecords.add(attendance);
        saveAttendance();

        return true;
    }

    // View All Attendance
    public ArrayList<Attendance> getAllAttendance() {
        return attendanceRecords;
    }

    // Search Attendance by ID
    public Attendance searchAttendance(int id) {

        for (Attendance a : attendanceRecords) {
            if (a.getAttendanceId() == id) {
                return a;
            }
        }

        return null;
    }

    // Search Attendance by Student ID
    public ArrayList<Attendance> searchByStudentId(int studentId) {

        ArrayList<Attendance> result = new ArrayList<>();

        for (Attendance a : attendanceRecords) {
            if (a.getStudentId() == studentId) {
                result.add(a);
            }
        }

        return result;
    }

    // Update Attendance
    public boolean updateAttendance(int id, String courseCode,
            String date, String status) {

        Attendance a = searchAttendance(id);

        if (a != null) {

            a.setCourseCode(courseCode);
            a.setDate(date);
            a.setStatus(status);

            saveAttendance();

            return true;
        }

        return false;
    }

    // Delete Attendance
    public boolean deleteAttendance(int id) {

        Attendance a = searchAttendance(id);

        if (a != null) {

            attendanceRecords.remove(a);
            saveAttendance();

            return true;
        }

        return false;
    }

    // Save Attendance to File
    private void saveAttendance() {

        ArrayList<String> data = new ArrayList<>();

        for (Attendance a : attendanceRecords) {

            data.add(
                    a.getAttendanceId() + "|"
                    + a.getStudentId() + "|"
                    + a.getCourseCode() + "|"
                    + a.getDate() + "|"
                    + a.getStatus()
            );
        }

        FileManager.saveData(fileName, data);
    }

    // Load Attendance from File
    private void loadAttendance() {

        ArrayList<String> data = FileManager.readData(fileName);

        for (String record : data) {

            String[] parts = record.split("\\|", -1);

            if (parts.length == 5) {

                try {

                    Attendance a = new Attendance(
                            Integer.parseInt(parts[0]),
                            Integer.parseInt(parts[1]),
                            parts[2],
                            parts[3],
                            parts[4]
                    );

                    attendanceRecords.add(a);

                } catch (NumberFormatException e) {

                    System.out.println(
                            "Invalid attendance record: " + record
                    );
                }
            }
        }
    }
}