package attendance.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class LectureSession implements Serializable {
    private static final long serialVersionUID = 1L;

    // Possible statuses for attendance
    public enum Status {
        PRESENT, LATE, EXCUSED, ABSENT
    }

    private String sessionId;
    private String courseCode;
    private LocalDate date;
    private String topic;
    private String room;
    private Map<String, Status> attendance;

    public LectureSession(String sessionId, String courseCode, LocalDate date, String topic, String room) {
        this.sessionId = sessionId;
        this.courseCode = courseCode;
        this.date = date;
        this.topic = topic;
        this.room = room;
        this.attendance = new HashMap<>();
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getTopic() {
        return topic;
    }

    public String getRoom() {
        return room;
    }

    public Map<String, Status> getAttendance() {
        return attendance;
    }

    // Mark a student present, late, etc.
    public void markAttendance(String regNo, Status status) {
        attendance.put(regNo, status);
    }

    // Check if the student was already marked
    public boolean isAlreadyMarked(String regNo) {
        return attendance.containsKey(regNo);
    }

    public Status getStatus(String regNo) {
        return attendance.get(regNo);
    }

    @Override
    public String toString() {
        return date + " | " + topic + " (" + room + ")";
    }
}