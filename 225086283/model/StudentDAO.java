
package com.studentclearance.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public boolean saveStudent(Student student) {

        String sql = "INSERT INTO students "
                + "(registration_number, first_name, last_name, email) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {

                pst.setString(1, student.getRegNumber());
                pst.setString(2, student.getFirstName());
                pst.setString(3, student.getLastName());
                pst.setString(4, student.getEmail());

                return pst.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error saving student:");
            e.printStackTrace();
            return false;
        }
    }

    public List<Student> getAllStudents() {

        List<Student> students = new ArrayList<>();

        String sql = "SELECT registration_number, first_name, "
                + "last_name, email FROM students";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return students;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Student student = new Student(
                            rs.getString("registration_number"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("email")
                    );

                    students.add(student);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving students:");
            e.printStackTrace();
        }

        return students;
    }
}
