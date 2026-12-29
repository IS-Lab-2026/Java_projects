package attendance.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Course implements Serializable {
    private static final long serialVersionUID = 1L;

    private String code;
    private String name;
    private List<String> enrolledRegNos;

    public Course(String code, String name) {
        this.code = code;
        this.name = name;
        this.enrolledRegNos = new ArrayList<>();
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public List<String> getEnrolledRegNos() {
        return enrolledRegNos;
    }

    public void enrollStudent(String regNo) {
        if (!enrolledRegNos.contains(regNo)) {
            enrolledRegNos.add(regNo);
        }
    }

    public boolean isEnrolled(String regNo) {
        return enrolledRegNos.contains(regNo);
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}