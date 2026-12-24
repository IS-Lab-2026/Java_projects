package com.marketdecision.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.marketdecision.model.UserAccount;
import com.marketdecision.model.Zone;
import com.marketdecision.service.PasswordHasher;

public class UserRepository {

    public List<Zone> findAllZones() throws SQLException {
        String sql = "SELECT id, name, district, lat, lng FROM zones ORDER BY name";
        List<Zone> zones = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                zones.add(new Zone(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("district"),
                        rs.getDouble("lat"),
                        rs.getDouble("lng")
                ));
            }
        }
        return zones;
    }

    public UserAccount authenticate(String email, String plainPassword) throws SQLException {
        String sql = """
                SELECT id, full_name, email, password_hash, salt, role, zone_id, lat, lng
                FROM users
                WHERE LOWER(email) = LOWER(?)
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String storedHash = rs.getString("password_hash");
                String salt = rs.getString("salt");
                if (!PasswordHasher.verify(plainPassword, salt, storedHash)) {
                    return null;
                }
                return mapUser(rs);
            }
        }
    }

    public UserAccount register(
            String fullName,
            String email,
            String plainPassword,
            String role,
            Zone zone
    ) throws SQLException {
        String id = "USR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash(plainPassword, salt);

        String sql = """
                INSERT INTO users (id, full_name, email, password_hash, salt, role, zone_id, lat, lng)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, fullName.trim());
            ps.setString(3, email.trim());
            ps.setString(4, hash);
            ps.setString(5, salt);
            ps.setString(6, role);
            ps.setString(7, zone != null ? zone.id() : null);
            if (zone != null) {
                ps.setDouble(8, zone.lat());
                ps.setDouble(9, zone.lng());
            } else {
                ps.setObject(8, null);
                ps.setObject(9, null);
            }
            ps.executeUpdate();
        }
        return new UserAccount(
                id,
                fullName.trim(),
                email.trim(),
                role,
                zone != null ? zone.id() : null,
                zone != null ? zone.lat() : null,
                zone != null ? zone.lng() : null
        );
    }

    private UserAccount mapUser(ResultSet rs) throws SQLException {
        double latVal = rs.getDouble("lat");
        Double lat = rs.wasNull() ? null : latVal;
        double lngVal = rs.getDouble("lng");
        Double lng = rs.wasNull() ? null : lngVal;
        return new UserAccount(
                rs.getString("id"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("role"),
                rs.getString("zone_id"),
                lat,
                lng
        );
    }
}