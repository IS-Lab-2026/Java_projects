-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3307
-- Generation Time: Dec 24, 2026 at 07:07 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `easyrent_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `listings`
--

CREATE TABLE `listings` (
  `id` int(11) NOT NULL,
  `owner_id` int(11) NOT NULL,
  `title` varchar(150) NOT NULL,
  `category` varchar(50) NOT NULL,
  `monthly_price_rwf` double NOT NULL,
  `general_location` varchar(150) NOT NULL,
  `description` text DEFAULT NULL,
  `image_path` varchar(255) DEFAULT NULL,
  `owner_name` varchar(100) NOT NULL,
  `owner_phone` varchar(30) NOT NULL,
  `exact_address` varchar(200) NOT NULL,
  `availability_status` varchar(30) NOT NULL DEFAULT 'AVAILABLE',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `listings`
--

INSERT INTO `listings` (`id`, `owner_id`, `title`, `category`, `monthly_price_rwf`, `general_location`, `description`, `image_path`, `owner_name`, `owner_phone`, `exact_address`, `availability_status`, `created_at`) VALUES
(1, 1, 'Rental house', 'Residential House', 500000, 'gasabo', 'house near by kimironko market', 'images\\1796727904214_bob villars.jpg', 'Bonheur', '0790241291', 'KG12 st', 'AVAILABLE', '2026-12-08 11:06:47');

-- --------------------------------------------------------

--
-- Table structure for table `subscription_payments`
--

CREATE TABLE `subscription_payments` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `payer_phone` varchar(30) NOT NULL,
  `payment_channel` varchar(50) NOT NULL,
  `transaction_ref` varchar(100) NOT NULL,
  `amount` double NOT NULL DEFAULT 500,
  `bank_account` varchar(50) NOT NULL DEFAULT '2001161010016071',
  `status` varchar(30) NOT NULL DEFAULT 'SETTLED_TO_NCBA',
  `paid_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `subscription_payments`
--

INSERT INTO `subscription_payments` (`id`, `user_id`, `payer_phone`, `payment_channel`, `transaction_ref`, `amount`, `bank_account`, `status`, `paid_at`) VALUES
(1, 1, '0790241291', 'MTN Mobile Money (MoMo Pay)', 'MOMO-FB59123F', 500, '2001161010016071', 'SETTLED_TO_NCBA', '2026-12-08 11:07:17'),
(2, 9, '0790241291', 'MTN Mobile Money (MoMo Pay)', 'ER-5F9B93EE', 500, '2001161010016071', 'SETTLED_TO_NCBA', '2026-12-23 22:25:34');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `phone` varchar(30) NOT NULL,
  `password` varchar(100) NOT NULL,
  `subscribed` tinyint(1) DEFAULT 0,
  `email_verified` tinyint(1) NOT NULL DEFAULT 0,
  `phone_verified` tinyint(1) NOT NULL DEFAULT 0,
  `email_otp` varchar(6) DEFAULT NULL,
  `phone_otp` varchar(6) DEFAULT NULL,
  `otp_expires_at` bigint(20) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `full_name`, `email`, `phone`, `password`, `subscribed`, `email_verified`, `phone_verified`, `email_otp`, `phone_otp`, `otp_expires_at`) VALUES
(1, 'Bonheur', 'niyonkurubonheur2004@gmail.com', '0790241291', 'Bonheur12345', 1, 0, 0, NULL, NULL, 0),
(2, 'User1', 'niyonkurubonheur2005@gmail.com', '0790241291', 'asdfghjkl', 0, 0, 0, '341123', '648976', 1798061000798),
(9, 'User1', 'niyonkurbonheur2005@gmail.com', '0790241291', 'asdfghjkl', 1, 0, 0, '775203', '434145', 1798065099302);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `listings`
--
ALTER TABLE `listings`
  ADD PRIMARY KEY (`id`),
  ADD KEY `owner_id` (`owner_id`);

--
-- Indexes for table `subscription_payments`
--
ALTER TABLE `subscription_payments`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `listings`
--
ALTER TABLE `listings`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `subscription_payments`
--
ALTER TABLE `subscription_payments`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=22;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `listings`
--
ALTER TABLE `listings`
  ADD CONSTRAINT `listings_ibfk_1` FOREIGN KEY (`owner_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `subscription_payments`
--
ALTER TABLE `subscription_payments`
  ADD CONSTRAINT `subscription_payments_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
