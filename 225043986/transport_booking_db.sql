-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 24, 2026 at 03:42 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `transport_booking_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `bookings`
--

CREATE TABLE `bookings` (
  `booking_id` int(11) NOT NULL,
  `booking_code` varchar(30) NOT NULL,
  `user_id` int(11) NOT NULL,
  `route_id` int(11) DEFAULT NULL,
  `vehicle_id` int(11) DEFAULT NULL,
  `passenger_name` varchar(120) NOT NULL,
  `phone_number` varchar(30) NOT NULL,
  `transport_type` enum('Bus','Van','Taxi','Motorcycle') NOT NULL,
  `vehicle_label` varchar(80) DEFAULT NULL,
  `departure` varchar(80) NOT NULL,
  `destination` varchar(80) NOT NULL,
  `travel_date` date NOT NULL,
  `travel_time` time DEFAULT NULL,
  `passenger_count` int(11) NOT NULL DEFAULT 1,
  `total_price_rwf` decimal(12,2) NOT NULL DEFAULT 0.00,
  `status` enum('Pending','Confirmed','Cancelled') NOT NULL DEFAULT 'Pending',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `bookings`
--

INSERT INTO `bookings` (`booking_id`, `booking_code`, `user_id`, `route_id`, `vehicle_id`, `passenger_name`, `phone_number`, `transport_type`, `vehicle_label`, `departure`, `destination`, `travel_date`, `travel_time`, `passenger_count`, `total_price_rwf`, `status`, `created_at`) VALUES
(1, 'BK-101', 1, 1, 1, 'Transport Passenger', '+250780000000', 'Bus', 'Bus (BUS-01)', 'Kigali', 'Huye', '2026-12-23', '07:30:00', 1, 4500.00, 'Confirmed', '2026-12-21 09:50:21'),
(2, 'BK-102', 1, 2, 2, 'Transport Passenger', '+250780000000', 'Van', 'Van (VAN-04)', 'Kigali', 'Musanze', '2026-12-25', '08:00:00', 1, 3500.00, 'Pending', '2026-12-21 09:50:21'),
(3, 'BK-84090', 1, 1, 1, 'sano', '0798507290', 'Bus', 'Bus (BUS-01)', 'Kigali', 'Huye', '2026-12-24', '10:30:00', 4, 18000.00, 'Confirmed', '2026-12-22 12:54:44'),
(4, 'BK-594268', 1, 1, 1, 'sano angelo', '0798507290', 'Bus', 'Bus (BUS-01)', 'Kigali', 'Huye', '2026-12-24', '10:30:00', 4, 18000.00, 'Confirmed', '2026-12-22 13:03:14');

-- --------------------------------------------------------

--
-- Table structure for table `drivers`
--

CREATE TABLE `drivers` (
  `driver_id` int(11) NOT NULL,
  `user_id` int(11) DEFAULT NULL,
  `full_name` varchar(120) NOT NULL,
  `phone_number` varchar(30) NOT NULL,
  `license_number` varchar(60) NOT NULL,
  `status` enum('Available','On Trip','Inactive') NOT NULL DEFAULT 'Available'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `drivers`
--

INSERT INTO `drivers` (`driver_id`, `user_id`, `full_name`, `phone_number`, `license_number`, `status`) VALUES
(1, NULL, 'Jean Claude Habimana', '+250788111222', 'DRV-RW-001', 'Available'),
(2, NULL, 'Eric Mugisha', '+250788333444', 'DRV-RW-002', 'Available');

-- --------------------------------------------------------

--
-- Table structure for table `payments`
--

CREATE TABLE `payments` (
  `payment_id` int(11) NOT NULL,
  `payment_reference` varchar(40) NOT NULL,
  `booking_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `amount_rwf` decimal(12,2) NOT NULL DEFAULT 0.00,
  `payment_method` enum('Mobile Money','Card','Cash','Bank Transfer') NOT NULL DEFAULT 'Mobile Money',
  `status` enum('Pending','Paid','Failed','Refunded') NOT NULL DEFAULT 'Pending',
  `paid_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `payments`
--

INSERT INTO `payments` (`payment_id`, `payment_reference`, `booking_id`, `user_id`, `amount_rwf`, `payment_method`, `status`, `paid_at`) VALUES
(1, 'PAY-201', 1, 1, 4500.00, 'Mobile Money', 'Paid', '2026-12-21 09:50:21'),
(2, '0798507290', 4, 1, 18000.00, 'Mobile Money', 'Paid', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `routes`
--

CREATE TABLE `routes` (
  `route_id` int(11) NOT NULL,
  `departure` varchar(80) NOT NULL,
  `destination` varchar(80) NOT NULL,
  `distance_km` decimal(6,2) NOT NULL DEFAULT 0.00,
  `departure_time` time DEFAULT NULL,
  `fare_rwf` decimal(12,2) NOT NULL DEFAULT 0.00,
  `status` enum('Active','Inactive') NOT NULL DEFAULT 'Active'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `routes`
--

INSERT INTO `routes` (`route_id`, `departure`, `destination`, `distance_km`, `departure_time`, `fare_rwf`, `status`) VALUES
(1, 'Kigali', 'Huye', 132.00, '07:30:00', 4500.00, 'Active'),
(2, 'Kigali', 'Musanze', 116.00, '08:00:00', 3500.00, 'Active'),
(3, 'Kigali', 'Rubavu', 155.00, '06:45:00', 6000.00, 'Active'),
(4, 'Kigali', 'Muhanga', 50.00, '09:00:00', 2200.00, 'Active'),
(5, 'Kigali', 'Gikondo', 8.50, '07:00:00', 1500.00, 'Active'),
(6, 'Huye', 'Rusizi', 115.00, '10:30:00', 5500.00, 'Active');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` int(11) NOT NULL,
  `username` varchar(60) NOT NULL,
  `full_name` varchar(120) NOT NULL,
  `email` varchar(120) NOT NULL,
  `phone_number` varchar(30) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role` enum('Passenger','Driver','Admin') NOT NULL DEFAULT 'Passenger',
  `address` varchar(200) DEFAULT 'Kigali, Rwanda',
  `preferred_departure` varchar(80) DEFAULT 'Kigali',
  `preferred_transport` varchar(40) DEFAULT 'Bus',
  `preferred_payment_method` varchar(40) DEFAULT 'Mobile Money',
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `username`, `full_name`, `email`, `phone_number`, `password_hash`, `role`, `address`, `preferred_departure`, `preferred_transport`, `preferred_payment_method`, `is_active`, `created_at`) VALUES
(1, 'User', 'Transport Passenger', 'user@example.com', '+250780000000', 'password123', 'Passenger', 'Kigali, Rwanda', 'Kigali', 'Bus', 'Mobile Money', 1, '2026-12-21 09:50:21'),
(2, 'admin', 'System Administrator', 'admin@transport.rw', '+250788000001', 'admin123', 'Admin', 'Gikondo, Kigali', 'Kigali', 'Bus', 'Bank Transfer', 1, '2026-12-21 09:50:21'),
(4, 'gashumba.nadia', 'gashumba nadia', 'nadia@gmail.com', 'N/A', '1234', 'Driver', 'Kigali, Rwanda', 'Kigali', 'Bus', 'Mobile Money', 1, '2026-12-21 12:39:21'),
(5, 'isimbi.teta', 'isimbi teta', 'teta@gmail.com', 'N/A', '1234', 'Admin', 'Kigali, Rwanda', 'Kigali', 'Bus', 'Mobile Money', 1, '2026-12-21 12:43:31'),
(6, 'sano.angelo', 'sano angelo', 'sano@gmail.com', 'N/A', '1234', 'Passenger', 'Kigali, Rwanda', 'Kigali', 'Bus', 'Mobile Money', 1, '2026-12-21 13:21:43'),
(7, 'kaliza.pamelle', 'kaliza pamelle', 'kaliza', 'N/A', '1234', 'Admin', 'Kigali, Rwanda', 'Kigali', 'Bus', 'Mobile Money', 1, '2026-12-22 13:04:52');

-- --------------------------------------------------------

--
-- Table structure for table `vehicles`
--

CREATE TABLE `vehicles` (
  `vehicle_id` int(11) NOT NULL,
  `vehicle_code` varchar(30) NOT NULL,
  `transport_type` enum('Bus','Van','Taxi','Motorcycle') NOT NULL,
  `model_name` varchar(80) DEFAULT NULL,
  `plate_number` varchar(30) NOT NULL,
  `capacity` int(11) NOT NULL DEFAULT 1,
  `base_fare_rwf` decimal(12,2) NOT NULL DEFAULT 0.00,
  `driver_id` int(11) DEFAULT NULL,
  `status` enum('Available','Maintenance','Booked') NOT NULL DEFAULT 'Available'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `vehicles`
--

INSERT INTO `vehicles` (`vehicle_id`, `vehicle_code`, `transport_type`, `model_name`, `plate_number`, `capacity`, `base_fare_rwf`, `driver_id`, `status`) VALUES
(1, 'BUS-01', 'Bus', 'Yutong Coach', 'RAD 412 A', 30, 4500.00, 1, 'Available'),
(2, 'VAN-04', 'Van', 'Toyota HiAce', 'RAD 809 B', 14, 3500.00, 2, 'Available'),
(3, 'MOTO-02', 'Motorcycle', 'TVS HLX', 'RL 219 C', 1, 1500.00, NULL, 'Available'),
(4, 'TAXI-01', 'Taxi', 'Toyota Corolla', 'RAC 510 D', 4, 8000.00, NULL, 'Available');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `bookings`
--
ALTER TABLE `bookings`
  ADD PRIMARY KEY (`booking_id`),
  ADD UNIQUE KEY `booking_code` (`booking_code`),
  ADD KEY `fk_bookings_user` (`user_id`),
  ADD KEY `fk_bookings_route` (`route_id`),
  ADD KEY `fk_bookings_vehicle` (`vehicle_id`);

--
-- Indexes for table `drivers`
--
ALTER TABLE `drivers`
  ADD PRIMARY KEY (`driver_id`),
  ADD UNIQUE KEY `license_number` (`license_number`),
  ADD KEY `fk_drivers_user` (`user_id`);

--
-- Indexes for table `payments`
--
ALTER TABLE `payments`
  ADD PRIMARY KEY (`payment_id`),
  ADD UNIQUE KEY `payment_reference` (`payment_reference`),
  ADD KEY `fk_payments_booking` (`booking_id`),
  ADD KEY `fk_payments_user` (`user_id`);

--
-- Indexes for table `routes`
--
ALTER TABLE `routes`
  ADD PRIMARY KEY (`route_id`),
  ADD KEY `idx_routes_dep_dest` (`departure`,`destination`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `username` (`username`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indexes for table `vehicles`
--
ALTER TABLE `vehicles`
  ADD PRIMARY KEY (`vehicle_id`),
  ADD UNIQUE KEY `vehicle_code` (`vehicle_code`),
  ADD UNIQUE KEY `plate_number` (`plate_number`),
  ADD KEY `fk_vehicles_driver` (`driver_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `bookings`
