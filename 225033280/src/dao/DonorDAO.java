/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author Gueest
 */
import config.DatabaseConfig;
import model.Donor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class DonorDAO {
    public void insertDonor(Donor d) throws SQLException {
        String sql = "INSERT INTO donors(full_name, blood_group, phone, location, medical_notes) VALUES(?,?,?,?,?)";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getFullName());
            ps.setString(2, d.getBloodGroup());
            ps.setString(3, d.getPhone());
            ps.setString(4, d.getLocation());
            ps.setString(5, d.getMedicalNotes());
            ps.executeUpdate();
        }
    }

    public void recordScreening(int donorId, double weight, double hb, int sys, int dia,
                                boolean qPassed, String status, String reason) throws SQLException {
        String sql = """
            INSERT INTO screenings(donor_id, weight_kg, hemoglobin_g_dl, bp_systolic, bp_diastolic,
                                   questionnaire_passed, status, deferral_reason)
            VALUES(?,?,?,?,?,?,?,?)
            """;
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            ps.setDouble(2, weight);
            ps.setDouble(3, hb);
            ps.setInt(4, sys);
            ps.setInt(5, dia);
            ps.setBoolean(6, qPassed);
            ps.setString(7, status);
            ps.setString(8, reason);
            ps.executeUpdate();
        }
    }

    public Donor findById(int donorId) throws SQLException {
        String sql = "SELECT * FROM donors WHERE donor_id = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return mapDonor(rs);
            }
        }
    }

    public List<Donor> searchDonors(String bloodGroupFilter, String locationQuery, boolean activeOnly) throws SQLException {
        List<Donor> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder("SELECT * FROM donors WHERE 1=1");
        if (activeOnly) sb.append(" AND active = TRUE");
        if (bloodGroupFilter != null && !"ALL".equals(bloodGroupFilter)) sb.append(" AND blood_group = ?");
        if (locationQuery != null && !locationQuery.isBlank()) sb.append(" AND LOWER(location) LIKE ?");
        sb.append(" ORDER BY donor_id DESC");

        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sb.toString())) {
            int idx = 1;
            if (bloodGroupFilter != null && !"ALL".equals(bloodGroupFilter)) ps.setString(idx++, bloodGroupFilter);
            if (locationQuery != null && !locationQuery.isBlank()) ps.setString(idx++, "%" + locationQuery.trim().toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapDonor(rs));
            }
        }
        return list;
    }

    public void setActive(int donorId, boolean active) throws SQLException {
        String sql = "UPDATE donors SET active = ? WHERE donor_id = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, donorId);
            ps.executeUpdate();
        }
    }

    private Donor mapDonor(ResultSet rs) throws SQLException {
        Donor d = new Donor();
        d.setDonorId(rs.getInt("donor_id"));
        d.setFullName(rs.getString("full_name"));
        d.setBloodGroup(rs.getString("blood_group"));
        d.setPhone(rs.getString("phone"));
        d.setLocation(rs.getString("location"));
        d.setMedicalNotes(rs.getString("medical_notes"));
        d.setLastDonationDate(rs.getDate("last_donation_date"));
        d.setActive(rs.getBoolean("active"));
        return d;
    }
}
