package attendance.model;

import attendance.model.DBConnection;
import attendance.model.Course;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CourseDAO {

    public boolean addCourse(Course course) {

        try {

            Connection con =
                    DBConnection.getConnection();

            String sql =
                    "INSERT INTO courses(course_code, course_name) VALUES(?, ?)";

            PreparedStatement pst =
                    con.prepareStatement(sql);

            pst.setString(1, course.getCode());
            pst.setString(2, course.getName());

            pst.executeUpdate();

            return true;

        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }

    public boolean courseExists(String code) {

        try {

            Connection con =
                    DBConnection.getConnection();

            String sql =
                    "SELECT * FROM courses WHERE course_code = ?";

            PreparedStatement pst =
                    con.prepareStatement(sql);

            pst.setString(1, code);

            ResultSet rs =
                    pst.executeQuery();

            return rs.next();

        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }

    public String getAllCourses() {

        StringBuilder courses =
                new StringBuilder();

        try {

            Connection con =
                    DBConnection.getConnection();

            String sql =
                    "SELECT * FROM courses";

            PreparedStatement pst =
                    con.prepareStatement(sql);

            ResultSet rs =
                    pst.executeQuery();

            while (rs.next()) {

                courses.append(
                        rs.getString("course_code"))
                        .append(" - ")
                        .append(
                        rs.getString("course_name"))
                        .append("\n");
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return courses.toString();
    }
        public boolean deleteCourse(String code) {
        try {
            java.sql.Connection con = DBConnection.getConnection();
            String[] queries = {
                "DELETE FROM attendance WHERE course_code = ?",
                "DELETE FROM enrollments WHERE course_code = ?",
                "DELETE FROM courses WHERE course_code = ?"
            };
            int rows = 0;
            for (String sql : queries) {
                java.sql.PreparedStatement pst = con.prepareStatement(sql);
                pst.setString(1, code);
                rows = pst.executeUpdate();
            }
            return rows > 0;
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(null, e.toString());
            return false;
        }
    }
}