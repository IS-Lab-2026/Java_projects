
package com.studentclearance.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClearanceDAO {

    // SAVE CLEARANCE
    public boolean saveClearance(Clearance clearance) {

        String requestSQL =
                "INSERT INTO clearance_requests " +
                "(student_id, request_date, status) " +
                "VALUES (?, CURRENT_DATE, 'Pending')";

        String recordSQL =
                "INSERT INTO clearance_records " +
                "(request_id, department_id, decision, remarks) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                return false;
            }

            conn.setAutoCommit(false);

            try {
                int requestId;

                // Insert clearance request
                try (PreparedStatement requestStmt =
                        conn.prepareStatement(
                                requestSQL,
                                Statement.RETURN_GENERATED_KEYS)) {

                    requestStmt.setInt(1, clearance.getStudentId());
                    requestStmt.executeUpdate();

                    try (ResultSet keys =
                            requestStmt.getGeneratedKeys()) {

                        if (!keys.next()) {
                            conn.rollback();
                            return false;
                        }

                        requestId = keys.getInt(1);
                    }
                }

                // Insert clearance record
                try (PreparedStatement recordStmt =
                        conn.prepareStatement(recordSQL)) {

                    recordStmt.setInt(1, requestId);
                    recordStmt.setInt(
                            2, clearance.getDepartmentId());
                    recordStmt.setString(
                            3, clearance.getDecision());
                    recordStmt.setString(
                            4, clearance.getRemarks());

                    recordStmt.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Clearance saving error:");
            e.printStackTrace();
            return false;
        }
    }

    // VIEW ALL CLEARANCE RECORDS
    public List<String[]> getAllClearanceRecords()
            throws SQLException {

        List<String[]> records = new ArrayList<>();

        String sql =
                "SELECT cr.record_id, " +
                "s.student_id, " +
                "s.first_name, " +
                "s.last_name, " +
                "d.department_name, " +
                "cr.decision, " +
                "cr.remarks, " +
                "cq.request_date " +
                "FROM clearance_records cr " +
                "JOIN clearance_requests cq " +
                "ON cr.request_id = cq.request_id " +
                "JOIN students s " +
                "ON cq.student_id = s.student_id " +
                "JOIN departments d " +
                "ON cr.department_id = d.department_id " +
                "ORDER BY cr.record_id DESC";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException(
                        "Could not connect to the database.");
            }

            try (PreparedStatement stmt =
                    conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    records.add(new String[]{
                        String.valueOf(rs.getInt("record_id")),
                        String.valueOf(rs.getInt("student_id")),
                        rs.getString("first_name") + " " +
                        rs.getString("last_name"),
                        rs.getString("department_name"),
                        rs.getString("decision"),
                        rs.getString("remarks"),
                        String.valueOf(
                                rs.getDate("request_date"))
                    });
                }
            }
        }

        return records;
    }
}
