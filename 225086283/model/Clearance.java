
package com.studentclearance.model;

public class Clearance {

    private int studentId;
    private int departmentId;
    private String decision;
    private String remarks;

    public Clearance(int studentId, int departmentId,
                     String decision, String remarks) {
        this.studentId = studentId;
        this.departmentId = departmentId;
        this.decision = decision;
        this.remarks = remarks;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public String getDecision() {
        return decision;
    }

    public String getRemarks() {
        return remarks;
    }
}