--
ALTER TABLE `bookings`
  MODIFY `booking_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `drivers`
--
ALTER TABLE `drivers`
  MODIFY `driver_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `payments`
--
ALTER TABLE `payments`
  MODIFY `payment_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `routes`
--
ALTER TABLE `routes`
  MODIFY `route_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `user_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `vehicles`
--
ALTER TABLE `vehicles`
  MODIFY `vehicle_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `bookings`
--
ALTER TABLE `bookings`
  ADD CONSTRAINT `fk_bookings_route` FOREIGN KEY (`route_id`) REFERENCES `routes` (`route_id`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_bookings_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_bookings_vehicle` FOREIGN KEY (`vehicle_id`) REFERENCES `vehicles` (`vehicle_id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `drivers`
--
ALTER TABLE `drivers`
  ADD CONSTRAINT `fk_drivers_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `payments`
--
ALTER TABLE `payments`
  ADD CONSTRAINT `fk_payments_booking` FOREIGN KEY (`booking_id`) REFERENCES `bookings` (`booking_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_payments_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `vehicles`
--
ALTER TABLE `vehicles`
  ADD CONSTRAINT `fk_vehicles_driver` FOREIGN KEY (`driver_id`) REFERENCES `drivers` (`driver_id`) ON DELETE SET NULL ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
