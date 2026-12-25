package com.mycompany.mudiclinic;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    // Fetch all appointments with patient & doctor names
    public List<Object[]> getAllAppointments() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT a.appointment_id, p.full_name, d.full_name, dep.name, " +
                     "a.appointment_date, a.appointment_time, a.status " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.patient_id " +
                     "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                     "JOIN departments dep ON a.department_id = dep.department_id " +
                     "ORDER BY a.appointment_date DESC, a.appointment_time ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("appointment_id"),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getString(4),
                    rs.getDate("appointment_date"),
                    rs.getTime("appointment_time"),
                    rs.getString("status")
                };
                list.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Suggest doctor based on department
    public int suggestDoctorByDepartment(int departmentId) {
        String sql = "SELECT doctor_id FROM doctors WHERE department_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, departmentId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("doctor_id");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    // Check if doctor works on a given day (1=Mon ... 7=Sun)
    public boolean isDoctorWorkingOnDay(int doctorId, int dayOfWeek) {
        String sql = "SELECT 1 FROM doctor_availability WHERE doctor_id = ? AND day_of_week = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, doctorId);
            stmt.setInt(2, dayOfWeek);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get doctor's start/end time for a day
    public String[] getDoctorHours(int doctorId, int dayOfWeek) {
        String sql = "SELECT start_time, end_time FROM doctor_availability WHERE doctor_id = ? AND day_of_week = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, doctorId);
            stmt.setInt(2, dayOfWeek);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new String[]{
                    rs.getTime("start_time").toString().substring(0, 5),
                    rs.getTime("end_time").toString().substring(0, 5)
                };
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Get already booked times for a doctor on a date
    public List<String> getBookedTimes(int doctorId, String date) {
        List<String> booked = new ArrayList<>();
        String sql = "SELECT appointment_time FROM appointments WHERE doctor_id = ? AND appointment_date = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, doctorId);
            stmt.setString(2, date);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                booked.add(rs.getTime("appointment_time").toString().substring(0, 5));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return booked;
    }

    // Book appointment — returns message
    public String bookAppointment(int patientId, int doctorId, int departmentId, String date, String time, String reason) {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, department_id, appointment_date, appointment_time, reason, status, created_by) " +
                     "VALUES (?, ?, ?, ?, ?, ?, 'CONFIRMED', 1)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, patientId);
            stmt.setInt(2, doctorId);
            stmt.setInt(3, departmentId);
            stmt.setString(4, date);
            stmt.setString(5, time);
            stmt.setString(6, reason);
            stmt.executeUpdate();
            return "SUCCESS";
        } catch (SQLIntegrityConstraintViolationException dup) {
            return "DOUBLE_BOOKING";
        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR: " + e.getMessage();
        }
    }
}