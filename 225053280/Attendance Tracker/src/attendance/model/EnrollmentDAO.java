package attendance.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class EnrollmentDAO {

    public boolean enrollStudent(String regNo, String courseCode) {

        try {

            Connection con = DBConnection.getConnection();

            String sql =
                    "INSERT INTO enrollments(reg_no, course_code) VALUES(?, ?)";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, regNo);
            pst.setString(2, courseCode);

            pst.executeUpdate();

            return true;

        } catch (Exception e) {

            e.printStackTrace();

            javax.swing.JOptionPane.showMessageDialog(null, e.toString());

            return false;
        }
    }

    public boolean isEnrolled(String regNo, String courseCode) {

        try {

            Connection con = DBConnection.getConnection();

            String sql =
                    "SELECT * FROM enrollments WHERE reg_no = ? AND course_code = ?";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, regNo);
            pst.setString(2, courseCode);

            ResultSet rs = pst.executeQuery();

            return rs.next();

        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }
        public String getAllEnrollments() {

        StringBuilder list = new StringBuilder();

        try {

            Connection con = DBConnection.getConnection();

            String sql =
                    "SELECT e.course_code, c.course_name, s.name "
                    + "FROM enrollments e "
                    + "JOIN courses c ON e.course_code = c.course_code "
                    + "JOIN students s ON e.reg_no = s.reg_no "
                    + "ORDER BY e.course_code, s.name";

            PreparedStatement pst = con.prepareStatement(sql);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {

                list.append(rs.getString("course_code"))
                        .append(" - ")
                        .append(rs.getString("course_name"))
                        .append(" : ")
                        .append(rs.getString("name"))
                        .append("\n");
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return list.toString();
    }
}