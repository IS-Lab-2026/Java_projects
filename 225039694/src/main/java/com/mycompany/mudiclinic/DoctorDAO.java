package com.mycompany.mudiclinic;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {
    public List<Object[]> getAllDoctors() {
        List<Object[]> doctors = new ArrayList<>();
        String sql = "SELECT d.doctor_id, d.full_name, dep.name, d.phone " +
                     "FROM doctors d JOIN departments dep ON d.department_id = dep.department_id";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("doctor_id"),
                    rs.getString("full_name"),
                    rs.getString("name"),
                    rs.getString("phone")
                };
                doctors.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return doctors;
    }

    public List<Object[]> getDoctorAvailability(int doctorId) {
        List<Object[]> schedule = new ArrayList<>();
        String sql = "SELECT day_of_week, start_time, end_time FROM doctor_availability WHERE doctor_id = ? ORDER BY day_of_week";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, doctorId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("day_of_week"),
                    rs.getTime("start_time"),
                    rs.getTime("end_time")
                };
                schedule.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return schedule;
    }
}