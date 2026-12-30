/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.model;

/**
 *
 * @author maria
 */
public class AcademicRecord {
private int recordId;
    private int studentId;
    private String courseCode;
    private double marks;
    private String grade;
    private String semester;

    public AcademicRecord(int recordId, int studentId,
                          String courseCode, double marks,
                          String grade, String semester) {

        this.recordId = recordId;
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.marks = marks;
        this.grade = grade;
        this.semester = semester;
    }

    public int getRecordId() {
        return recordId;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public double getMarks() {
        return marks;
    }

    public String getGrade() {
        return grade;
    }

    public String getSemester() {
        return semester;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    @Override
    public String toString() {
        return "Record ID: " + recordId
                + "\nStudent ID: " + studentId
                + "\nCourse Code: " + courseCode
                + "\nMarks: " + marks
                + "\nGrade: " + grade
                + "\nSemester: " + semester;
    }    
}
