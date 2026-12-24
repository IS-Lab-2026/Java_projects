package com.librarysystem.dao;

import com.librarysystem.database.DBconnection;
import com.librarysystem.model.Student;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class StudentDAO {
   public boolean addStudent(Student student) {

    String sql = "INSERT INTO students "
            + "(student_id, first_name, last_name, department) "
            + "VALUES (?, ?, ?, ?)";

    try (Connection con = DBconnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, student.getStudentid());
        pst.setString(2, student.getFirstname());
        pst.setString(3, student.getLastname());
        pst.setString(4, student.getDepartment());

        pst.executeUpdate();

        return true;

    } catch (SQLException e) {
        System.out.println("Error adding student: " + e.getMessage());
        return false;
    }
}
   public ArrayList<Student> getAllStudents() {

    ArrayList<Student> students = new ArrayList<>();

    String sql = "SELECT * FROM students WHERE status = 'Active'";

    try (Connection con = DBconnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql);
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {

            Student student = new Student(
                    rs.getString("student_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("department")
            );

            students.add(student);
        }

    } catch (SQLException e) {
        System.out.println("Error displaying students: " + e.getMessage());
    }

    return students;
}
   public boolean updateStudent(Student student) {

    String sql = "UPDATE students SET first_name = ?, "
            + "last_name = ?, department = ? WHERE student_id = ?";

    try (Connection con = DBconnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, student.getFirstname());
        pst.setString(2, student.getLastname());
        pst.setString(3, student.getDepartment());
        pst.setString(4, student.getStudentid());

        int rows = pst.executeUpdate();

        return rows > 0;

    } catch (SQLException e) {
        System.out.println("Error updating student: " + e.getMessage());
        return false;
    }
}
   public boolean deleteStudent(String studentid) {

    String sql = "UPDATE students SET status = 'Inactive' "
            + "WHERE student_id = ? AND status = 'Active'";

    try (Connection con = DBconnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, studentid);

        int rows = pst.executeUpdate();

        return rows > 0;

    } catch (SQLException e) {
        System.out.println("Error archiving student: " + e.getMessage());
        return false;
    }
}
}