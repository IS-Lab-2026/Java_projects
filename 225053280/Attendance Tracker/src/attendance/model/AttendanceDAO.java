package attendance.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AttendanceDAO {

    public boolean markAttendance(String regNo, String courseCode, String status) {

        try {

            Connection con = DBConnection.getConnection();

            String sql =
                    "INSERT INTO attendance(reg_no, course_code, attendance_date, status) "
                    + "VALUES(?, ?, ?, ?)";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, regNo);
            pst.setString(2, courseCode);
            pst.setDate(3, java.sql.Date.valueOf(java.time.LocalDate.now()));
            pst.setString(4, status);

            pst.executeUpdate();

            return true;

        } catch (Exception e) {

            e.printStackTrace();

            javax.swing.JOptionPane.showMessageDialog(null, e.toString());

            return false;
        }
    }

    public String getAllAttendance() {

        StringBuilder list = new StringBuilder();

        try {

            Connection con = DBConnection.getConnection();

            String sql =
                    "SELECT a.attendance_date, a.course_code, s.name, a.status "
                    + "FROM attendance a "
                    + "JOIN students s ON a.reg_no = s.reg_no "
                    + "ORDER BY a.attendance_date, a.course_code, s.name";

            PreparedStatement pst = con.prepareStatement(sql);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {

                list.append(rs.getString("attendance_date"))
                        .append(" | ")
                        .append(rs.getString("course_code"))
                        .append(" | ")
                        .append(rs.getString("name"))
                        .append(" - ")
                        .append(rs.getString("status"))
                        .append("\n");
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return list.toString();
    }
        public String getReport(String courseCode, boolean showEligibility) {

        StringBuilder report = new StringBuilder();

        try {

            Connection con = DBConnection.getConnection();

            String sql =
                    "SELECT s.name, "
                    + "COALESCE(AVG(a.status IN ('PRESENT','LATE')) * 100, 0) AS percentage "
                    + "FROM enrollments e "
                    + "JOIN students s ON e.reg_no = s.reg_no "
                    + "LEFT JOIN attendance a ON a.reg_no = e.reg_no "
                    + "AND a.course_code = e.course_code "
                    + "WHERE e.course_code = ? "
                    + "GROUP BY s.reg_no, s.name";

            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, courseCode);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {

                double percentage = rs.getDouble("percentage");

                report.append(rs.getString("name"))
                        .append(" - ")
                        .append(String.format("%.2f", percentage))
                        .append("%");

                if (showEligibility) {
                    report.append(percentage >= 75 ? " - ELIGIBLE" : " - NOT ELIGIBLE");
                }

                report.append("\n");
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return report.toString();
    }
}