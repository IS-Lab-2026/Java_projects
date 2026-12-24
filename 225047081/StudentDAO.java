
package gui_is;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // Register a new student
    public boolean addStudent(
            String registrationNumber,
            String fullName,
            String course) {

        String sql = "INSERT INTO students "
                + "(registration_number, full_name, course) "
                + "VALUES (?, ?, ?)";

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement pst =
                     conn.prepareStatement(sql)) {

            pst.setString(1, registrationNumber);
            pst.setString(2, fullName);
            pst.setString(3, course);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {

            System.out.println("Student registration failed: "
                    + e.getMessage());

            return false;
        }
    }

    // Retrieve all registered students
    public List<Object[]> getAllStudents() {

        List<Object[]> students = new ArrayList<>();

        String sql = "SELECT student_id, registration_number, "
                + "full_name, course FROM students "
                + "ORDER BY student_id";

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement pst =
                     conn.prepareStatement(sql);

             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                students.add(new Object[]{
                    rs.getInt("student_id"),
                    rs.getString("registration_number"),
                    rs.getString("full_name"),
                    rs.getString("course")
                });
            }

        } catch (SQLException e) {

            System.out.println("Loading students failed: "
                    + e.getMessage());
        }

        return students;
    }

    // Search students by registration number or name
    public List<Object[]> searchStudents(String keyword) {

        List<Object[]> students = new ArrayList<>();

        String sql = "SELECT student_id, registration_number, "
                + "full_name, course FROM students "
                + "WHERE registration_number LIKE ? "
                + "OR full_name LIKE ?";

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement pst =
                     conn.prepareStatement(sql)) {

            pst.setString(1, "%" + keyword + "%");
            pst.setString(2, "%" + keyword + "%");

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    students.add(new Object[]{
                        rs.getInt("student_id"),
                        rs.getString("registration_number"),
                        rs.getString("full_name"),
                        rs.getString("course")
                    });
                }
            }

        } catch (SQLException e) {

            System.out.println("Student search failed: "
                    + e.getMessage());
        }

        return students;
    }
}
