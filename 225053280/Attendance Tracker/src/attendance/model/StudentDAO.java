package attendance.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
public class StudentDAO {

    public boolean addStudent(Student student) {

        try {

            Connection con =
                    DBConnection.getConnection();

            String sql =
                    "INSERT INTO students "
                    + "(reg_no, name, department) "
                    + "VALUES (?, ?, ?)";

            PreparedStatement pst =
                    con.prepareStatement(sql);

            pst.setString(1,
                    student.getRegNo());

            pst.setString(2,
                    student.getName());

            pst.setString(3,
                    student.getDepartment());

            pst.executeUpdate();

            return true;

        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }
    public boolean studentExists(String regNo) {

    try {

        Connection con =
                DBConnection.getConnection();

        String sql =
                "SELECT * FROM students WHERE reg_no = ?";

        PreparedStatement pst =
                con.prepareStatement(sql);

        pst.setString(1, regNo);

        ResultSet rs =
                pst.executeQuery();

        return rs.next();

    } catch (Exception e) {

        e.printStackTrace();

        return false;
    }
}
    public String getAllStudents() {

    StringBuilder students = new StringBuilder();

    try {

        Connection con =
                DBConnection.getConnection();

        String sql =
                "SELECT * FROM students";

        PreparedStatement pst =
                con.prepareStatement(sql);

        ResultSet rs =
                pst.executeQuery();

        while (rs.next()) {

            students.append(
                    rs.getString("reg_no"))
                    .append(" - ")
                    .append(
                    rs.getString("name"))
                    .append("\n");
        }

    } catch (Exception e) {

        e.printStackTrace();
    }

    return students.toString();
}
        public boolean deleteStudent(String regNo) {
        try {
            java.sql.Connection con = DBConnection.getConnection();
            String[] queries = {
                "DELETE FROM attendance WHERE reg_no = ?",
                "DELETE FROM enrollments WHERE reg_no = ?",
                "DELETE FROM students WHERE reg_no = ?"
            };
            int rows = 0;
            for (String sql : queries) {
                java.sql.PreparedStatement pst = con.prepareStatement(sql);
                pst.setString(1, regNo);
                rows = pst.executeUpdate();
            }
            return rows > 0;
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(null, e.toString());
            return false;
        }
    }
}