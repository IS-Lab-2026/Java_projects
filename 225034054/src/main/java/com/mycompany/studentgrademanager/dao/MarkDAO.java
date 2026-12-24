package com.mycompany.studentgrademanager.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class MarkDAO {

    public static List<Object[]> getMarks(String regNo) {
        List<Object[]> marksList = new ArrayList<>();
        String sql = "SELECT reg_no, module_code, cat, exam, total, grade, remark FROM marks";
        if (regNo != null && !regNo.isEmpty()) sql += " WHERE reg_no = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (regNo != null && !regNo.isEmpty()) stmt.setString(1, regNo);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    marksList.add(new Object[]{
                        rs.getString("reg_no"), rs.getString("module_code"),
                        rs.getDouble("cat"), rs.getDouble("exam"),
                        rs.getDouble("total"), rs.getString("grade"), rs.getString("remark")
                    });
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return marksList;
    }

    public static String saveMark(int userId, String regNo, String moduleCode, double cat, double exam, double total, String grade, String remark) {
        try (Connection conn = DBConnection.getConnection()) {
            
            try (PreparedStatement checkStmt = conn.prepareStatement("SELECT * FROM enrollments WHERE reg_no = ? AND module_code = ?")) {
                checkStmt.setString(1, regNo);
                checkStmt.setString(2, moduleCode);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (!rs.next()) return "Error: Student is NOT enrolled in this module!";
                }
            }

            String oldValue = null;
            try (PreparedStatement checkOld = conn.prepareStatement("SELECT total FROM marks WHERE reg_no = ? AND module_code = ?")) {
                checkOld.setString(1, regNo);
                checkOld.setString(2, moduleCode);
                try (ResultSet rs = checkOld.executeQuery()) {
                    if (rs.next()) oldValue = String.valueOf(rs.getDouble("total"));
                }
            }

            String sql = "INSERT INTO marks (reg_no, module_code, cat, exam, total, grade, remark) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                         "ON DUPLICATE KEY UPDATE cat=?, exam=?, total=?, grade=?, remark=?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, regNo); stmt.setString(2, moduleCode);
                stmt.setDouble(3, cat); stmt.setDouble(4, exam);
                stmt.setDouble(5, total); stmt.setString(6, grade); stmt.setString(7, remark);
                stmt.setDouble(8, cat); stmt.setDouble(9, exam);
                stmt.setDouble(10, total); stmt.setString(11, grade); stmt.setString(12, remark);
                stmt.executeUpdate();
            }

            String auditSql = "INSERT INTO audit_log (user_id, action_type, target_reg_no, module_code, old_value, new_value) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement auditStmt = conn.prepareStatement(auditSql)) {
                auditStmt.setInt(1, userId);
                auditStmt.setString(2, oldValue == null ? "MARK_ENTRY" : "MARK_UPDATE");
                auditStmt.setString(3, regNo);
                auditStmt.setString(4, moduleCode);
                auditStmt.setString(5, oldValue);
                auditStmt.setString(6, String.valueOf(total));
                auditStmt.executeUpdate();
            }

            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace();
            return "Database Error: " + e.getMessage();
        }
    }
}