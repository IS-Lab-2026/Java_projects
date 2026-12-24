package com.clinic.dao;

import com.clinic.db.DBConnection;
import com.clinic.model.Visit;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VisitDAO {

    public int addVisit(Visit v) {
        String sql = "INSERT INTO visits (patient_id, doctor_id, symptoms, blood_pressure, temperature, weight_kg, diagnosis) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, v.getPatientId());
            ps.setInt(2, v.getDoctorId());
            ps.setString(3, v.getSymptoms());
            ps.setString(4, v.getBloodPressure());
            ps.setString(5, v.getTemperature());
            ps.setDouble(6, v.getWeightKg());
            ps.setString(7, v.getDiagnosis());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding visit: " + e.getMessage());
        }
        return -1;
    }

    public List<Visit> getVisitsByPatient(int patientId) {
        List<Visit> list = new ArrayList<>();
        String sql = "SELECT v.*, u.full_name AS doctor_name "
                   + "FROM visits v "
                   + "JOIN users u ON v.doctor_id = u.user_id "
                   + "WHERE v.patient_id = ? "
                   + "ORDER BY v.visit_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Visit v = new Visit();
                    v.setVisitId(rs.getInt("visit_id"));
                    v.setPatientId(rs.getInt("patient_id"));
                    v.setDoctorId(rs.getInt("doctor_id"));
                    v.setDoctorName(rs.getString("doctor_name"));
                    v.setVisitDate(rs.getTimestamp("visit_date"));
                    v.setSymptoms(rs.getString("symptoms"));
                    v.setBloodPressure(rs.getString("blood_pressure"));
                    v.setTemperature(rs.getString("temperature"));
                    v.setWeightKg(rs.getDouble("weight_kg"));
                    v.setDiagnosis(rs.getString("diagnosis"));
                    list.add(v);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading visits: " + e.getMessage());
        }
        return list;
    }
}