
package studentmarkscomplaint.controller;

import studentmarkscomplaint.model.Student;
import studentmarkscomplaint.model.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StudentController {

    public boolean registerStudent(Student student) {

        String sql = "INSERT INTO students "
                + "(student_id, student_name, username, password, course) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, student.getStudentId());
            pst.setString(2, student.getStudentName());
            pst.setString(3, student.getUsername());
            pst.setString(4, student.getPassword());
            pst.setString(5, student.getCourse());

            pst.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Student authenticateStudent(String username, String password) {

        String sql = "SELECT * FROM students "
                + "WHERE username = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, username);
            pst.setString(2, password);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {

                return new Student(
                        rs.getInt("student_id"),
                        rs.getString("student_name"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("course")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
}
