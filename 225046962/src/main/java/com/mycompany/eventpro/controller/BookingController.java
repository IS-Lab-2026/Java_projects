package com.mycompany.eventpro.controller;

import com.mycompany.eventpro.model.BookingData;
import com.mycompany.eventpro.model.PricingCalculator;
import com.mycompany.eventpro.model.PricingCalculator.QuoteBreakdown;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class BookingController {

    public static class TimeSlot {
        public final int startHour; // 0..23 (e.g., 18 = 6:00 PM)
        public final int endHour;   // 1..24 (e.g., 23 = 11:00 PM)

        public TimeSlot(int startHour, int endHour) {
            this.startHour = startHour;
            this.endHour = endHour;
        }
    }

    public static class ConflictInfo {
        public final int hallId;
        public final String venueName;
        public final LocalDate date;
        public final int candidateStart;
        public final int candidateEnd;
        public final TimeSlot conflictingSlot;

        public ConflictInfo(String venueName, LocalDate date, int candidateStart, int candidateEnd, TimeSlot conflictingSlot) {
            this(0, venueName, date, candidateStart, candidateEnd, conflictingSlot);
        }

        public ConflictInfo(int hallId, String venueName, LocalDate date, int candidateStart, int candidateEnd, TimeSlot conflictingSlot) {
            this.hallId = hallId;
            this.venueName = venueName;
            this.date = date;
            this.candidateStart = candidateStart;
            this.candidateEnd = candidateEnd;
            this.conflictingSlot = conflictingSlot;
        }
    }

    private static int inferHallIdFromVenueName(String venueName) {
        if (venueName == null || venueName.isBlank()) {
            return 0;
        }
        String v = BookingConflictChecker.normalizeVenueName(venueName).toLowerCase();
        if (v.contains("medium")) {
            return 2;
        }
        if (v.contains("large")) {
            return 3;
        }
        if (v.contains("grand")) {
            return 4;
        }
        if (v.contains("small")) {
            return 1;
        }
        return 0;
    }

    public List<TimeSlot> getBlockedSlotsWithBuffer(LocalDate date, int bufferHoursAfter) {
        return getBlockedSlotsWithBuffer(0, null, date, bufferHoursAfter);
    }

    public List<TimeSlot> getBlockedSlotsWithBuffer(String venueName, LocalDate date, int bufferHoursAfter) {
        int inferredHallId = inferHallIdFromVenueName(venueName);
        return getBlockedSlotsWithBuffer(inferredHallId, venueName, date, bufferHoursAfter);
    }

    public List<TimeSlot> getBlockedSlotsWithBuffer(int hallId, LocalDate date, int bufferHoursAfter) {
        return getBlockedSlotsWithBuffer(hallId, null, date, bufferHoursAfter);
    }

    private List<TimeSlot> getBlockedSlotsWithBuffer(
            int hallId, String venueName, LocalDate date, int bufferHoursAfter
    ) {
        List<TimeSlot> blocked = new ArrayList<>();
        if (date == null) {
            return blocked;
        }

        int safeBuffer = Math.max(0, bufferHoursAfter);
        boolean filterByHall = hallId > 0;
        boolean filterByVenue = !filterByHall && venueName != null && !venueName.trim().isEmpty();

        String sql;
        if (filterByHall) {
            sql = """
                    SELECT start_hour, end_hour
                    FROM bookings
                    WHERE hall_id = ?
                      AND event_date = ?
                      AND status IN ('CONFIRMED', 'PENDING')
                      AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP)
                    """;
        } else if (filterByVenue) {
            sql = """
                    SELECT start_hour, end_hour
                    FROM bookings
                    WHERE venue_name = ?
                      AND event_date = ?
                      AND status IN ('CONFIRMED', 'PENDING')
                      AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP)
                    """;
        } else {
            sql = """
                    SELECT start_hour, end_hour
                    FROM bookings
                    WHERE event_date = ?
                      AND status IN ('CONFIRMED', 'PENDING')
                      AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP)
                    """;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            if (filterByHall) {
                pst.setInt(1, hallId);
                pst.setDate(2, Date.valueOf(date));
            } else if (filterByVenue) {
                pst.setString(1, venueName.trim());
                pst.setDate(2, Date.valueOf(date));
            } else {
                pst.setDate(1, Date.valueOf(date));
            }

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    int start = rs.getInt("start_hour");
                    int end = rs.getInt("end_hour");
                    int blockedEnd = Math.min(24, end + safeBuffer);
                    if (blockedEnd > start) {
                        blocked.add(new TimeSlot(start, blockedEnd));
                    }
                }
            }
        } catch (SQLException ex) {
            // Keep UI usable if schedule columns or DB connection aren't ready yet.
        }

        return blocked;
    }

    public boolean isRangeAvailable(LocalDate date, int candidateStart, int candidateEnd, int bufferHoursAfter) {
        return isRangeAvailable(0, null, date, candidateStart, candidateEnd, bufferHoursAfter);
    }

    public boolean isRangeAvailable(
            String venueName, LocalDate date, int candidateStart, int candidateEnd, int bufferHoursAfter
    ) {
        return isRangeAvailable(inferHallIdFromVenueName(venueName), venueName, date, candidateStart, candidateEnd, bufferHoursAfter);
    }

    public boolean isRangeAvailable(
            int hallId, LocalDate date, int candidateStart, int candidateEnd, int bufferHoursAfter
    ) {
        return isRangeAvailable(hallId, null, date, candidateStart, candidateEnd, bufferHoursAfter);
    }

    private boolean isRangeAvailable(
            int hallId, String venueName, LocalDate date, int candidateStart, int candidateEnd, int bufferHoursAfter
    ) {
        if (date == null || date.isBefore(LocalDate.now())) {
            return false;
        }
        if (candidateStart < 0 || candidateEnd > 24 || candidateEnd <= candidateStart) {
            return false;
        }

        List<TimeSlot> blocked = getBlockedSlotsWithBuffer(hallId, venueName, date, bufferHoursAfter);
        for (TimeSlot slot : blocked) {
            if (candidateStart < slot.endHour && candidateEnd > slot.startHour) {
                return false;
            }
        }
        return true;
    }

    public List<TimeSlot> getAvailableHours(
            String venueName, LocalDate date, int openHour, int closeHour, int bufferHoursAfter
    ) {
        return getAvailableHours(inferHallIdFromVenueName(venueName), venueName, date, openHour, closeHour, bufferHoursAfter);
    }

    public List<TimeSlot> getAvailableHours(
            int hallId, LocalDate date, int openHour, int closeHour, int bufferHoursAfter
    ) {
        return getAvailableHours(hallId, null, date, openHour, closeHour, bufferHoursAfter);
    }

    private List<TimeSlot> getAvailableHours(
            int hallId, String venueName, LocalDate date, int openHour, int closeHour, int bufferHoursAfter
    ) {
        List<TimeSlot> freeSlots = new ArrayList<>();
        if (date == null) {
            return freeSlots;
        }

        int startBound = Math.max(0, Math.min(23, openHour));
        int endBound = Math.max(startBound + 1, Math.min(24, closeHour));
        List<TimeSlot> blocked = getBlockedSlotsWithBuffer(hallId, venueName, date, bufferHoursAfter);

        for (int h = startBound; h < endBound; h++) {
            boolean isBlocked = false;
            for (TimeSlot slot : blocked) {
                if (h < slot.endHour && (h + 1) > slot.startHour) {
                    isBlocked = true;
                    break;
                }
            }
            if (!isBlocked) {
                freeSlots.add(new TimeSlot(h, h + 1));
            }
        }
        return freeSlots;
    }

    public String buildAvailabilityReport(
            String venueName, LocalDate date, int openHour, int closeHour, int bufferHoursAfter
    ) {
        int hallId = inferHallIdFromVenueName(venueName);
        String hallLabel = safeText(venueName, "Selected Hall");
        if (date == null) {
            return "Hall: " + hallLabel + "\nSelect a date to see available hours.";
        }

        int safeBuffer = Math.max(1, bufferHoursAfter);
        List<TimeSlot> blocked = getBlockedSlotsWithBuffer(hallId, venueName, date, safeBuffer);
        List<TimeSlot> free = getAvailableHours(hallId, venueName, date, openHour, closeHour, safeBuffer);

        StringBuilder sb = new StringBuilder();
        sb.append("Hall : ").append(hallLabel).append(" (ID: ").append(hallId > 0 ? hallId : 1).append(")\n");
        sb.append("Date : ").append(date).append("\n");
        sb.append("Prep Buffer: ").append(safeBuffer).append(" hr(s) after event\n\n");

        if (blocked.isEmpty()) {
            sb.append("Booked Slots : None (All hours open)\n");
        } else {
            sb.append("Booked / Prep Windows:\n");
            for (TimeSlot slot : blocked) {
                sb.append("  [BOOKED] ")
                  .append(formatHour(slot.startHour))
                  .append(" - ")
                  .append(formatHour(slot.endHour))
                  .append("\n");
            }
        }

        sb.append("\nAvailable Hours:\n");
        if (free.isEmpty()) {
            sb.append("  No free hours remaining on this date.\n");
        } else {
            for (TimeSlot slot : free) {
                sb.append("  [FREE] ")
                  .append(formatHour(slot.startHour))
                  .append(" - ")
                  .append(formatHour(slot.endHour))
                  .append("\n");
            }
        }
        return sb.toString();
    }

    public List<LocalDate> resolveBookingDates(BookingData data) {
        Set<LocalDate> ordered = new LinkedHashSet<>();
        if (data != null) {
            if (data.selectedEventDates != null && !data.selectedEventDates.isEmpty()) {
                for (LocalDate d : data.selectedEventDates) {
                    if (d != null) {
                        ordered.add(d);
                    }
                }
            }
            if (data.dailyHallIds != null && !data.dailyHallIds.isEmpty()) {
                ordered.addAll(data.dailyHallIds.keySet());
            }
            if (data.dailyVenues != null && !data.dailyVenues.isEmpty()) {
                ordered.addAll(data.dailyVenues.keySet());
            }
            if (data.dailyHourRanges != null && !data.dailyHourRanges.isEmpty()) {
                ordered.addAll(data.dailyHourRanges.keySet());
            }
            if (ordered.isEmpty() && data.eventDate != null) {
                int rawDays = Math.max(data.days, Math.max(data.eventDays, data.durationDays));
                int dayCount = Math.max(1, rawDays);
                for (int i = 0; i < dayCount; i++) {
                    ordered.add(data.eventDate.plusDays(i));
                }
            }
        }
        if (ordered.isEmpty()) {
            ordered.add(LocalDate.now());
        }
        return new ArrayList<>(ordered);
    }

    public int resolveHallIdForDate(BookingData data, LocalDate date) {
        return BookingData.resolveHallId(data, date);
    }

    public String resolveVenueForDate(BookingData data, LocalDate date) {
        String defaultVenue = safeText(data != null ? data.venueName : null, "Small Hall");
        if (data != null && date != null && data.dailyVenues != null && data.dailyVenues.containsKey(date)) {
            String mapped = data.dailyVenues.get(date);
            if (mapped != null && !mapped.trim().isEmpty()) {
                return mapped.trim();
            }
        }
        return defaultVenue;
    }

    public int[] resolveHoursForDate(BookingData data, LocalDate date) {
        if (data != null && date != null && data.dailyHourRanges != null && data.dailyHourRanges.containsKey(date)) {
            int[] range = data.dailyHourRanges.get(date);
            if (range != null && range.length >= 2) {
                return new int[]{range[0], range[1]};
            }
        }
        int start = (data != null) ? data.startHour : 9;
        int end = (data != null) ? data.endHour : 17;
        return new int[]{start, end};
    }

    private Map<LocalDate, int[]> extractScheduleMap(BookingData data) {
        Map<LocalDate, int[]> schedule = new LinkedHashMap<>();
        if (data == null) {
            return schedule;
        }
        for (LocalDate date : resolveBookingDates(data)) {
            schedule.put(date, resolveHoursForDate(data, date));
        }
        return schedule;
    }

    public List<ConflictInfo> findConflicts(BookingData data) {
        List<ConflictInfo> conflicts = new ArrayList<>();
        if (data == null) {
            return conflicts;
        }

        int prepBuffer = Math.max(1, data.bufferHours);
        Map<LocalDate, int[]> schedule = extractScheduleMap(data);

        for (Map.Entry<LocalDate, int[]> entry : schedule.entrySet()) {
            LocalDate date = entry.getKey();
            int hallId = resolveHallIdForDate(data, date);
            String venue = resolveVenueForDate(data, date);
            int start = entry.getValue()[0];
            int end = entry.getValue()[1];
            List<TimeSlot> blocked = getBlockedSlotsWithBuffer(hallId, venue, date, prepBuffer);

            for (TimeSlot slot : blocked) {
                if (start < slot.endHour && end > slot.startHour) {
                    conflicts.add(new ConflictInfo(hallId, venue, date, start, end, slot));
                }
            }
        }
        return conflicts;
    }

    public boolean validateSchedule(Component parent, BookingData data) {
        if (data == null) {
            JOptionPane.showMessageDialog(parent, "No booking data provided.", "Schedule Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        Map<LocalDate, int[]> schedule = extractScheduleMap(data);

        for (Map.Entry<LocalDate, int[]> entry : schedule.entrySet()) {
            LocalDate date = entry.getKey();
            String venue = resolveVenueForDate(data, date);
            int start = entry.getValue()[0];
            int end = entry.getValue()[1];

            if (date == null || date.isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(
                        parent,
                        "Please select a valid current or future date for " + venue + ".",
                        "Invalid Date",
                        JOptionPane.WARNING_MESSAGE
                );
                return false;
            }
            if (start < 0 || end > 24 || end <= start) {
                JOptionPane.showMessageDialog(
                        parent,
                        "Invalid hour selection on " + date + " for " + venue + ". End hour must be after start hour.",
                        "Invalid Hours",
                        JOptionPane.WARNING_MESSAGE
                );
                return false;
            }
        }

        List<ConflictInfo> conflicts = findConflicts(data);
        if (!conflicts.isEmpty()) {
            StringBuilder msg = new StringBuilder();
            msg.append("Cannot save/proceed — the selected date, hall, and hour(s) overlap an existing booking or prep window:\n\n");
            for (ConflictInfo c : conflicts) {
                msg.append("• Date: ").append(c.date)
                   .append(" | Hall: ").append(c.venueName).append(" (#").append(c.hallId).append(")")
                   .append(" | Your selection: ").append(formatHour(c.candidateStart)).append(" - ").append(formatHour(c.candidateEnd))
                   .append(" | Occupied until: ").append(formatHour(c.conflictingSlot.endHour))
                   .append("\n");
            }
            msg.append("\nPlease choose another hall or time slot.");

            JOptionPane.showMessageDialog(
                    parent,
                    msg.toString(),
                    "Hall Time Conflict Warning",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        return true;
    }

    public static String formatHour(int hour24) {
        if (hour24 == 0 || hour24 == 24) {
            return "12:00 AM";
        }
        if (hour24 == 12) {
            return "12:00 PM";
        }
        if (hour24 < 12) {
            return hour24 + ":00 AM";
        }
        return (hour24 - 12) + ":00 PM";
    }

    public boolean saveBooking(Component parent, BookingData data) {
        if (data == null) {
            JOptionPane.showMessageDialog(parent, "No booking data to save.", "Save Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (!validateSchedule(parent, data)) {
            return false;
        }

        List<LocalDate> bookingDates = resolveBookingDates(data);
        if (data.eventDate == null && !bookingDates.isEmpty()) {
            data.eventDate = bookingDates.get(0);
        }

        QuoteBreakdown q = PricingCalculator.calculate(data);
        int safeBuffer = Math.max(1, data.bufferHours);
        int rowCount = Math.max(1, bookingDates.size());

        BigDecimal perRowVenueCost = BigDecimal.valueOf(q.venueTotal).divide(BigDecimal.valueOf(rowCount), 2, RoundingMode.HALF_UP);
        BigDecimal perRowEquipmentCost = BigDecimal.valueOf(q.equipmentTotal).divide(BigDecimal.valueOf(rowCount), 2, RoundingMode.HALF_UP);
        BigDecimal perRowGrandTotal = BigDecimal.valueOf(q.grandTotal).divide(BigDecimal.valueOf(rowCount), 2, RoundingMode.HALF_UP);

        String checkSql = """
                SELECT start_hour, end_hour
                FROM bookings
                WHERE hall_id = ?
                  AND event_date = ?
                  AND status IN ('CONFIRMED', 'PENDING')
                  AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP)
                FOR UPDATE
                """;

        String insertSql = """
                INSERT INTO bookings (
                    client_name, phone_number, event_type, expected_guests,
                    event_days, event_date, start_hour, end_hour,
                    hall_id, venue_name, venue_capacity, venue_cost,
                    selected_equipment, catering_tier, equipment_cost, total_cost,
                    status
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'CONFIRMED')
                """;

        try (Connection conn = DBConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                for (LocalDate targetDate : bookingDates) {
                    if (targetDate == null) {
                        conn.rollback();
                        conn.setAutoCommit(previousAutoCommit);
                        JOptionPane.showMessageDialog(parent, "Event date cannot be empty.", "Invalid Date", JOptionPane.WARNING_MESSAGE);
                        return false;
                    }

                    int dayHallId = resolveHallIdForDate(data, targetDate);
                    String dayVenue = resolveVenueForDate(data, targetDate);
                    int[] hours = resolveHoursForDate(data, targetDate);
                    int sHour = hours[0];
                    int eHour = hours[1];

                    try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                        checkPs.setInt(1, dayHallId);
                        checkPs.setDate(2, Date.valueOf(targetDate));
                        try (ResultSet rs = checkPs.executeQuery()) {
                            while (rs.next()) {
                                int existingStart = rs.getInt("start_hour");
                                int existingEnd = rs.getInt("end_hour");
                                int blockedEnd = Math.min(24, existingEnd + safeBuffer);
                                if (sHour < blockedEnd && eHour > existingStart) {
                                    conn.rollback();
                                    conn.setAutoCommit(previousAutoCommit);
                                    JOptionPane.showMessageDialog(
                                            parent,
                                            "Booking blocked: " + dayVenue + " (#" + dayHallId + ") on " + targetDate
                                                    + " already has a booking from " + formatHour(existingStart)
                                                    + " to " + formatHour(existingEnd)
                                                    + " (prep until " + formatHour(blockedEnd) + ").",
                                            "Duplicate / Overlapping Booking Blocked",
                                            JOptionPane.WARNING_MESSAGE
                                    );
                                    return false;
                                }
                            }
                        }
                    }
                }

                int totalInserted = 0;
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    for (LocalDate targetDate : bookingDates) {
                        int dayHallId = resolveHallIdForDate(data, targetDate);
                        String dayVenue = resolveVenueForDate(data, targetDate);
                        int[] hours = resolveHoursForDate(data, targetDate);
                        int sHour = hours[0];
                        int eHour = hours[1];

                        ps.setString(1, safeText(data.clientName, "Walk-in Client"));
                        ps.setString(2, safeText(data.phoneNumber, "N/A"));
                        ps.setString(3, safeText(data.eventType, "General Event"));
                        ps.setInt(4, q.guests);
                        ps.setInt(5, q.days);
                        ps.setDate(6, Date.valueOf(targetDate));
                        ps.setInt(7, sHour);
                        ps.setInt(8, eHour);
                        ps.setInt(9, dayHallId);
                        ps.setString(10, dayVenue);
                        ps.setInt(11, Math.max(0, data.venueCapacity));
                        ps.setBigDecimal(12, perRowVenueCost);
                        ps.setString(13, safeText(data.selectedEquipment, "None"));
                        ps.setString(14, safeText(data.cateringPackage, "None"));
                        ps.setBigDecimal(15, perRowEquipmentCost);
                        ps.setBigDecimal(16, perRowGrandTotal);

                        totalInserted += ps.executeUpdate();
                    }
                }

                conn.commit();
                conn.setAutoCommit(previousAutoCommit);

                if (totalInserted > 0) {
                    JOptionPane.showMessageDialog(
                            parent,
                            "Booking saved (" + totalInserted + " day record(s) with event_date populated)! Total: "
                                    + String.format("%,d RWF", q.grandTotal),
                            "Saved to Database",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    return true;
                }
            } catch (SQLException innerEx) {
                try {
                    conn.rollback();
                    conn.setAutoCommit(previousAutoCommit);
                } catch (SQLException ignored) {
                }
                throw innerEx;
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Failed to save booking: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
        return false;
    }

    public void showAndPrintReceipt(Component parent, BookingData data) {
        if (data == null) {
            JOptionPane.showMessageDialog(parent, "No booking receipt available.", "EVENTPRO Receipt", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        QuoteBreakdown q = PricingCalculator.calculate(data);
        String receiptText = buildReceiptText(data, q);

        JTextArea receiptArea = new JTextArea(receiptText);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptArea.setEditable(false);
        receiptArea.setBackground(new Color(255, 253, 245));
        receiptArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JScrollPane scrollPane = new JScrollPane(receiptArea);
        scrollPane.setPreferredSize(new Dimension(460, 420));

        Object[] options = {"Print Hard Copy", "Close"};
        int choice = JOptionPane.showOptionDialog(
                parent, scrollPane, "Booking Receipt - EVENTPRO",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[0]
        );

        if (choice == 0) {
            try {
                boolean done = receiptArea.print(
                        new MessageFormat("EVENTPRO Kigali - Official Receipt"),
                        new MessageFormat("Page {0}"),
                        true, null, null, true
                );
                JOptionPane.showMessageDialog(
                        parent,
                        done ? "Receipt sent to printer successfully." : "Print job was cancelled.",
                        "Print Status",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(parent, "Unable to print: " + ex.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public String buildReceiptText(BookingData data, QuoteBreakdown q) {
        StringBuilder scheduleLines = new StringBuilder();
        if (data != null && data.dailyHourRanges != null && !data.dailyHourRanges.isEmpty()) {
            for (Map.Entry<LocalDate, int[]> entry : data.dailyHourRanges.entrySet()) {
                int s = entry.getValue()[0];
                int e = entry.getValue()[1];
                int nextFree = Math.min(24, e + Math.max(1, data.bufferHours));
                String dayHall = resolveVenueForDate(data, entry.getKey());
                scheduleLines.append(String.format(
                        "  - %s [%s] : %s - %s (Prep until %s)%n",
                        entry.getKey(),
                        dayHall,
                        formatHour(s),
                        formatHour(e),
                        formatHour(nextFree)
                ));
            }
        } else if (data != null && data.eventDate != null) {
            int nextFree = Math.min(24, data.endHour + Math.max(1, data.bufferHours));
            scheduleLines.append(String.format(
                    "  - %s : %s - %s (Prep until %s)%n",
                    data.eventDate,
                    formatHour(data.startHour),
                    formatHour(data.endHour),
                    formatHour(nextFree)
            ));
        } else {
            scheduleLines.append(String.format(
                    "  - %s : %s - %s%n",
                    LocalDate.now(),
                    formatHour(data != null ? data.startHour : 9),
                    formatHour(data != null ? data.endHour : 17)
            ));
        }

        return String.format(
                "==========================================%n" +
                "              EVENTPRO KIGALI             %n" +
                "           OFFICIAL BOOKING RECEIPT       %n" +
                "==========================================%n" +
                "Client   : %s%n" +
                "Event    : %s%n" +
                "Venue    : %s (%s)%n" +
                "Guests   : %d   |   Days: %d%n" +
                "Schedule (1-hr prep buffer after event):%n" +
                "%s" +
                "------------------------------------------%n" +
                "Venue Total     : %,14d RWF%n" +
                "Equipment Total : %,14d RWF%n" +
                "Catering (%s): %,10d RWF%n" +
                "Overtime (%dh)  : %,14d RWF%n" +
                "Discount        : -%,13d RWF%n" +
                "------------------------------------------%n" +
                "GRAND TOTAL     : %,14d RWF%n" +
                "Deposit (40%%)   : %,14d RWF%n" +
                "Balance Due     : %,14d RWF%n" +
                "==========================================%n" +
                "   Thank you for booking with EVENTPRO!   %n" +
                "==========================================",
                safeText(data != null ? data.clientName : null, "Walk-in Client"),
                safeText(data != null ? data.eventType : null, "General Event"),
                safeText(data != null ? data.venueName : null, "Selected Hall"),
                safeText(data != null ? data.seatingLayout : null, "Standard"),
                q.guests, q.days,
                scheduleLines.toString(),
                q.venueTotal, q.equipmentTotal,
                safeText(data != null ? data.cateringPackage : null, "None"), q.cateringTotal,
                q.otHours, q.overtimeTotal,
                q.discountAmount, q.grandTotal,
                q.depositDue, q.balanceDue
        );
    }

    private String safeText(String value, String fallback) {
        return (value == null || value.trim().isEmpty()) ? fallback : value.trim();
    }
}