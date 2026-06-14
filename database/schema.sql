-- ============================================================
-- Smart Blood Donation System - Database Schema
-- Database: MySQL
-- ============================================================

-- Create the database
CREATE DATABASE IF NOT EXISTS smart_blood_donation;
USE smart_blood_donation;

-- ============================================================
-- 1. USERS TABLE
-- Stores all registered users (donors, recipients, admins)
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,           -- Stored as SHA-256 hash
    phone VARCHAR(15),
    role ENUM('donor', 'recipient', 'admin') NOT NULL,
    status ENUM('active', 'pending', 'rejected') DEFAULT 'pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================================
-- 2. DONORS TABLE
-- Extended profile information for donors
-- ============================================================
CREATE TABLE IF NOT EXISTS donors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    blood_group ENUM('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-') NOT NULL,
    location VARCHAR(200) NOT NULL,
    age INT,
    weight DECIMAL(5,2),
    last_donation_date DATE,
    availability ENUM('available', 'not_available') DEFAULT 'available',
    total_donations INT DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- 3. RECIPIENTS TABLE
-- Extended profile information for recipients
-- ============================================================
CREATE TABLE IF NOT EXISTS recipients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    blood_group ENUM('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-') NOT NULL,
    location VARCHAR(200) NOT NULL,
    hospital VARCHAR(200),
    urgency ENUM('normal', 'urgent', 'critical') DEFAULT 'normal',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- 4. BLOOD REQUESTS TABLE
-- Tracks blood requests between recipients and donors
-- ============================================================
CREATE TABLE IF NOT EXISTS requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    donor_id INT NOT NULL,
    recipient_id INT NOT NULL,
    blood_group ENUM('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-') NOT NULL,
    units INT DEFAULT 1,
    message TEXT,
    status ENUM('pending', 'approved', 'rejected', 'completed') DEFAULT 'pending',
    request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    response_date TIMESTAMP NULL,
    FOREIGN KEY (donor_id) REFERENCES donors(id) ON DELETE CASCADE,
    FOREIGN KEY (recipient_id) REFERENCES recipients(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- 5. NOTIFICATIONS TABLE
-- Simple notification system for dashboard alerts
-- ============================================================
CREATE TABLE IF NOT EXISTS notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    message VARCHAR(500) NOT NULL,
    type ENUM('info', 'success', 'warning', 'error') DEFAULT 'info',
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- INSERT DEFAULT ADMIN USER
-- Password: admin123 (SHA-256 hashed)
-- ============================================================
INSERT INTO users (name, email, password, role, status)
VALUES ('Admin', 'admin@blooddonation.com',
        '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
        'admin', 'active');

-- ============================================================
-- SAMPLE DATA FOR TESTING (Optional)
-- ============================================================

-- Sample Donors (password: password123 -> SHA-256)
INSERT INTO users (name, email, password, phone, role, status) VALUES
('Rahul Sharma', 'rahul@example.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '9876543210', 'donor', 'active'),
('Priya Patel', 'priya@example.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '9876543211', 'donor', 'active'),
('Amit Kumar', 'amit@example.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '9876543212', 'donor', 'active');

INSERT INTO donors (user_id, blood_group, location, age, availability, total_donations) VALUES
(2, 'A+', 'Mumbai', 28, 'available', 5),
(3, 'O+', 'Delhi', 32, 'available', 3),
(4, 'B+', 'Bangalore', 25, 'available', 1);

-- Sample Recipients (password: password123 -> SHA-256)
INSERT INTO users (name, email, password, phone, role, status) VALUES
('Sneha Reddy', 'sneha@example.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '9876543213', 'recipient', 'active');

INSERT INTO recipients (user_id, blood_group, location, hospital) VALUES
(5, 'A+', 'Mumbai', 'City Hospital');
