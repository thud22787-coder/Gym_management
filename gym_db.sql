-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3307
-- Generation Time: Sep 29, 2025 at 11:10 AM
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
-- Database: `gym_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `members`
--

CREATE TABLE `members` (
  `id` bigint(20) NOT NULL,
  `address` varchar(255) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `created_by` varchar(50) DEFAULT NULL,
  `date_of_birth` date NOT NULL,
  `email` varchar(100) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `gender` enum('FEMALE','MALE','OTHER') NOT NULL,
  `member_code` varchar(20) NOT NULL,
  `membership_end_date` date NOT NULL,
  `membership_fee` decimal(10,2) DEFAULT NULL,
  `membership_plan` varchar(50) DEFAULT NULL,
  `membership_start_date` date NOT NULL,
  `notes` varchar(500) DEFAULT NULL,
  `phone_number` varchar(15) NOT NULL,
  `profile_image` varchar(255) DEFAULT NULL,
  `status` enum('ACTIVE','CANCELLED','EXPIRED','SUSPENDED') NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `updated_by` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `members`
--

INSERT INTO `members` (`id`, `address`, `created_at`, `created_by`, `date_of_birth`, `email`, `full_name`, `gender`, `member_code`, `membership_end_date`, `membership_fee`, `membership_plan`, `membership_start_date`, `notes`, `phone_number`, `profile_image`, `status`, `updated_at`, `updated_by`) VALUES
(1, 'Quảng Ninh', '2025-09-29 03:39:09.000000', NULL, '2004-10-30', 'thu@gmail.com', 'Đinh Văn Thư', 'MALE', 'MB250929I7QN', '2025-10-29', 500000.00, 'Gói cơ bản', '2025-09-29', 'Đẹp trai, khoai to', '0763302367', '', 'ACTIVE', '2025-09-29 03:39:09.000000', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `plans`
--

CREATE TABLE `plans` (
  `id` bigint(20) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `current_members` int(11) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `duration_days` int(11) NOT NULL,
  `instructor_name` varchar(255) DEFAULT NULL,
  `max_members` int(11) DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  `price` decimal(38,2) NOT NULL,
  `schedule_time` varchar(255) DEFAULT NULL,
  `status` enum('ACTIVE','ARCHIVED','INACTIVE') DEFAULT NULL,
  `type` enum('CLASS','MEMBERSHIP','PERSONAL_TRAINING') DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `plans`
--

INSERT INTO `plans` (`id`, `created_at`, `current_members`, `description`, `duration_days`, `instructor_name`, `max_members`, `name`, `price`, `schedule_time`, `status`, `type`, `updated_at`) VALUES
(2, '2025-09-26 02:47:21.000000', 0, 'fulll chức năng có trainer', 90, NULL, 1, 'Gói 3 tháng', 2000.00, NULL, 'ACTIVE', NULL, '2025-09-26 08:12:18.000000');

-- --------------------------------------------------------

--
-- Table structure for table `staff`
--

CREATE TABLE `staff` (
  `id` bigint(20) NOT NULL,
  `address` varchar(500) DEFAULT NULL,
  `avatar` varchar(500) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `date_of_birth` date DEFAULT NULL,
  `email` varchar(100) NOT NULL,
  `emergency_contact_name` varchar(100) DEFAULT NULL,
  `emergency_contact_phone` varchar(15) DEFAULT NULL,
  `emergency_contact_relationship` varchar(50) DEFAULT NULL,
  `full_name` varchar(100) NOT NULL,
  `gender` varchar(10) DEFAULT NULL,
  `hire_date` date NOT NULL,
  `is_active` bit(1) NOT NULL,
  `notes` varchar(1000) DEFAULT NULL,
  `phone` varchar(15) NOT NULL,
  `position_id` bigint(20) NOT NULL,
  `position_level` varchar(50) DEFAULT NULL,
  `position_name` varchar(100) DEFAULT NULL,
  `salary` double NOT NULL,
  `specialization` varchar(200) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `work_schedule_friday` varchar(100) DEFAULT NULL,
  `work_schedule_monday` varchar(100) DEFAULT NULL,
  `work_schedule_saturday` varchar(100) DEFAULT NULL,
  `work_schedule_sunday` varchar(100) DEFAULT NULL,
  `work_schedule_thursday` varchar(100) DEFAULT NULL,
  `work_schedule_tuesday` varchar(100) DEFAULT NULL,
  `work_schedule_wednesday` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `staff`
--

INSERT INTO `staff` (`id`, `address`, `avatar`, `created_at`, `date_of_birth`, `email`, `emergency_contact_name`, `emergency_contact_phone`, `emergency_contact_relationship`, `full_name`, `gender`, `hire_date`, `is_active`, `notes`, `phone`, `position_id`, `position_level`, `position_name`, `salary`, `specialization`, `updated_at`, `work_schedule_friday`, `work_schedule_monday`, `work_schedule_saturday`, `work_schedule_sunday`, `work_schedule_thursday`, `work_schedule_tuesday`, `work_schedule_wednesday`) VALUES
(2, 'bắc giang', '/uploads/avatars/staff_2_1758972912560.jpg', '2025-09-27 11:35:12.000000', '2003-09-27', 'dthu06768@gmail.com', 'ght', '0683234667', 'ny', 'QTV', 'female', '2025-09-27', b'1', 'tốt', '0763345567', 2, 'lead', 'Trưởng ca', 100000, 'gym', '2025-09-27 11:35:12.000000', '06:00-22:00', '06:00-22:00', '06:00-22:00', '06:00-22:00', '06:00-22:00', '06:00-22:00', '06:00-22:00');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` bigint(20) NOT NULL,
  `email` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` varchar(255) NOT NULL,
  `username` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `members`
--
ALTER TABLE `members`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK9d30a9u1qpg8eou0otgkwrp5d` (`email`),
  ADD UNIQUE KEY `UK734tug3lu0guo65v9nvbtqvtu` (`member_code`);

--
-- Indexes for table `plans`
--
ALTER TABLE `plans`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `staff`
--
ALTER TABLE `staff`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKpvctx4dbua9qh4p4s3gm3scrh` (`email`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`),
  ADD UNIQUE KEY `UKr43af9ap4edm43mmtq01oddj6` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `members`
--
ALTER TABLE `members`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `plans`
--
ALTER TABLE `plans`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `staff`
--
ALTER TABLE `staff`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
