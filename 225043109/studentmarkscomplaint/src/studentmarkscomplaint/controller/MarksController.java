
package studentmarkscomplaint.controller;

import studentmarkscomplaint.model.Mark;
import studentmarkscomplaint.model.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MarksController {

    public List<Mark> getMarksByStudent(int studentId) {

        List<Mark> marks = new ArrayList<>();

        String sql = "SELECT * FROM marks WHERE student_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, studentId);

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Mark mark = new Mark(
                            rs.getInt("mark_id"),
                            rs.getInt("student_id"),
                            rs.getString("course_module"),
                            rs.getDouble("marks_obtained"),
                            rs.getString("academic_year"),
                            rs.getString("semester")
                    );

                    marks.add(mark);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return marks;
    }
}
