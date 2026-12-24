package com.mycompany.mudiclinic;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {
    public int getTotalPatients() {
        return getCount("SELECT COUNT(*) FROM patients");
    }

    public int getTotalDoctors() {
        return getCount("SELECT COUNT(*) FROM doctors");
    }

    public int getTotalAppointments() {
        return getCount("SELECT COUNT(*) FROM appointments");
    }

    public int getCompletedAppointments() {
        return getCount("SELECT COUNT(*) FROM appointments WHERE status = 'COMPLETED'");
    }

    public int getTodayAppointments() {
        String sql = "SELECT COUNT(*) FROM appointments WHERE appointment_date = CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    public List<Object[]> getTodayAppointmentsList() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT p.full_name, d.full_name, a.appointment_time, a.status " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.patient_id " +
                     "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                     "WHERE a.appointment_date = CURDATE() " +
                     "ORDER BY a.appointment_time ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString(1),
                    rs.getString(2),
                    rs.getTime("appointment_time"),
                    rs.getString("status")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // Doctor Workload: how many appointments each doctor has
    public List<Object[]> getDoctorWorkload() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT d.full_name, COUNT(a.appointment_id) AS total " +
                     "FROM doctors d LEFT JOIN appointments a ON d.doctor_id = a.doctor_id " +
                     "GROUP BY d.doctor_id, d.full_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("full_name"),
                    rs.getInt("total")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    private int getCount(String sql) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }
}