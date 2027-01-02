
package rw.medicarex.model.service;

import rw.medicarex.controller.ScheduleController;
import rw.medicarex.model.entity.MedicationSchedule;
import rw.medicarex.controller.DoseController;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MedicationReminderService {

    private final ScheduleController scheduleController;
    private final Map<Integer, LocalDate> notifiedSchedules;

    private Timer reminderTimer;

    public MedicationReminderService() {
        scheduleController = new ScheduleController();
        notifiedSchedules = new HashMap<>();
    }

    public void startReminders() {

        if (reminderTimer != null && reminderTimer.isRunning()) {
            return;
        }

        reminderTimer = new Timer(30000, e -> checkReminders());

        reminderTimer.start();

        checkReminders();
    }

    private void checkReminders() {

        try {
            LocalTime currentTime = LocalTime.now()
                    .withSecond(0)
                    .withNano(0);

            LocalDate today = LocalDate.now();

            DayOfWeek currentDay = today.getDayOfWeek();

            List<MedicationSchedule> schedules =
                    scheduleController.getAllSchedules();

            for (MedicationSchedule schedule : schedules) {

                if (!schedule.isActive()) {
                    continue;
                }

                if (!isScheduledForToday(
                        schedule.getDaysOfWeek(), currentDay)) {
                    continue;
                }

                LocalTime scheduledTime = schedule.getScheduledTime();
                LocalDateTime dueAt = today.atTime(scheduledTime);
                LocalDateTime now = LocalDateTime.now();

                // A dose becomes MISSED after the 30-minute grace period.
                if (now.isAfter(dueAt.plusMinutes(30))) {
                    try {
                        new DoseController().markMissedIfAbsent(
                                schedule.getScheduleId(), today);
                    } catch (SQLException ex) {
                        System.err.println("Could not record missed dose: "
                                + ex.getMessage());
                    }
                }

                // Show the reminder once during the scheduled minute.
                boolean dueNow =
                        currentTime.getHour() == scheduledTime.getHour()
                        && currentTime.getMinute() == scheduledTime.getMinute();

                if (!dueNow) {
                    continue;
                }

                if (today.equals(
                        notifiedSchedules.get(schedule.getScheduleId()))) {
                    continue;
                }

                notifiedSchedules.put(
                        schedule.getScheduleId(), today);

                showReminder(schedule);
            }

        } catch (SQLException e) {
            System.err.println(
                    "Reminder error: " + e.getMessage());
        }
    }

    private boolean isScheduledForToday(
            String days, DayOfWeek currentDay) {

        if (days == null || days.trim().isEmpty()) {
            return false;
        }

        String normalized = days.toUpperCase().trim();

        if (normalized.equals("EVERY_DAY")
                || normalized.equals("EVERYDAY")
                || normalized.equals("DAILY")
                || normalized.equals("EVERY DAY")) {
            return true;
        }

        String dayName = currentDay.name();

        for (String day : normalized.split(",")) {
            String value = day.trim();
            if (value.equals(dayName)
                    || value.equals(dayName.substring(0, 3))) {
                return true;
            }
        }

        return false;
    }

    
private void showReminder(MedicationSchedule schedule) {

    java.awt.Toolkit.getDefaultToolkit().beep();

    int choice = JOptionPane.showConfirmDialog(
            null,
            "It is time for your medication!\n\n"
            + "Medication: " + schedule.getMedicationName()
            + "\nScheduled time: " + schedule.getScheduledTime()
            + "\n\nHave you taken this medication?",
            "MediCareX Medication Reminder",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.INFORMATION_MESSAGE
    );

    if (choice == JOptionPane.YES_OPTION) {

        DoseController doseController = new DoseController();

        String result = doseController.confirmDose(
                schedule.getScheduleId());

        JOptionPane.showMessageDialog(null, result);

    } else if (choice == JOptionPane.NO_OPTION) {

        JOptionPane.showMessageDialog(
                null,
                "Your dose has not been confirmed. "
                + "Please follow your prescribed instructions."
        );
    }
}


    public void stopReminders() {

        if (reminderTimer != null) {
            reminderTimer.stop();
        }
    }
}
