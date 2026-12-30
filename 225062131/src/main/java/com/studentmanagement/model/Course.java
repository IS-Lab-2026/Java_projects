/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.model;

/**
 *
 * @author maria
 */
public class Course {
    private int courseId;
    private String courseName;
    private String courseCode;
    private int credits;
    private String department;

    public Course(int courseId, String courseName,
                  String courseCode, int credits,
                  String department) {

        this.courseId = courseId;
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.credits = credits;
        this.department = department;
    }

    // Getters
    public int getCourseId() {
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public int getCredits() {
        return credits;
    }

    public String getDepartment() {
        return department;
    }

    // Setters
    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String toString() {

        return "\nCourse ID: " + courseId
                + "\nCourse Name: " + courseName
                + "\nCourse Code: " + courseCode
                + "\nCredits: " + credits
                + "\nDepartment: " + department;
    }
}
