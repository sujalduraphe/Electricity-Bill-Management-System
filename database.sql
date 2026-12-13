-- Electricity Bill Management System
-- Run in phpMyAdmin (SQL tab). Safe to run again: it skips anything that already exists.

CREATE DATABASE IF NOT EXISTS electricity_db;
USE electricity_db;

CREATE TABLE IF NOT EXISTS admin (
    username VARCHAR(30) PRIMARY KEY,
    password VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS consumers (
    consumer_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(60) NOT NULL,
    address VARCHAR(150) NOT NULL,
    phone VARCHAR(10) NOT NULL,
    meter_no VARCHAR(20) NOT NULL UNIQUE,
    connection_type VARCHAR(15) NOT NULL,
    last_reading INT DEFAULT 0
) AUTO_INCREMENT = 1001;

CREATE TABLE IF NOT EXISTS bills (
    bill_id INT AUTO_INCREMENT PRIMARY KEY,
    consumer_id INT NOT NULL,
    bill_month VARCHAR(7) NOT NULL,
    prev_reading INT NOT NULL,
    curr_reading INT NOT NULL,
    units INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    bill_date DATE NOT NULL,
    due_date DATE NOT NULL,
    status VARCHAR(10) DEFAULT 'UNPAID',
    FOREIGN KEY (consumer_id) REFERENCES consumers(consumer_id) ON DELETE CASCADE
);

-- Login: admin / admin123
INSERT IGNORE INTO admin VALUES ('admin', 'admin123');
