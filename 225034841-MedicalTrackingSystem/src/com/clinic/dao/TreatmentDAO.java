package com.clinic.dao;

import com.clinic.db.DBConnection;
import com.clinic.model.Treatment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TreatmentDAO {

    public boolean addTreatment(Treatment t) {
        String sql = "INSERT INTO treatments (visit_id, patient_id, medication_or_procedure, dosage, frequency, duration, instructions, cost, status, follow_up_date, recorded_by) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, t.getVisitId());
            ps.setInt(2, t.getPatientId());
            ps.setString(3, t.getMedicationOrProcedure());
            ps.setString(4, t.getDosage());
            ps.setString(5, t.getFrequency());
            ps.setString(6, t.getDuration());
            ps.setString(7, t.getInstructions());
            ps.setDouble(8, t.getCost());
            ps.setString(9, t.getStatus());
            if (t.getFollowUpDate() != null) {
                ps.setDate(10, t.getFollowUpDate());
            } else {
                ps.setNull(10, Types.DATE);
            }
            ps.setInt(11, t.getRecordedBy());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding treatment: " + e.getMessage());
            return false;
        }
    }

    public boolean updateTreatmentStatus(int treatmentId, String newStatus) {
        String sql = "UPDATE treatments SET status = ? WHERE treatment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, treatmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating treatment status: " + e.getMessage());
            return false;
        }
    }

    public boolean updateTreatmentCost(int treatmentId, double cost) {
        String sql = "UPDATE treatments SET cost = ? WHERE treatment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, Math.max(0.0, cost));
            ps.setInt(2, treatmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating treatment cost: " + e.getMessage());
            return false;
        }
    }

    public List<Treatment> getTreatmentsByVisit(int visitId) {
        List<Treatment> list = new ArrayList<>();
        String sql = "SELECT t.*, u.full_name AS recorded_by_name "
                   + "FROM treatments t "
                   + "JOIN users u ON t.recorded_by = u.user_id "
                   + "WHERE t.visit_id = ? "
                   + "ORDER BY t.created_at ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, visitId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading visit treatments: " + e.getMessage());
        }
        return list;
    }

    public double getTreatmentTotalByVisit(int visitId) {
        String sql = "SELECT COALESCE(SUM(cost), 0) AS total FROM treatments WHERE visit_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, visitId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error summing treatment costs: " + e.getMessage());
        }
        return 0.0;
    }

    public List<Treatment> getTreatmentsByPatient(int patientId) {
        List<Treatment> list = new ArrayList<>();
        String sql = "SELECT t.*, u.full_name AS recorded_by_name "
                   + "FROM treatments t "
                   + "JOIN users u ON t.recorded_by = u.user_id "
                   + "WHERE t.patient_id = ? "
                   + "ORDER BY t.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading treatments: " + e.getMessage());
        }
        return list;
    }

    public List<Treatment> getUpcomingFollowUps() {
        List<Treatment> list = new ArrayList<>();
        String sql = "SELECT t.*, u.full_name AS recorded_by_name "
                   + "FROM treatments t "
                   + "JOIN users u ON t.recorded_by = u.user_id "
                   + "WHERE t.follow_up_date IS NOT NULL AND t.status <> 'Completed' "
                   + "ORDER BY t.follow_up_date ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error loading follow-ups: " + e.getMessage());
        }
        return list;
    }

    private Treatment mapRow(ResultSet rs) throws SQLException {
        Treatment t = new Treatment();
        t.setTreatmentId(rs.getInt("treatment_id"));
        t.setVisitId(rs.getInt("visit_id"));
        t.setPatientId(rs.getInt("patient_id"));
        t.setMedicationOrProcedure(rs.getString("medication_or_procedure"));
        t.setDosage(rs.getString("dosage"));
        t.setFrequency(rs.getString("frequency"));
        t.setDuration(rs.getString("duration"));
        t.setInstructions(rs.getString("instructions"));
        t.setCost(rs.getDouble("cost"));
        t.setStatus(rs.getString("status"));
        t.setFollowUpDate(rs.getDate("follow_up_date"));
        t.setRecordedBy(rs.getInt("recorded_by"));
        t.setRecordedByName(rs.getString("recorded_by_name"));
        t.setCreatedAt(rs.getTimestamp("created_at"));
        return t;
    }
}