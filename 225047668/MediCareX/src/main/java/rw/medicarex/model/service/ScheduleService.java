
package rw.medicarex.model.service;

import rw.medicarex.model.dao.ScheduleDAO;
import rw.medicarex.model.entity.MedicationSchedule;

import java.sql.SQLException;
import java.util.List;

public class ScheduleService {

    private final ScheduleDAO scheduleDAO;

    public ScheduleService() {
        scheduleDAO = new ScheduleDAO();
    }

    public void createSchedule(MedicationSchedule schedule)
            throws SQLException {

        if (schedule == null) {
            throw new IllegalArgumentException(
                "Schedule information is required."
            );
        }

        if (schedule.getMedicationId() <= 0) {
            throw new IllegalArgumentException(
                "Select a valid medication."
            );
        }

        if (schedule.getScheduledTime() == null) {
            throw new IllegalArgumentException(
                "Scheduled time is required."
            );
        }

        if (schedule.getDaysOfWeek() == null ||
            schedule.getDaysOfWeek().trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Days of the week are required."
            );
        }

        scheduleDAO.add(schedule);
    }

    public List<MedicationSchedule> getAllSchedules()
            throws SQLException {

        return scheduleDAO.findAll();
    }

    public void changeScheduleStatus(int id, boolean active)
            throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "Select a valid schedule."
            );
        }

        scheduleDAO.updateActive(id, active);
    }
}