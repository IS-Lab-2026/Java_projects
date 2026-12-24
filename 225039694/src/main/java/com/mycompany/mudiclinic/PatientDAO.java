package com.mycompany.mudiclinic;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {
    public List<Object[]> getAllPatients() {
        List<Object[]> patients = new ArrayList<>();
        String sql = "SELECT patient_id, full_name, gender, dob, phone, blood_group FROM patients ORDER BY patient_id DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("patient_id"),
                    rs.getString("full_name"),
                    rs.getString("gender"),
                    rs.getDate("dob"),
                    rs.getString("phone"),
                    rs.getString("blood_group")
                };
                patients.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return patients;
    }

    public boolean addPatient(String fullName, String gender, String dob, String phone, String bloodGroup, String address, String allergies) {
        String sql = "INSERT INTO patients (full_name, gender, dob, phone, blood_group, address, allergies) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, fullName);
            stmt.setString(2, gender);
            stmt.setString(3, dob);
            stmt.setString(4, phone);
            stmt.setString(5, bloodGroup);
            stmt.setString(6, address);
            stmt.setString(7, allergies);
            
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
        public boolean deletePatient(int patientId) {
        String sql = "DELETE FROM patients WHERE patient_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, patientId);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}