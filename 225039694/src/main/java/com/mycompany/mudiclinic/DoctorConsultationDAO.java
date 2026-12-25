package com.mycompany.mudiclinic;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorConsultationDAO {

    // Get only appointments assigned to this doctor
    public List<Object[]> getMyAppointments(int doctorId) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT a.appointment_id, p.full_name, a.appointment_date, a.appointment_time, a.reason, a.status " +
                     "FROM appointments a JOIN patients p ON a.patient_id = p.patient_id " +
                     "WHERE a.doctor_id = ? ORDER BY a.appointment_date DESC, a.appointment_time ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, doctorId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("appointment_id"),
                    rs.getString("full_name"),
                    rs.getDate("appointment_date"),
                    rs.getTime("appointment_time"),
                    rs.getString("reason"),
                    rs.getString("status")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // Get patient's past medical records
    public List<Object[]> getPatientHistory(int patientId) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT visit_date, diagnosis, treatment, outcome FROM medical_records WHERE patient_id = ? ORDER BY visit_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, patientId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getDate("visit_date"),
                    rs.getString("diagnosis"),
                    rs.getString("treatment"),
                    rs.getString("outcome")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // Get patient_id and doctor_id from appointment_id
    public int[] getAppointmentDetails(int appointmentId) {
        String sql = "SELECT patient_id, doctor_id FROM appointments WHERE appointment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, appointmentId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new int[]{ rs.getInt("patient_id"), rs.getInt("doctor_id") };
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // Save consultation record and update appointment status
    public boolean saveConsultation(int patientId, int doctorId, int appointmentId,
                                    String diagnosis, String treatment, String notes, String outcome) {
        String insertSQL = "INSERT INTO medical_records (patient_id, doctor_id, appointment_id, visit_date, diagnosis, treatment, notes, outcome) " +
                           "VALUES (?, ?, ?, CURDATE(), ?, ?, ?, ?)";
        String updateSQL = "UPDATE appointments SET status = ? WHERE appointment_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement insertStmt = conn.prepareStatement(insertSQL);
             PreparedStatement updateStmt = conn.prepareStatement(updateSQL)) {

            insertStmt.setInt(1, patientId);
            insertStmt.setInt(2, doctorId);
            insertStmt.setInt(3, appointmentId);
            insertStmt.setString(4, diagnosis);
            insertStmt.setString(5, treatment);
            insertStmt.setString(6, notes);
            insertStmt.setString(7, outcome);
            insertStmt.executeUpdate();

            String apptStatus = outcome.equals("TREATED") ? "COMPLETED"
                              : outcome.equals("REFERRED") ? "REFERRED"
                              : outcome.equals("NO_SHOW") ? "NO_SHOW"
                              : "FOLLOW_UP";

            updateStmt.setString(1, apptStatus);
            updateStmt.setInt(2, appointmentId);
            updateStmt.executeUpdate();

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
