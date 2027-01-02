package rw.medicarex.model.dao;

import rw.medicarex.DbConnection;
import rw.medicarex.model.entity.DoseHistoryRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoseDAO {

    public void confirmDose(int scheduleId, Date scheduledDate)
            throws SQLException {
        String sql = "INSERT INTO dose_logs "
                + "(schedule_id, scheduled_date, status, confirmed_at) "
                + "VALUES (?, ?, 'TAKEN', NOW()) "
                + "ON DUPLICATE KEY UPDATE "
                + "status = 'TAKEN', confirmed_at = NOW()";

        try (Connection c = DbConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, scheduleId);
            p.setDate(2, scheduledDate);
            p.executeUpdate();
        }
    }

    public boolean markMissedIfAbsent(int scheduleId, Date scheduledDate)
            throws SQLException {
        String sql = "INSERT IGNORE INTO dose_logs "
                + "(schedule_id, scheduled_date, status) "
                + "VALUES (?, ?, 'MISSED')";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, scheduleId);
            p.setDate(2, scheduledDate);
            return p.executeUpdate() == 1;
        }
    }

    public List<DoseHistoryRecord> findHistory() throws SQLException {
        List<DoseHistoryRecord> rows = new ArrayList<>();
        String sql = "SELECT m.medication_name, d.scheduled_date, "
                + "s.scheduled_time, d.status, d.confirmed_at "
                + "FROM dose_logs d "
                + "JOIN medication_schedules s ON d.schedule_id=s.schedule_id "
                + "JOIN medications m ON s.medication_id=m.medication_id "
                + "ORDER BY d.scheduled_date DESC, s.scheduled_time DESC";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                Timestamp confirmed = r.getTimestamp("confirmed_at");
                rows.add(new DoseHistoryRecord(
                    r.getString("medication_name"),
                    r.getDate("scheduled_date").toLocalDate(),
                    r.getTime("scheduled_time").toLocalTime(),
                    r.getString("status"),
                    confirmed == null ? null : confirmed.toLocalDateTime()
                ));
            }
        }
        return rows;
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dose_logs WHERE status = ?";
        try (Connection c = DbConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, status);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getInt(1) : 0;
            }
        }
    }
}
