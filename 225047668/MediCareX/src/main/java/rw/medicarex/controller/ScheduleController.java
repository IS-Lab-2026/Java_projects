
package rw.medicarex.controller;

import rw.medicarex.model.entity.MedicationSchedule;
import rw.medicarex.model.service.ScheduleService;

import java.sql.SQLException;
import java.util.List;

public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController() {
        scheduleService = new ScheduleService();
    }

    public void createSchedule(MedicationSchedule schedule)
            throws SQLException {

        scheduleService.createSchedule(schedule);
    }

    public List<MedicationSchedule> getAllSchedules()
            throws SQLException {

        return scheduleService.getAllSchedules();
    }

    public void changeScheduleStatus(int id, boolean active)
            throws SQLException {

        scheduleService.changeScheduleStatus(id, active);
    }
}