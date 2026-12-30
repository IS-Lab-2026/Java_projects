/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.model;

/**
 *
 * @author maria
 */
public class Attendance {
  private int attendanceId;
    private int studentId;
    private String courseCode;
    private String date;
    private String status;

    public Attendance(int attendanceId, int studentId,
                      String courseCode, String date, String status) {

        this.attendanceId = attendanceId;
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.date = date;
        this.status = status;
    }

    public int getAttendanceId() {
        return attendanceId;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Attendance ID: " + attendanceId
                + "\nStudent ID: " + studentId
                + "\nCourse Code: " + courseCode
                + "\nDate: " + date
                + "\nStatus: " + status;
    }  
}
