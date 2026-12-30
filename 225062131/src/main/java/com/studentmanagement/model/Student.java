/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.studentmanagement.model;

/**
 *
 * @author maria
 */
public class Student {
    private int studentId;
    private String firstName;
    private String lastName;
    private String gender;
    private String email;
    private String phone;
    private String department;

    // Constructor
    public Student(int studentId, String firstName,
                   String lastName, String gender,
                   String email, String phone,
                   String department) {

        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.gender = gender;
        this.email = email;
        this.phone = phone;
        this.department = department;
    }

    // Getters
    public int getStudentId() {
        return studentId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getGender() {
        return gender;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getDepartment() {
        return department;
    }

    // Setters
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    // Display student information
    @Override
    public String toString() {
        return "Student ID: " + studentId +
               "\nFirst Name: " + firstName +
               "\nLast Name: " + lastName +
               "\nGender: " + gender +
               "\nEmail: " + email +
               "\nPhone: " + phone +
               "\nDepartment: " + department;
    }
    
}
