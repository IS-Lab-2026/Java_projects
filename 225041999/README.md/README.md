# Umutungo Land Payment & Record Tracker

- **Student Reg:** 225041999
- **Stack:** Java (Maven), Swing, JDBC, MySQL (`umutungo_db`)

## Features
- Home dashboard with live portfolio summary and DB status
- Plot registration, payment recording, installment history viewer, and transactional delete
- Atomic balance and `ACTIVE` / `COMPLETED` status updates

## Setup
1. Run `schema.sql` in MySQL to create `umutungo_db`, `plots`, and `installments`.
2. Configure `UMUTUNGO_DB_PASSWORD` (or your local JDBC settings in `config/DatabaseConnection.java`).
3. Open in Apache NetBeans and run `com.mycompany.umutungolandtracker.SimpleLandTracker` (or your chosen entry class).
