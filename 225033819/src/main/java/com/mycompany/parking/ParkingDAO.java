package com.mycompany.parking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ParkingDAO {

    public boolean isSlotOccupied(String slotNumber) throws SQLException {
        String sql = "SELECT COUNT(*) FROM parking_sessions WHERE UPPER(slot_number) = UPPER(?) AND status = 'PARKED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, slotNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }public double calculateParkingFee(LocalDateTime timeIn, LocalDateTime timeOut, String vehicleType) {
    if (timeIn == null || timeOut == null || timeOut.isBefore(timeIn)) {
        return 0.0;
    }

    long minutes = Duration.between(timeIn, timeOut).toMinutes();
    long billableHours = Math.max(1L, (long) Math.ceil(minutes / 60.0));

    double ratePerHour = switch (vehicleType == null ? "" : vehicleType.trim().toUpperCase()) {
        case "MOTORCYCLE", "MOTO" -> 100.0;
        case "SUV" -> 300.0;
        default -> 200.0; // Car / standard rate per hour (RWF)
    };

    return billableHours * ratePerHour;
}
    

    public boolean isPlateCurrentlyParked(String plateNumber) throws SQLException {
        String sql = "SELECT COUNT(*) FROM parking_sessions WHERE UPPER(plate_number) = UPPER(?) AND status = 'PARKED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, plateNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean parkVehicle(String plateNumber, String ownerName, String vehicleType, String slotNumber)
            throws SQLException {
        String sql = """
                INSERT INTO parking_sessions (plate_number, owner_name, vehicle_type, slot_number, time_in, status)
                VALUES (?, ?, ?, ?, ?, 'PARKED')
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, plateNumber.trim().toUpperCase());
            ps.setString(2, (ownerName == null || ownerName.isBlank()) ? null : ownerName.trim());
            ps.setString(3, vehicleType);
            ps.setString(4, slotNumber.trim().toUpperCase());
            ps.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            return ps.executeUpdate() > 0;
        }
    }

    public int getParkedVehicleCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM parking_sessions WHERE status = 'PARKED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<Object[]> getActiveVehicles(String filterText) throws SQLException {
        String baseSql = """
                SELECT plate_number,
                       COALESCE(owner_name, 'N/A') AS owner_name,
                       vehicle_type,
                       slot_number,
                       DATE_FORMAT(time_in, '%Y-%m-%d %H:%i:%s') AS time_in_fmt
                FROM parking_sessions
                WHERE status = 'PARKED'
                """;

        boolean hasFilter = filterText != null && !filterText.trim().isEmpty();
        String sql = hasFilter
                ? baseSql + " AND (UPPER(plate_number) LIKE ? OR UPPER(COALESCE(owner_name, '')) LIKE ? OR UPPER(slot_number) LIKE ?) ORDER BY time_in DESC"
                : baseSql + " ORDER BY time_in DESC";

        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasFilter) {
                String pattern = "%" + filterText.trim().toUpperCase() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getString("plate_number"),
                        rs.getString("owner_name"),
                        rs.getString("vehicle_type"),
                        rs.getString("slot_number"),
                        rs.getString("time_in_fmt")
                    });
                }
            }
        }
        return rows;
    }

   public Object[] findActiveVehicle(String searchBy, String query) throws SQLException {
    String column = "Slot Number".equalsIgnoreCase(searchBy) ? "slot_number" : "plate_number";
    String sql = """
            SELECT id, plate_number, COALESCE(owner_name, 'N/A') AS owner_name,
                   vehicle_type, slot_number,
                   DATE_FORMAT(time_in, '%%Y-%%m-%%d %%H:%%i:%%s') AS time_in_fmt
            FROM parking_sessions
            WHERE status = 'PARKED' AND UPPER(%s) = UPPER(?)
            LIMIT 1
            """.formatted(column);

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, query.trim());
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new Object[]{
                    rs.getInt("id"),
                    rs.getString("plate_number"),
                    rs.getString("owner_name"),
                    rs.getString("vehicle_type"),
                    rs.getString("slot_number"),
                    rs.getString("time_in_fmt")
                };
            }
        }
    }
    return null;
}

   public boolean checkOutVehicle(String searchBy, String query, LocalDateTime timeOut, double amountPaid) throws SQLException {
    String column = "Slot Number".equalsIgnoreCase(searchBy) ? "slot_number" : "plate_number";
    String sql = """
            UPDATE parking_sessions
            SET status = 'CHECKED_OUT', time_out = ?, amount_paid = ?
            WHERE status = 'PARKED' AND UPPER(%s) = UPPER(?)
            """.formatted(column);

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setTimestamp(1, Timestamp.valueOf(timeOut));
        ps.setDouble(2, amountPaid);
        ps.setString(3, query.trim());
        return ps.executeUpdate() > 0;
    }
}}