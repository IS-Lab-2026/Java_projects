
package rw.medicarex.model.dao;

import rw.medicarex.DbConnection;
import rw.medicarex.model.entity.MedicationSchedule;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ScheduleDAO {

    public void add(MedicationSchedule schedule)
            throws SQLException {

        String sql = "INSERT INTO medication_schedules "
                + "(medication_id, scheduled_time, days_of_week, is_active) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection c = DbConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setInt(1, schedule.getMedicationId());
            p.setTime(2, Time.valueOf(schedule.getScheduledTime()));
            p.setString(3, schedule.getDaysOfWeek());
            p.setBoolean(4, schedule.isActive());

            p.executeUpdate();
        }
    }

    public List<MedicationSchedule> findAll()
            throws SQLException {

        List<MedicationSchedule> schedules = new ArrayList<>();

        String sql = "SELECT s.*, m.medication_name "
                + "FROM medication_schedules s "
                + "JOIN medications m "
                + "ON s.medication_id = m.medication_id "
                + "ORDER BY s.scheduled_time";

        try (Connection c = DbConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {

            while (r.next()) {

                MedicationSchedule schedule =
                    new MedicationSchedule(
                        r.getInt("medication_id"),
                        r.getTime("scheduled_time").toLocalTime(),
                        r.getString("days_of_week")
                    );

                schedule.setScheduleId(
                    r.getInt("schedule_id")
                );

                schedule.setMedicationName(
                    r.getString("medication_name")
                );

                schedule.setActive(
                    r.getBoolean("is_active")
                );

                schedules.add(schedule);
            }
        }

        return schedules;
    }

    public void updateActive(int scheduleId, boolean active)
            throws SQLException {

        String sql = "UPDATE medication_schedules "
                + "SET is_active = ? WHERE schedule_id = ?";

        try (Connection c = DbConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setBoolean(1, active);
            p.setInt(2, scheduleId);

            p.executeUpdate();
        }
    }
}
