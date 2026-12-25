package studentmarkscomplaint.model;

public class Mark {

    private int markId;
    private int studentId;
    private String courseModule;
    private double marksObtained;
    private String academicYear;
    private String semester;

    public Mark(int markId, int studentId,
                String courseModule, double marksObtained,
                String academicYear, String semester) {

        this.markId = markId;
        this.studentId = studentId;
        this.courseModule = courseModule;
        this.marksObtained = marksObtained;
        this.academicYear = academicYear;
        this.semester = semester;
    }

    public int getMarkId() {
        return markId;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getCourseModule() {
        return courseModule;
    }

    public double getMarksObtained() {
        return marksObtained;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public String getSemester() {
        return semester;
    }
}