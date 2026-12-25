package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    /**
     * Submits a new water problem report for a given user_id.
     */
    public boolean addReport(int userId, String problemType, String location, String description) {
        String sql = "INSERT INTO reports (user_id, problem_type, location, description) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, problemType);
            ps.setString(3, location);
            ps.setString(4, description);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Failed to add report: " + e.getMessage());
            return false;
        }
    }

    /**
     * Gets all reports (useful for an Admin dashboard JTable).
     * Each String[] contains: [report_id, username, problem_type, location, description, status, date_reported]
     */
    public List<String[]> getAllReports() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT r.report_id, u.username, r.problem_type, r.location, r.description, r.status, r.date_reported "
                   + "FROM reports r JOIN users u ON r.user_id = u.user_id "
                   + "ORDER BY r.date_reported DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new String[]{
                    String.valueOf(rs.getInt("report_id")),
                    rs.getString("username"),
                    rs.getString("problem_type"),
                    rs.getString("location"),
                    rs.getString("description"),
                    rs.getString("status"),
                    String.valueOf(rs.getTimestamp("date_reported"))
                });
            }

        } catch (SQLException e) {
            System.out.println("Failed to fetch reports: " + e.getMessage());
        }
        return list;
    }

    /**
     * Gets reports submitted by a specific user.
     */
    public List<String[]> getReportsByUser(int userId) {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT report_id, problem_type, location, description, status, date_reported "
                   + "FROM reports WHERE user_id = ? ORDER BY date_reported DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                        String.valueOf(rs.getInt("report_id")),
                        rs.getString("problem_type"),
                        rs.getString("location"),
                        rs.getString("description"),
                        rs.getString("status"),
                        String.valueOf(rs.getTimestamp("date_reported"))
                    });
                }
            }

        } catch (SQLException e) {
            System.out.println("Failed to fetch user reports: " + e.getMessage());
        }
        return list;
    }

    /**
     * Updates the status of a report (e.g., "Pending", "In Progress", "Resolved").
     */
    public boolean updateReportStatus(int reportId, String newStatus) {
        String sql = "UPDATE reports SET status = ? WHERE report_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setInt(2, reportId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Failed to update status: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a report by its ID.
     */
    public boolean deleteReport(int reportId) {
        String sql = "DELETE FROM reports WHERE report_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, reportId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Failed to delete report: " + e.getMessage());
            return false;
        }
    }
}
