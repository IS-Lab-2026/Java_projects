package studentmarkscomplaint.model;

public class Student {

    private int studentId;
    private String studentName;
    private String username;
    private String password;
    private String course;

    public Student(int studentId, String studentName,
                   String username, String password, String course) {

        this.studentId = studentId;
        this.studentName = studentName;
        this.username = username;
        this.password = password;
        this.course = course;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getCourse() {
        return course;
    }
}