
public class AttendanceRecord {

    private String studentName;
    private String studentEmail;
    private String registeredAt;

    public AttendanceRecord(
            String studentName,
            String studentEmail,
            String registeredAt) {

        this.studentName = studentName;
        this.studentEmail = studentEmail;
        this.registeredAt = registeredAt;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public String getRegisteredAt() {
        return registeredAt;
    }
}
