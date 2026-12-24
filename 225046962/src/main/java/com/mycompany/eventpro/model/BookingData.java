package com.mycompany.eventpro.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author D amour
 */
public class BookingData {

    public String clientName;
    public String phoneNumber;
    public String eventType;
    public int expectedGuests;
    public int eventDays;

    // Date & per-day schedule support (2026 - 2030)
    public List<LocalDate> selectedEventDates = new ArrayList<>();
    public Map<LocalDate, int[]> dailyHourRanges = new LinkedHashMap<>();
    public LocalDate eventDate;
    public int startHour = 9;
    public int endHour = 17;
    public int bufferHours = 1; // 1-hour prep buffer after each event

    // Step 2 & Step 3 fields (populated in later frames)
    public int hallId = 1;
    public String venueName = "Small Hall";
    public int venueCapacity;
    public double venueCost;
    public String selectedEquipment;
    public double equipmentCost;

    public int extraMicrophones;
    public int overtimeHours;
    public String cateringTier;
    public double cateringCost;

    public String venueTier = "";
    public int venueMaxCapacity = 0;
    public double venueDailyRate = 0.0;
    public String seatingLayout = "Theater";
    public double equipmentTotal;
    public String cateringPackage;
    public int durationDays;
    public int cateringPerGuest;
    public String loggedInUser = "Guest";
    public String userRole = "Guest"; // "Admin", "Staff", or "Guest"

    @Deprecated
    public Map<LocalDate, int[]> dailyHourRange = dailyHourRanges;
    public Map<LocalDate, String> dailyVenues = new LinkedHashMap<>();
    public Map<LocalDate, Integer> dailyHallIds = new LinkedHashMap<>();
    public int days;

    public static int resolveHallId(BookingData data, LocalDate date) {
        if (data != null) {
            int dayId = data.getHallIdForDate(date);
            if (dayId >= 1 && dayId <= 4) {
                return dayId;
            }
            if (data.hallId >= 1 && data.hallId <= 4) {
                return data.hallId;
            }
            String venue = data.getVenueForDate(date);
            if (venue != null) {
                String v = venue.toLowerCase();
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
            }
        }
        return 1; // Default: Small Hall
    }

    public String getVenueForDate(LocalDate date) {
        if (date != null && dailyVenues != null && dailyVenues.containsKey(date)) {
            String v = dailyVenues.get(date);
            if (v != null && !v.isBlank()) {
                return v;
            }
        }
        return (this.venueName != null && !this.venueName.isBlank()) ? this.venueName : "Small Hall";
    }

    public int getHallIdForDate(LocalDate date) {
        if (date != null && dailyHallIds != null && dailyHallIds.containsKey(date)) {
            Integer id = dailyHallIds.get(date);
            if (id != null && id >= 1 && id <= 4) {
                return id;
            }
        }
        return (this.hallId >= 1 && this.hallId <= 4) ? this.hallId : 1;
    }

    public void setHallForDate(LocalDate date, int hallId, String venueName) {
        int validHallId = (hallId >= 1 && hallId <= 4) ? hallId : 1;
        this.hallId = validHallId;
        if (venueName != null && !venueName.isBlank()) {
            this.venueName = venueName;
        }
        if (date != null) {
            if (dailyHallIds == null) {
                dailyHallIds = new LinkedHashMap<>();
            }
            if (dailyVenues == null) {
                dailyVenues = new LinkedHashMap<>();
            }
            dailyHallIds.put(date, validHallId);
            if (venueName != null && !venueName.isBlank()) {
                dailyVenues.put(date, venueName);
            }
        }
    }

    public void clearHallSelection() {
        this.hallId = 1;
        this.venueName = "Small Hall";
        if (dailyHallIds != null) {
            dailyHallIds.clear();
        }
        if (dailyVenues != null) {
            dailyVenues.clear();
        }
    }

    public int[] getHoursForDate(LocalDate date) {
        Map<LocalDate, int[]> source = (dailyHourRanges != null && !dailyHourRanges.isEmpty())
                ? dailyHourRanges
                : dailyHourRange;
        if (date != null && source != null && source.containsKey(date)) {
            int[] range = source.get(date);
            if (range != null && range.length >= 2) {
                return range;
            }
        }
        return new int[]{this.startHour, this.endHour};
    }
}