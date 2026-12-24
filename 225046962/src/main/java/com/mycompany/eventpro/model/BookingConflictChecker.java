package com.mycompany.eventpro.controller;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingConflictChecker {

    public static final int DEFAULT_BUFFER_HOURS = 1;

    public static class BookedSlot {
        public final int startHour;
        public final int endHour;
        public final int bufferHours;

        public BookedSlot(int startHour, int endHour, int bufferHours) {
            this.startHour = startHour;
            this.endHour = endHour;
            this.bufferHours = Math.max(0, bufferHours);
        }

        public int blockedEndHour() {
            return Math.min(24, endHour + bufferHours);
        }

        public boolean overlaps(int reqStart, int reqEnd, int reqBuffer) {
            int effectiveReqBuffer = Math.max(DEFAULT_BUFFER_HOURS, reqBuffer);
            int reqBlockedEnd = Math.min(24, reqEnd + effectiveReqBuffer);
            return reqStart < blockedEndHour() && reqBlockedEnd > startHour;
        }
    }

    /**
     * Extracts the base hall name (e.g., "Small Hall (Cap: 100)..." -> "Small Hall")
     * so UI labels and stored venue names match consistently.
     */
    public static String normalizeVenueName(String rawVenue) {
        if (rawVenue == null) {
            return "";
        }
        String cleaned = rawVenue.trim();
        int parenIdx = cleaned.indexOf('(');
        if (parenIdx > 0) {
            cleaned = cleaned.substring(0, parenIdx).trim();
        }
        int dashIdx = cleaned.indexOf(" - ");
        if (dashIdx > 0) {
            cleaned = cleaned.substring(0, dashIdx).trim();
        }
        return cleaned;
    }

    public static List<BookedSlot> getBookedSlots(String venueName, LocalDate date) {
        return getBookedSlotsByHall(0, venueName, date);
    }

    public static List<BookedSlot> getBookedSlots(int hallId, LocalDate date) {
        return getBookedSlotsByHall(hallId, null, date);
    }

    private static List<BookedSlot> getBookedSlotsByHall(int hallId, String venueName, LocalDate date) {
        List<BookedSlot> slots = new ArrayList<>();
        if (date == null || (hallId <= 0 && (venueName == null || venueName.isBlank()))) {
            return slots;
        }

        String normalizedTarget = normalizeVenueName(venueName).toLowerCase();
        String sql = hallId > 0
                ? """
                  SELECT hall_id, venue_name, start_hour, end_hour
                  FROM bookings
                  WHERE hall_id = ?
                    AND event_date = ?
                    AND status IN ('CONFIRMED', 'PENDING')
                    AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP)
                  """
                : """
                  SELECT hall_id, venue_name, start_hour, end_hour
                  FROM bookings
                  WHERE event_date = ?
                    AND status IN ('CONFIRMED', 'PENDING')
                    AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP)
                  """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (hallId > 0) {
                ps.setInt(1, hallId);
                ps.setDate(2, Date.valueOf(date));
            } else {
                ps.setDate(1, Date.valueOf(date));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (hallId <= 0) {
                        String dbVenue = rs.getString("venue_name");
                        if (!normalizeVenueName(dbVenue).toLowerCase().equals(normalizedTarget)) {
                            continue;
                        }
                    }
                    slots.add(new BookedSlot(
                            rs.getInt("start_hour"),
                            rs.getInt("end_hour"),
                            DEFAULT_BUFFER_HOURS
                    ));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return slots;
    }

    public static List<BookedSlot> findConflicts(
            String venueName, LocalDate date, int startHour, int endHour, int bufferHours
    ) {
        return findConflicts(0, venueName, date, startHour, endHour, bufferHours);
    }

    public static List<BookedSlot> findConflicts(
            int hallId, LocalDate date, int startHour, int endHour, int bufferHours
    ) {
        return findConflicts(hallId, null, date, startHour, endHour, bufferHours);
    }

    private static List<BookedSlot> findConflicts(
            int hallId, String venueName, LocalDate date, int startHour, int endHour, int bufferHours
    ) {
        List<BookedSlot> conflicts = new ArrayList<>();
        int effectiveBuffer = Math.max(DEFAULT_BUFFER_HOURS, bufferHours);
        for (BookedSlot slot : getBookedSlotsByHall(hallId, venueName, date)) {
            if (slot.overlaps(startHour, endHour, effectiveBuffer)) {
                conflicts.add(slot);
            }
        }
        return conflicts;
    }

    /**
     * Transactional conflict check for save flows (e.g. inside a DB transaction).
     */
    public static boolean hasConflictForUpdate(
            Connection conn, int hallId, LocalDate date, int startHour, int endHour, int bufferHours
    ) throws SQLException {
        String sql = """
                SELECT start_hour, end_hour
                FROM bookings
                WHERE hall_id = ?
                  AND event_date = ?
                  AND status IN ('CONFIRMED', 'PENDING')
                  AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP)
                FOR UPDATE
                """;

        int effectiveBuffer = Math.max(DEFAULT_BUFFER_HOURS, bufferHours);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hallId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BookedSlot slot = new BookedSlot(
                            rs.getInt("start_hour"),
                            rs.getInt("end_hour"),
                            DEFAULT_BUFFER_HOURS
                    );
                    if (slot.overlaps(startHour, endHour, effectiveBuffer)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}