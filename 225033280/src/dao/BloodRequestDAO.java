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
import model.BloodRequest;
import service.CompatibilityService;
import java.sql.*;
import java.util.*;
public class BloodRequestDAO {
    public void createRequest(BloodRequest r) throws SQLException {
        String sql = """
            INSERT INTO blood_requests(hospital_name, patient_ref, blood_group, component, units_requested, urgency)
            VALUES(?,?,?,?,?,?)
            """;
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getHospitalName());
            ps.setString(2, r.getPatientRef());
            ps.setString(3, r.getBloodGroup());
            ps.setString(4, r.getComponent());
            ps.setInt(5, r.getUnitsRequested());
            ps.setString(6, r.getUrgency());
            ps.executeUpdate();
        }
    }

    public void updateStatus(int requestId, String status) throws SQLException {
        String sql = "UPDATE blood_requests SET status = ? WHERE request_id = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, requestId);
            ps.executeUpdate();
        }
    }

    public List<String> issueUnitsForRequest(int requestId) throws SQLException {
        List<String> issuedCodes = new ArrayList<>();
        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                String group, component, status;
                int needed;
                try (PreparedStatement q = c.prepareStatement("SELECT * FROM blood_requests WHERE request_id = ? FOR UPDATE")) {
                    q.setInt(1, requestId);
                    try (ResultSet rs = q.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Request not found");
                        group = rs.getString("blood_group");
                        component = rs.getString("component");
                        needed = rs.getInt("units_requested");
                        status = rs.getString("status");
                    }
                }
                if (!"APPROVED".equals(status) && !"PENDING".equals(status)) {
                    throw new SQLException("Request cannot be issued in status: " + status);
                }

                List<String> sources = "RED_CELLS".equals(component) || "WHOLE_BLOOD".equals(component)
                    ? CompatibilityService.compatibleRedCellSources(group)
                    : List.of(group);

                String placeholders = String.join(",", Collections.nCopies(sources.size(), "?"));
                String pickSql = """
                    SELECT unit_id, unit_code FROM blood_units
                    WHERE stock_status = 'AVAILABLE' AND component = ? AND expiry_date >= CURDATE()
                      AND blood_group IN (%s)
                    ORDER BY FIELD(blood_group, %s), expiry_date ASC
                    LIMIT ? FOR UPDATE
                    """.formatted(placeholders, placeholders);

                List<Integer> unitIds = new ArrayList<>();
                try (PreparedStatement ps = c.prepareStatement(pickSql)) {
                    int idx = 1;
                    ps.setString(idx++, component);
                    for (String s : sources) ps.setString(idx++, s);
                    for (String s : sources) ps.setString(idx++, s);
                    ps.setInt(idx, needed);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            unitIds.add(rs.getInt("unit_id"));
                            issuedCodes.add(rs.getString("unit_code"));
                        }
                    }
                }

                if (unitIds.size() < needed) {
                    throw new SQLException("Insufficient compatible stock (" + unitIds.size() + "/" + needed + " available)");
                }

                try (PreparedStatement upd = c.prepareStatement(
                        "UPDATE blood_units SET stock_status = 'ISSUED', issued_to_request_id = ? WHERE unit_id = ?")) {
                    for (int id : unitIds) {
                        upd.setInt(1, requestId);
                        upd.setInt(2, id);
                        upd.executeUpdate();
                    }
                }

                try (PreparedStatement reqUpd = c.prepareStatement("UPDATE blood_requests SET status = 'FULFILLED' WHERE request_id = ?")) {
                    reqUpd.setInt(1, requestId);
                    reqUpd.executeUpdate();
                }

                c.commit();
                return issuedCodes;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
        }

    public List<BloodRequest> findAll() throws SQLException {
        List<BloodRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM blood_requests ORDER BY request_id DESC";
        try (Connection c = DatabaseConfig.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                BloodRequest r = new BloodRequest();
                r.setRequestId(rs.getInt("request_id"));
                r.setHospitalName(rs.getString("hospital_name"));
                r.setPatientRef(rs.getString("patient_ref"));
                r.setBloodGroup(rs.getString("blood_group"));
                r.setComponent(rs.getString("component"));
                r.setUnitsRequested(rs.getInt("units_requested"));
                r.setUrgency(rs.getString("urgency"));
                r.setStatus(rs.getString("status"));
                list.add(r);
            }
        }
        return list;
    }
}
