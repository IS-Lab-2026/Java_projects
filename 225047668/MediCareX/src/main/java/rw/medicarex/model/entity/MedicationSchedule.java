
package rw.medicarex.model.entity;

import java.time.LocalTime;

public class MedicationSchedule {

    private int scheduleId;
    private int medicationId;
    private String medicationName;
    private LocalTime scheduledTime;
    private String daysOfWeek;
    private boolean active;

    public MedicationSchedule(int medicationId,
                              LocalTime scheduledTime,
                              String daysOfWeek) {
        this.medicationId = medicationId;
        this.scheduledTime = scheduledTime;
        this.daysOfWeek = daysOfWeek;
        this.active = true;
    }

    public int getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }

    public int getMedicationId() {
        return medicationId;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public void setMedicationName(String medicationName) {
        this.medicationName = medicationName;
    }

    public LocalTime getScheduledTime() {
        return scheduledTime;
    }

    public String getDaysOfWeek() {
        return daysOfWeek;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}