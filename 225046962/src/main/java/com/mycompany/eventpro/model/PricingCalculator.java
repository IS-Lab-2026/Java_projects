package com.mycompany.eventpro.model;

public class PricingCalculator {

    public static class QuoteBreakdown {
        public final int days;
        public final int guests;
        public final int otHours;
        public final long venueTotal;
        public final long equipmentTotal;
        public final long cateringTotal;
        public final long overtimeTotal;
        public final long discountAmount;
        public final long grandTotal;
        public final long depositDue;
        public final long balanceDue;

        public QuoteBreakdown(int days, int guests, int otHours,
                              long venueTotal, long equipmentTotal, long cateringTotal,
                              long overtimeTotal, long discountAmount, long grandTotal,
                              long depositDue, long balanceDue) {
            this.days = days;
            this.guests = guests;
            this.otHours = otHours;
            this.venueTotal = venueTotal;
            this.equipmentTotal = equipmentTotal;
            this.cateringTotal = cateringTotal;
            this.overtimeTotal = overtimeTotal;
            this.discountAmount = discountAmount;
            this.grandTotal = grandTotal;
            this.depositDue = depositDue;
            this.balanceDue = balanceDue;
        }
    }

    public static QuoteBreakdown calculate(BookingData data) {
        int days = Math.max(1, data.durationDays > 0 ? data.durationDays : data.eventDays);
        int guests = Math.max(0, data.expectedGuests);
        int otHours = Math.max(0, data.overtimeHours);

        long venueTotal = Math.round(data.venueDailyRate * days);
        long equipmentTotal = Math.round(data.equipmentTotal > 0 ? data.equipmentTotal : data.equipmentCost);
        long cateringTotal = Math.round(data.cateringPerGuest * guests);
        long overtimeTotal = otHours * 25_000L;

        long rawSubtotal = venueTotal + equipmentTotal + cateringTotal + overtimeTotal;
        long discountAmount = (rawSubtotal >= 1_000_000L) ? Math.round(rawSubtotal * 0.10) : 0L;
        long grandTotal = Math.max(0L, rawSubtotal - discountAmount);
        long depositDue = Math.round(grandTotal * 0.40);
        long balanceDue = grandTotal - depositDue;

        return new QuoteBreakdown(
                days, guests, otHours,
                venueTotal, equipmentTotal, cateringTotal,
                overtimeTotal, discountAmount, grandTotal,
                depositDue, balanceDue
        );
    }
}