-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 23, 2026 at 07:03 PM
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
-- Database: `parkease_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `parking_sessions`
--

CREATE TABLE `parking_sessions` (
  `id` int(11) NOT NULL,
  `plate_number` varchar(20) NOT NULL,
  `owner_name` varchar(100) DEFAULT NULL,
  `vehicle_type` varchar(30) NOT NULL,
  `slot_number` varchar(20) NOT NULL,
  `time_in` datetime NOT NULL DEFAULT current_timestamp(),
  `time_out` datetime DEFAULT NULL,
  `amount_paid` decimal(10,2) DEFAULT NULL,
  `status` enum('PARKED','CHECKED_OUT') NOT NULL DEFAULT 'PARKED'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `parking_sessions`
--

INSERT INTO `parking_sessions` (`id`, `plate_number`, `owner_name`, `vehicle_type`, `slot_number`, `time_in`, `time_out`, `amount_paid`, `status`) VALUES
(1, 'RAA 45C', 'KWISANGA', 'Car', 'M_12', '2026-12-09 00:00:00', '2026-12-09 11:13:05', NULL, 'CHECKED_OUT'),
(2, 'RAC 356D', 'SANO', 'SUV', 'N_12', '2026-12-09 00:00:00', '2026-12-09 19:01:15', 6000.00, 'CHECKED_OUT'),
(3, 'RAD234H', 'ANGELO', 'SUV', 'S_12', '2026-12-09 00:00:00', '2026-12-09 14:31:01', NULL, 'CHECKED_OUT'),
(4, 'RAD344R', 'BYISHIMO', 'SUV', 'H_2', '2026-12-09 00:00:00', '2026-12-09 14:09:19', NULL, 'CHECKED_OUT'),
(5, 'RAF456D', 'FRED', 'Motorcycle', 'R8', '2026-12-09 00:00:00', '2026-12-09 14:02:48', NULL, 'CHECKED_OUT'),
(6, 'RAC34P', 'AMIZERO', 'Truck', 'J_233', '2026-12-09 13:52:47', '2026-12-09 13:54:16', NULL, 'CHECKED_OUT'),
(7, 'RAC123C', 'MAMA', 'Car', 'Z_1W', '2026-12-09 14:03:14', '2026-12-09 14:05:46', NULL, 'CHECKED_OUT'),
(8, 'RAB234C', 'UMURAMYI', 'Truck', 'T_1', '2026-12-09 18:31:45', '2026-12-09 18:46:19', NULL, 'CHECKED_OUT'),
(9, 'RAD230F', 'MUGISHA', 'Car', 'C_1', '2026-12-09 19:02:03', '2026-12-09 19:27:10', 200.00, 'CHECKED_OUT'),
(10, 'RAE19D', 'FIDELI', 'BUS', 'BUS-001', '2026-12-09 20:31:53', '2026-12-09 20:43:07', 200.00, 'CHECKED_OUT'),
(11, 'RAD12H', 'KALISA', 'Car', 'CAR-001', '2026-12-09 20:35:39', '2026-12-10 14:27:08', 3600.00, 'CHECKED_OUT'),
(12, 'REA23J', 'KAMALI', 'SUV', 'SUV_001', '2026-12-09 20:41:22', '2026-12-15 20:38:16', 21000.00, 'CHECKED_OUT'),
(13, 'RAA 45C', 'KWISANGA', 'Car', 'M_12', '2026-12-09 00:00:00', '2026-12-09 11:13:05', NULL, 'CHECKED_OUT'),
(14, 'RAI 361 C', 'uwase', 'BUS', 'BUS_001', '2026-12-10 14:22:29', '2026-12-11 14:19:21', 4800.00, 'CHECKED_OUT'),
(15, 'RAD 200C', 'JEANINNE', 'BUS', 'BUS_008', '2026-12-10 14:24:30', '2026-12-10 14:25:07', 200.00, 'CHECKED_OUT'),
(16, 'RAD 767 J', 'NIGGAAA', 'SUV', 'SUV_004', '2026-12-10 15:21:06', '2026-12-10 15:22:09', 300.00, 'CHECKED_OUT'),
(17, 'RH123H', 'BYISHIMO', 'Motorcycle', 'MOTO_001', '2026-12-17 09:31:23', '2026-12-17 11:38:23', 1200.00, 'CHECKED_OUT'),
(18, 'RAA 230 D', 'gg', 'Truck', 'TRUCK_007', '2026-12-17 11:37:18', '2026-12-22 12:32:42', 18000.00, 'CHECKED_OUT');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `full_name`, `username`, `password`, `created_at`) VALUES
(1, 'Byishimo sano', 'byishimo', '123', '2026-12-15 19:17:14'),
(2, 'AMIZERO SANO ANGELO', 'sano', 'sano123', '2026-12-17 07:30:17');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `parking_sessions`
--
ALTER TABLE `parking_sessions`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_status_plate` (`status`,`plate_number`),
  ADD KEY `idx_status_slot` (`status`,`slot_number`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `parking_sessions`
--
ALTER TABLE `parking_sessions`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=19;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
