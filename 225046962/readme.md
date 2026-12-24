
# EVENTPRO Kigali — Event & Equipment Booking System

**Author:** TUYIZERE Jean D Amour  
**Institution:** University of Rwanda — College of Science and Technology (CST), School of ICT  
**Tech Stack:** Java (JDK 25), Java Swing (Apache NetBeans 25), MySQL, JDBC (MySQL Connector/J)

---

## Overview

EVENTPRO Kigali is a desktop event and equipment booking management system designed to streamline multi-day event scheduling across multiple venue halls. It combines a guided Swing wizard interface with strict database-level concurrency control to prevent double-booking.

### Core Design Principle
The system separates **flexible user scheduling** from **strict hall-level enforcement**:
- **Flexible Selection:** Users can select dates and hour ranges freely in Step 1 without stale cross-hall UI lockouts.
- **Strict Hall Validation:** Availability is strictly verified per `hall_id` (`1`–`4`), `event_date`, and overlapping `start_hour`/`end_hour` windows (plus a 1-hour preparation buffer) before advancing and again inside a MySQL transaction when saving.
- **Atomic Multi-Day Bookings:** Multi-day events are saved inside a single database transaction. If any day conflicts with an existing `CONFIRMED` or unexpired `PENDING` booking, the entire transaction rolls back so partial bookings are never stored.

---

## Prerequisites

- **Java Development Kit (JDK):** JDK 17 or later (developed on JDK 25)
- **IDE:** Apache NetBeans 25 (or any Maven/Ant-compatible Java IDE)
- **Database:** MySQL Server (e.g., via XAMPP, WAMP, or standalone MySQL)
- **Driver:** MySQL Connector/J (added to project libraries)

---

## Project Structure

```text
com.mycompany.eventpro
├── controller/
│   ├── BookingController.java      # Core scheduling, conflict checks, transactions & receipts
│   ├── BookingConflictChecker.java # Venue name normalization & conflict slot queries
│   └── DBConnection.java           # MySQL JDBC connection provider
├── model/
│   ├── BookingData.java            # Shared booking state & hall_id resolution across screens
│   └── PricingCalculator.java      # Computes venue, equipment, catering, overtime & totals
└── view/
    ├── Login.java                  # Entry / authentication screen
    ├── MainDashboard.java          # Navigation shell holding shared BookingData
    ├── Event_Profile.java          # Step 1: Client info, phone validation, dates & hours
    ├── VenueCapacityFrame.java     # Step 2: Hall selection, capacity bar & live status badges
    └── EquipmentCateringFrame.java # Step 3: Equipment, catering & quote/save flow
