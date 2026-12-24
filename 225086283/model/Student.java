package com.studentclearance.model;

public class Student {

    private String regNumber;
    private String firstName;
    private String lastName;
    private String email;

    public Student(String regNumber, String firstName,
                   String lastName, String email) {
        this.regNumber = regNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public String getRegNumber() {
        return regNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }
}