-- Dummy data for testing. Run AFTER database.sql, in phpMyAdmin SQL tab.
USE electricity_db;

-- Optional: uncomment these 3 lines to clear old test data first
-- SET FOREIGN_KEY_CHECKS = 0;
-- TRUNCATE TABLE bills; TRUNCATE TABLE consumers; ALTER TABLE consumers AUTO_INCREMENT = 1001;
-- SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO consumers (consumer_id, name, address, phone, meter_no, connection_type, last_reading) VALUES
(1001, 'Rohan Patil',         'Flat 12, Shanti Nagar, Thane',    '9876543210', 'MTR-1001', 'DOMESTIC',   420),
(1002, 'Sneha Joshi',         'B-203, Green Park, Vikhroli',     '9930098765', 'MTR-1002', 'DOMESTIC',   185),
(1003, 'Amit Kulkarni',       '7, Laxmi Chawl, Ghatkopar',       '9820011122', 'MTR-1003', 'DOMESTIC',   350),
(1004, 'Sai Super Market',    'Shop 4, Station Road, Kurla',     '9820012345', 'MTR-1004', 'COMMERCIAL', 520),
(1005, 'Priya Medical Store', 'Shop 9, LBS Marg, Bhandup',       '9819922334', 'MTR-1005', 'COMMERCIAL', 150),
(1006, 'Neha Deshmukh',       'C-501, Sai Heights, Mulund',      '9867733445', 'MTR-1006', 'DOMESTIC',   0);

-- Amounts follow the project's tariff: energy charge + fixed charge + 16% duty
INSERT INTO bills (consumer_id, bill_month, prev_reading, curr_reading, units, amount, bill_date, due_date, status) VALUES
(1001, '2026-10',   0, 180, 180, 1980.82, '2026-11-01', '2026-11-16', 'PAID'),
(1001, '2026-11', 180, 420, 240, 2855.69, '2026-12-01', '2026-12-16', 'UNPAID'),
(1002, '2026-10',   0,  90,  90,  747.74, '2026-11-01', '2026-11-16', 'PAID'),
(1002, '2026-11',  90, 185,  95,  781.03, '2026-12-01', '2026-12-16', 'PAID'),
(1003, '2026-11',   0, 350, 350, 4707.86, '2026-12-01', '2026-12-16', 'UNPAID'),
(1004, '2026-10',   0, 300, 300, 4423.08, '2026-11-01', '2026-11-16', 'PAID'),
(1004, '2026-11', 300, 520, 220, 3103.46, '2026-12-01', '2026-12-16', 'UNPAID'),
(1005, '2026-11',   0, 150, 150, 2172.10, '2026-12-01', '2026-12-16', 'UNPAID');
