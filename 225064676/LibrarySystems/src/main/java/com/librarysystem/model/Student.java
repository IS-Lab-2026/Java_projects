
package com.librarysystem.model;

public class Student {

    private String studentid;
    private String firstname;
    private String lastname;
    private String department;

    // Constructor
    public Student(String studentid, String firstname,
            String lastname, String department) {

        this.studentid = studentid;
        this.firstname = firstname;
        this.lastname = lastname;
        this.department = department;
    }

    // Getters
    public String getStudentid() {
        return studentid;
    }

    public String getFirstname() {
        return firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public String getDepartment() {
        return department;
    }

    // Setters
    public void setStudentid(String studentid) {
        this.studentid = studentid;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public void setDepartment(String department) {
        this.department = department;
    }
}
