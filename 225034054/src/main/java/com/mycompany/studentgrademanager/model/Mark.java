package com.mycompany.studentgrademanager.model;

public class Mark {
    private int markId;
    private String regNo;
    private String moduleCode;
    private double assignment;
    private double cat;
    private double exam;
    private double total;
    private String grade;
    private String remark;

    public Mark() {
    }

    public Mark(int markId, String regNo, String moduleCode, double assignment,
                double cat, double exam, double total, String grade, String remark) {
        this.markId = markId;
        this.regNo = regNo;
        this.moduleCode = moduleCode;
        this.assignment = assignment;
        this.cat = cat;
        this.exam = exam;
        this.total = total;
        this.grade = grade;
        this.remark = remark;
    }

    public int getMarkId() {
        return markId;
    }

    public void setMarkId(int markId) {
        this.markId = markId;
    }

    public String getRegNo() {
        return regNo;
    }

    public void setRegNo(String regNo) {
        this.regNo = regNo;
    }

    public String getModuleCode() {
        return moduleCode;
    }

    public void setModuleCode(String moduleCode) {
        this.moduleCode = moduleCode;
    }

    public double getAssignment() {
        return assignment;
    }

    public void setAssignment(double assignment) {
        this.assignment = assignment;
    }

    public double getCat() {
        return cat;
    }

    public void setCat(double cat) {
        this.cat = cat;
    }

    public double getExam() {
        return exam;
    }

    public void setExam(double exam) {
        this.exam = exam;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}