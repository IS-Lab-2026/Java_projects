package com.mycompany.mudiclinic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {
    public String authenticate(String username, String plainPassword, String selectedRole) {
        String sql = "SELECT role, password FROM users WHERE username = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String dbRole = rs.getString("role");
                String dbPasswordHash = rs.getString("password");
                
                if (!dbRole.equals(selectedRole)) {
                    return "ROLE_MISMATCH"; 
                }
                
                String inputHash = PasswordUtil.hashPassword(plainPassword);
                if (dbPasswordHash.equals(inputHash)) {
                    return "SUCCESS";
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR";
        }
        return "INVALID_CREDENTIALS"; 
    }
        public int getDoctorId(String username) {
        String sql = "SELECT doctor_id FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("doctor_id");
        } catch (Exception e) { e.printStackTrace(); }
        return -1;
    }

    public String getDoctorName(int doctorId) {
        String sql = "SELECT full_name FROM doctors WHERE doctor_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, doctorId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getString("full_name");
        } catch (Exception e) { e.printStackTrace(); }
        return "Doctor";
    }
}