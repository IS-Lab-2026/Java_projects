 MUDI CLINIC — Appointment & Records Management System

 Project Overview

MUDI CLINIC is a desktop clinic management application designed to modernize patient record keeping, doctor scheduling, and appointment booking for a community clinic. It replaces lost paper files and manual booking sheets with a centralized, role-based system that enforces strict 4-day doctor schedules and prevents double-booking at the database level.

Core Design Principle

The system separates clinic staff scheduling from strict doctor availability and treatment tracking.

Prerequisites

-Java Development Kit (JDK):JDK 17 or later (developed on JDK 25)
-IDE:Apache NetBeans 25 (or any Maven-compatible Java IDE)
-Database: MySQL Server (via XAMPP)
-Driver:MySQL Connector/J (`com.mysql:mysql-connector-j:8.3.0`)
-UI Library:FlatLaf (`com.formdev:flatlaf:3.4.1`)

 Database Setup (XAMPP MySQL)

1. Start XAMPP and ensure the **MySQL** module is running.
2. Open `http://localhost/phpmyadmin`.
3. Import the SQL seed script to create the `mudi_clinic` database with 7 tables:
   - `departments`
   - `doctors`
   - `doctor_availability`
   - `users`
   - `patients`
   - `appointments`
   - `medical_records`



Main Features:

Clinic Staff
-Dashboard Overview: Live KPI cards (Total Patients, Total Doctors, Today's Appointments, Completed Appointments) and today's schedule.
-Patient Management: Register new patients, view records, delete patients (blocked if linked appointments exist).
-Doctors & Availability: View the 4 doctors and a color-coded weekly availability grid (green = working, gray = OFF).
-Smart Appointment Booking:Select patient → illness/department → auto-suggested doctor → date → free time slots only.
-Reports: Doctor workload statistics.

-Doctor
- My Appointments: View only appointments assigned to the logged-in doctor.
- Consultation Form: View patient medical history, enter diagnosis, treatment, notes, and mark outcome (`TREATED`, `REFERRED`, `NO_SHOW`, `FOLLOW_UP`).

- Security
- SHA-256 password hashing (`PasswordUtil`)
- Role validation on login (prevents staff/doctor role mismatch)


How to Run

1. Start XAMPP MySQL and ensure the `mudi_clinic` database is imported.
2. Open the project in Apache NetBeans.
3. Ensure `pom.xml` includes the MySQL Connector/J and FlatLaf dependencies.
4. Open `Main.java` and click Run File.

