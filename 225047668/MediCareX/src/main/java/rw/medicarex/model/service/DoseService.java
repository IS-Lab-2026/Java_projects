package rw.medicarex.model.service;

import rw.medicarex.model.dao.DoseDAO;
import rw.medicarex.model.entity.DoseHistoryRecord;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class DoseService {
    private final DoseDAO doseDAO = new DoseDAO();

    public void confirmDose(int scheduleId) throws SQLException {
        if (scheduleId <= 0) throw new IllegalArgumentException("Invalid schedule.");
        doseDAO.confirmDose(scheduleId, Date.valueOf(LocalDate.now()));
    }

    public boolean markMissedIfAbsent(int scheduleId, LocalDate date)
            throws SQLException {
        if (scheduleId <= 0 || date == null) return false;
        return doseDAO.markMissedIfAbsent(scheduleId, Date.valueOf(date));
    }

    public List<DoseHistoryRecord> getHistory() throws SQLException {
        return doseDAO.findHistory();
    }

    public int getMissedCount() throws SQLException {
        return doseDAO.countByStatus("MISSED");
    }
}
