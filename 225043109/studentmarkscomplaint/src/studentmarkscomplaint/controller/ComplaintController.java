
package studentmarkscomplaint.controller;

import studentmarkscomplaint.model.Complaint;
import studentmarkscomplaint.model.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ComplaintController {

    public boolean submitComplaint(Complaint complaint) {

        String sql = "INSERT INTO complaints "
                + "(student_id, course_module, marks_received, "
                + "expected_marks, complaint_description, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, complaint.getStudentId());
            pst.setString(2, complaint.getCourseModule());
            pst.setDouble(3, complaint.getMarksReceived());
            pst.setDouble(4, complaint.getExpectedMarks());
            pst.setString(5, complaint.getDescription());
            pst.setString(6, complaint.getStatus());

            pst.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Complaint> getComplaintsByStudent(int studentId) {

        List<Complaint> complaints = new ArrayList<>();

        String sql = "SELECT * FROM complaints WHERE student_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, studentId);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {

                Complaint complaint = new Complaint(
                        rs.getInt("complaint_id"),
                        rs.getInt("student_id"),
                        rs.getString("course_module"),
                        rs.getDouble("marks_received"),
                        rs.getDouble("expected_marks"),
                        rs.getString("complaint_description")
                );

                complaint.setStatus(rs.getString("status"));
                complaints.add(complaint);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return complaints;
    }

    // Administrator: view all complaints
    public List<Complaint> getAllComplaints() {

        List<Complaint> complaints = new ArrayList<>();

        String sql = "SELECT * FROM complaints ORDER BY complaint_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Complaint complaint = new Complaint(
                        rs.getInt("complaint_id"),
                        rs.getInt("student_id"),
                        rs.getString("course_module"),
                        rs.getDouble("marks_received"),
                        rs.getDouble("expected_marks"),
                        rs.getString("complaint_description")
                );

                complaint.setStatus(rs.getString("status"));
                complaints.add(complaint);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return complaints;
    }

    // Administrator: update complaint status
    public boolean updateComplaintStatus(int complaintId, String status) {

        String sql = "UPDATE complaints SET status = ? "
                + "WHERE complaint_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, status);
            pst.setInt(2, complaintId);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
