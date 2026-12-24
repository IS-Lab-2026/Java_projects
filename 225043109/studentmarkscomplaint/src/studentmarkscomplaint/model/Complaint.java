package studentmarkscomplaint.model;

public class Complaint {

    private int complaintId;
    private int studentId;
    private String courseModule;
    private double marksReceived;
    private double expectedMarks;
    private String description;
    private String status;

    public Complaint(int complaintId, int studentId,
                    String courseModule, double marksReceived,
                    double expectedMarks, String description) {

        this.complaintId = complaintId;
        this.studentId = studentId;
        this.courseModule = courseModule;
        this.marksReceived = marksReceived;
        this.expectedMarks = expectedMarks;
        this.description = description;
        this.status = "Pending";
    }

    public int getComplaintId() {
        return complaintId;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getCourseModule() {
        return courseModule;
    }

    public double getMarksReceived() {
        return marksReceived;
    }

    public double getExpectedMarks() {
        return expectedMarks;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}