# Waste Management System

A desktop/database application built to streamline waste collection, sorting, recycling tracking, pickup scheduling, and role-based administration using Java Swing and MySQL (`waste_management_db`).

## Features

* **Authentication & Role-Based Access Control**
  * Secure user registration and login backed by the `users` table.
  * Supports distinct roles (`Admin`, `Collector`/`Driver`, `Resident`/`Citizen`) with tailored dashboard access and session management.
* **Admin Dashboard**
  * Displays real-time summary metrics including Total Pickup Requests, Completed Collections, Active Collectors/Vehicles, and Total Payments/Fees.
  * Quick navigation to manage residents, waste schedules, collection zones, and reports.
* **Waste Pickup Scheduling & Requests**
  * Allows residents to request waste collection by selecting waste category (e.g., Organic, Plastic, Recyclable, Hazardous, General), pickup address/zone, preferred date/time, and estimated weight/volume.
  * Tracks request status (`Pending`, `Assigned`, `In Progress`, `Collected`, `Cancelled`).
* **Collection & Route Management**
  * Enables admins to assign collectors and trucks/vehicles to specific zones and pickup schedules.
  * Allows collectors/drivers to view assigned tasks and mark collections as completed.
* **Payments & Billing**
  * Records waste collection service fees and payment statuses (`Pending`, `Paid`) supporting methods such as `Mobile Money`, `Bank`, and `Cash`.
* **Reports & History**
  * Tracks waste collection history, recycling volumes, and completed pickup records for auditing and environmental reporting.

## Suggested Project Structure

```text
waste-management-system/
└── src/main/java/com/mycompany/wastemanagement/
    ├── AppContext.java
    ├── DatabaseConnection.java
    ├── LoginHandler.java
    ├── loginform.java
    ├── registerform.java
    ├── dashboard.java
    ├── pickupform.java
    ├── mypickups.java
    ├── collectorsform.java
    ├── vehiclesform.java
    ├── zonesform.java
    ├── paymentform.java
    └── reportsform.java
```

## Prerequisites

* **JDK** (e.g., JDK 17, 21, or 25 configured in your IDE)
* **Apache NetBeans IDE** (or IntelliJ IDEA / Eclipse)
* **MySQL / XAMPP** running locally on `localhost:3306`
* **MySQL Connector/J** added to the project dependencies/classpath

## Database Overview (`waste_management_db`)

* `users` — Stores user credentials, contact details, and roles (`Admin`, `Collector`, `Resident`).
* `zones` — Collection areas, sectors, or routes.
* `vehicles` — Collection trucks and their availability/capacity.
* `pickup_requests` — Resident requests with waste type, location, scheduled date/time, and status.
* `collections` — Completed pickup logs, actual waste weight, and assigned collector/vehicle.
* `payments` — Billing records, amount, payment method, reference, and status.

## Setup & Run

1. **Start MySQL** (via XAMPP Control Panel) and create the `waste_management_db` database along with the required tables.
2. **Configure `DatabaseConnection.java`** to point to `jdbc:mysql://localhost:3306/waste_management_db` with your local MySQL username and password.
3. **Open the project in NetBeans** and verify the MySQL Connector/J JAR is included in the project dependencies.
4. **Clean and Build** the project, then run the main entry/login form to test Resident, Collector, and Admin workflows.

## Role Access Notes

* **Admin:** Full access to all modules, including user management, collector/vehicle assignment, pickup approvals, payments, and reports.
* **Resident:** Can submit waste pickup requests, view personal request history, and make/view payments.
* **Collector / Driver:** Limited to viewing assigned collection routes/zones and updating pickup statuses.
