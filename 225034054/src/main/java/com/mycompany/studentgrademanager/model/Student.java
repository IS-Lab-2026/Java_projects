package com.mycompany.studentgrademanager.model;

public class Student {
    private String regNo;
    private String fullName;
    private int userId;

    public Student() {
    }

    public Student(String regNo, String fullName, int userId) {
        this.regNo = regNo;
        this.fullName = fullName;
        this.userId = userId;
    }

    public String getRegNo() {
        return regNo;
    }

    public void setRegNo(String regNo) {
        this.regNo = regNo;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}