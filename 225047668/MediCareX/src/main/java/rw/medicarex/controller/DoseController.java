package rw.medicarex.controller;

import rw.medicarex.model.entity.DoseHistoryRecord;
import rw.medicarex.model.service.DoseService;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class DoseController {
    private final DoseService doseService = new DoseService();

    public String confirmDose(int scheduleId) {
        try {
            doseService.confirmDose(scheduleId);
            return "Dose confirmation saved successfully.";
        } catch (IllegalArgumentException e) {
            return "Validation error: " + e.getMessage();
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    public boolean markMissedIfAbsent(int scheduleId, LocalDate date)
            throws SQLException {
        return doseService.markMissedIfAbsent(scheduleId, date);
    }

    public List<DoseHistoryRecord> getHistory() throws SQLException {
        return doseService.getHistory();
    }

    public int getMissedCount() throws SQLException {
        return doseService.getMissedCount();
    }
}
