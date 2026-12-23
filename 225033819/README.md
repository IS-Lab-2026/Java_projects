# ParkEase — Parking Management System

**ParkEase** is a Java Swing desktop application built in **Apache NetBeans** with **Maven** and **MySQL** (`parkease_db`) for managing parking operations, vehicle check-ins/check-outs, slot availability, revenue tracking, and attendant authentication.

---

## Features

- **Attendant Authentication (`loginframe.java`)**
  - Unified **Login** and **Register** portal styled with the ParkEase navy/slate theme.
  - Backed by the MySQL `users` table (`DatabaseConnection`) and Java `Preferences` API.
  - First-time registration opens `maindashboardframe` directly; subsequent launches prompt for sign-in first.
- **Main Dashboard (`maindashboardframe.java`)**
  - Live statistics pulled from MySQL: **Available Slots** (out of 500), **Parked Vehicles**, and **Today's Revenue (RWF)**.
  - Displays the signed-in attendant's name in the header.
  - Navigation sidebar for Dashboard Overview, Park Vehicle, Remove Vehicle, View Vehicles, Search Vehicles, Exit, and Logout.
- **Overview Dashboard (`dashboardframe.java`)**
  - Summary cards for **Total Parked**, **Available Slots**, and **Active Sessions** alongside a live **Lot Occupancy** progress bar.
  - Includes **Refresh** and **Back** controls that cleanly return to `maindashboardframe` without duplicating windows.
- **Park New Vehicle (`parkvehicleframe.java`)**
  - Registers vehicles with plate number, owner name, vehicle type (`Car`, `Motorcycle`, `SUV`, `Truck`, `BUS`), and auto-filtered available slots (`CAR_001`, `MOTO_001`, etc.).
  - Validates against duplicate active plates and occupied slots.
- **Remove / Check Out Vehicle (`removevehicleframe.java`)**
  - Searches active vehicles by **Plate Number** or **Slot Number**.
  - Calculates parking duration and total fee in **RWF**, updates the database on check-out, and displays a receipt summary.
- **View & Search Vehicles**
  - `viewvehiclesframe.java` and `searchvehiclesframe.java` for browsing and filtering parking records.

---

## Parking Tariff Rates (RWF)

| Duration | Fee (RWF) |
| :--- | :--- |
| **0 – 1 hour** | 500 RWF |
| **> 1 – 3 hours** | 1,200 RWF |
| **> 3 – 6 hours** | 2,000 RWF |
| **> 6 – 24 hours** | 3,500 RWF |
| **Multi-day** | 3,500 RWF per full 24-hour day + tiered fee for remaining time |

---

## Project Structure

```text
parking/
└── src/main/java/com/mycompany/parking/
    ├── Parking.java                # Application entry point (launches loginframe)
    ├── loginframe.java             # Login & Register portal
    ├── maindashboardframe.java     # Main navigation hub & live KPI cards
    ├── dashboardframe.java         # Detailed slot occupancy overview
    ├── parkvehicleframe.java       # Vehicle check-in form
    ├── removevehicleframe.java     # Vehicle check-out & fee calculation
    ├── viewvehiclesframe.java      # View parked/historical vehicles
    ├── searchvehiclesframe.java    # Search vehicles
    ├── ParkingDAO.java             # Data access layer for parking operations
    ├── DatabaseConnection.java     # MySQL JDBC connection helper
    └── DatabaseCon.java            # Database utility class
```

---

## Prerequisites

- **Java JDK** (JDK 17+ recommended)
- **Apache NetBeans IDE** (with Maven support)
- **MySQL / MariaDB Server** (e.g., via XAMPP / phpMyAdmin)

---

## Database Setup (`parkease_db`)

1. Start **MySQL** in XAMPP (or your local MySQL server).
2. Open **phpMyAdmin** (`http://localhost/phpmyadmin`).
3. Create or select the database named **`parkease_db`**.
4. Create the **`users`** table (if not already present):

```sql
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

5. Ensure the **`parking_sessions`** table exists with columns:
   `id`, `plate_number`, `owner_name`, `vehicle_type`, `slot_number`, `time_in`, `time_out`, `amount_paid`, `status`.
6. Verify your JDBC connection URL, username, and password in `DatabaseConnection.java` match your local MySQL setup.

---

## How to Run

1. Open the **`parking`** Maven project in **Apache NetBeans IDE**.
2. Right-click the project and select **Properties → Run**.
3. Set **Main Class** to:
   ```text
   com.mycompany.parking.Parking
   ```
4. Build and run the project (**F6** or green Run button).
5. On first run, register a new attendant account to go directly to the dashboard. On future runs, sign in with your registered credentials.

---

## Window Lifecycle Notes

- Sub-frames (`dashboardframe`, `parkvehicleframe`, `removevehicleframe`) accept a `parentFrame` reference (`maindashboardframe`), use `DISPOSE_ON_CLOSE`, and implement a `WindowAdapter` (`windowClosing`) handler so clicking **Back** or closing the window with **X** returns to the single existing `maindashboardframe` instance.
- Clicking **Logout** (`jButton7`) in `maindashboardframe` closes the dashboard and returns to `loginframe` in **Sign In** mode.
- Clicking **Exit** (`jButton6`) terminates the application.
