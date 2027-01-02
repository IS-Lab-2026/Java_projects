package rw.medicarex.model.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class DoseHistoryRecord {
    private final String medicationName;
    private final LocalDate scheduledDate;
    private final LocalTime scheduledTime;
    private final String status;
    private final LocalDateTime confirmedAt;

    public DoseHistoryRecord(String medicationName, LocalDate scheduledDate,
            LocalTime scheduledTime, String status, LocalDateTime confirmedAt) {
        this.medicationName = medicationName;
        this.scheduledDate = scheduledDate;
        this.scheduledTime = scheduledTime;
        this.status = status;
        this.confirmedAt = confirmedAt;
    }

    public String getMedicationName() { return medicationName; }
    public LocalDate getScheduledDate() { return scheduledDate; }
    public LocalTime getScheduledTime() { return scheduledTime; }
    public String getStatus() { return status; }
    public LocalDateTime getConfirmedAt() { return confirmedAt; }
}
