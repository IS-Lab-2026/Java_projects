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
import model.BloodUnit;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.sql.Date;
public class BloodUnitDAO {
    public static int shelfLifeDays(String component) {
        return switch (component) {
            case "PLATELETS"   -> 5;
            case "RED_CELLS"   -> 42;
            case "WHOLE_BLOOD" -> 35;
            case "PLASMA"      -> 365;
            default            -> 35;
        };
    }

    public void recordDonation(int donorId, String unitCode, String component) throws SQLException {
        LocalDate today = LocalDate.now();
        LocalDate expiry = today.plusDays(shelfLifeDays(component));

        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                String bloodGroup;
                try (PreparedStatement q = c.prepareStatement("SELECT blood_group FROM donors WHERE donor_id = ?")) {
                    q.setInt(1, donorId);
                    try (ResultSet rs = q.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Donor not found");
                        bloodGroup = rs.getString(1);
                    }
                }

                String ins = """
                    INSERT INTO blood_units(unit_code, donor_id, blood_group, component,
                                            collection_date, expiry_date, test_status, stock_status)
                    VALUES(?,?,?,?,?,?,'PENDING','QUARANTINE')
                    """;
                try (PreparedStatement ps = c.prepareStatement(ins)) {
                    ps.setString(1, unitCode);
                    ps.setInt(2, donorId);
                    ps.setString(3, bloodGroup);
                    ps.setString(4, component);
                    ps.setDate(5, Date.valueOf(today));
                    ps.setDate(6, Date.valueOf(expiry));
                    ps.executeUpdate();
                }

                try (PreparedStatement upd = c.prepareStatement("UPDATE donors SET last_donation_date = ? WHERE donor_id = ?")) {
                    upd.setDate(1, Date.valueOf(today));
                    upd.setInt(2, donorId);
                    upd.executeUpdate();
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    public void updateTestAndRelease(int unitId, boolean passed) throws SQLException {
        String sql = "UPDATE blood_units SET test_status = ?, stock_status = ? WHERE unit_id = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, passed ? "PASSED" : "FAILED");
            ps.setString(2, passed ? "AVAILABLE" : "DISCARDED");
            ps.setInt(3, unitId);
            ps.executeUpdate();
        }
    }

    public void markExpiredUnits() throws SQLException {
        String sql = """
            UPDATE blood_units
            SET stock_status = 'EXPIRED'
            WHERE stock_status IN ('QUARANTINE', 'AVAILABLE', 'RESERVED')
              AND expiry_date < CURDATE()
            """;
        try (Connection c = DatabaseConfig.getConnection();
             Statement s = c.createStatement()) {
            s.executeUpdate(sql);
        }
    }

    public List<BloodUnit> findAll() throws SQLException {
        List<BloodUnit> list = new ArrayList<>();
        String sql = "SELECT * FROM blood_units ORDER BY expiry_date ASC";
        try (Connection c = DatabaseConfig.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                BloodUnit u = new BloodUnit();
                u.setUnitId(rs.getInt("unit_id"));
                u.setUnitCode(rs.getString("unit_code"));
                u.setDonorId(rs.getInt("donor_id"));
                u.setBloodGroup(rs.getString("blood_group"));
                u.setComponent(rs.getString("component"));
                u.setCollectionDate(rs.getDate("collection_date"));
                u.setExpiryDate(rs.getDate("expiry_date"));
                u.setTestStatus(rs.getString("test_status"));
                u.setStockStatus(rs.getString("stock_status"));
                list.add(u);
            }
        }
        return list;
    }

    public Map<String, Integer> availableCountsByGroup(String component) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = """
            SELECT blood_group, COUNT(*) AS cnt
            FROM blood_units
            WHERE stock_status = 'AVAILABLE' AND component = ? AND expiry_date >= CURDATE()
            GROUP BY blood_group
            """;
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, component);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString("blood_group"), rs.getInt("cnt"));
            }
        }
        return map;
    }

    public int countExpiringWithin(int days) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM blood_units
            WHERE stock_status = 'AVAILABLE'
              AND expiry_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL ? DAY)
            """;
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, days);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
