# Transport Booking System (`com.mycompany.transport`)

A Java Swing desktop application built in Apache NetBeans and backed by MySQL (`transport_booking_db`) for managing transport bookings, payments, routes, vehicles, and role-based access control.

## Features

* **Authentication & Session Management (`LoginHandler.java`, `AppContext.java`, `registerform.java`, `template.java`)**
  * User registration and login against the `users` table with role normalization (`Admin`, `Driver`, `Passenger`).
  * Centralized session tracking (`username`, `role`) and frame navigation/cleanup on logout via `clearSession()`.
* **Dashboard (`dashboard.java`)**
  * Displays overview counters (Total Bookings, Total Vehicles, Total Payments), quick actions, and role-restricted navigation.
  * Conditionally shows and guards **Booked Passengers** for **Admin** accounts.
* **Transport Booking (`bookingform.java`, `mybookings.java`)**
  * Supports route/vehicle search, fare calculation in RWF, flexible date/time parsing, and persistence into `transport_booking_db.bookings` (`booking_code`, `user_id`, `route_id`, `vehicle_id`, `passenger_name`, `phone_number`, `transport_type`, `vehicle_label`, `departure`, `destination`, `travel_date`, `travel_time`, `passenger_count`, `total_price_rwf`, `status`).
* **Payments (`paymentform.java`)**
  * Handles payment method selection (`Bank`, `Bank Card`, `MoMo` mapped to `Mobile Money`), status updates (`Pending` to `Paid`), and persistence into `transport_booking_db.payments` (`payment_reference`, `booking_id`, `user_id`, `amount_rwf`, `payment_method`, `status`).
* **Admin Booked Passengers (`bookedform.java`)**
  * Admin-only view listing all bookings with live search, status filtering, refresh, and status updates (`Confirmed`, `Pending`, `Cancelled`).
* **Fleet & Route Management (`vehicleform.java`, `routeform.java`)**
  * Vehicle and route screens integrated into role-based dashboard navigation.

## Project Structure

```text
transport/
└── src/main/java/com/mycompany/transport/
    ├── AppContext.java
    ├── DatabaseConnection.java
    ├── LoginHandler.java
    ├── Transport.java
    ├── bookedform.java
    ├── bookingform.java
    ├── dashboard.java
    ├── mybookings.java
    ├── paymentform.java
    ├── registerform.java
    ├── routeform.java
    ├── template.java
    └── vehicleform.java
```

## Prerequisites

* **JDK** (configured in NetBeans, e.g., JDK 25)
* **Apache NetBeans IDE** (with Maven/Ant project support)
* **MySQL / XAMPP** running locally on `localhost:3306`
* **MySQL Connector/J** on the project classpath (e.g., `mysql-connector-j-9.1.0.jar`)

## Setup & Run

1. **Start MySQL** (via XAMPP Control Panel) and ensure the `transport_booking_db` database exists with `users`, `bookings`, `payments`, `routes`, `vehicles`, and `drivers` tables.
2. **Verify `DatabaseConnection.java`** points to `jdbc:mysql://localhost:3306/transport_booking_db` with your local credentials.
3. **Open in NetBeans**, ensure each class is in its matching `.java` file (especially `LoginHandler.java` and `bookedform.java`), and press **Ctrl + Shift + S** to save all files.
4. **Clean and Build** the `transport` project, then run from your login/entry form (`template` / `Transport`) to test role-based flows.

## Role Access Notes

* **Admin:** Full access across dashboard modules, including **Booked Passengers** (`bookedform.java`).
* **Passenger:** Booking, own bookings, and payments; **Booked Passengers** is hidden and blocked.
* **Driver:** Limited to assigned fleet/route views; **Booked Passengers** is hidden and blocked.
