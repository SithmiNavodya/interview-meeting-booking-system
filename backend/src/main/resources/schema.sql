CREATE DATABASE IF NOT EXISTS booking_system
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE booking_system;

CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    type VARCHAR(20) NOT NULL,
    booking_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_bookings_date_start (booking_date, start_time),
    CONSTRAINT chk_booking_type CHECK (type IN ('INTERVIEW', 'MEETING')),
    CONSTRAINT chk_time_range CHECK (end_time > start_time)
);
