package attendance.model;

import java.io.Serializable;

public class Student implements Serializable {
    private static final long serialVersionUID = 1L;

    private String regNo;
    private String name;
    private String department;

    public Student(String regNo, String name, String department) {
        this.regNo = regNo;
        this.name = name;
        this.department = department;
    }

    public String getRegNo() {
        return regNo;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String toString() {
        return regNo + " - " + name;
    }
}