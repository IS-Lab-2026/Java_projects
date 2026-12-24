CREATE DATABASE IF NOT EXISTS campusfix_db CHARACTER SET utf8mb4;
USE campusfix_db;

CREATE TABLE IF NOT EXISTS fault_tickets (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    reporter VARCHAR(64) NOT NULL,
    location VARCHAR(255) NOT NULL,
    category VARCHAR(80) NOT NULL,
    urgency VARCHAR(24) NOT NULL,
    description TEXT NOT NULL,
    reported_ms BIGINT NOT NULL,
    technician VARCHAR(255) NOT NULL DEFAULT '',
    status ENUM('OPEN', 'IN_PROGRESS', 'RESOLVED') NOT NULL DEFAULT 'OPEN',
    resolved_ms BIGINT NULL,
    replacement_cost DECIMAL(14, 2) NULL,
    INDEX ix_fault_tickets_reporter (reporter, id)
) ENGINE=InnoDB;

CREATE USER IF NOT EXISTS 'campusfix_app'@'127.0.0.1' IDENTIFIED BY '';
GRANT SELECT, INSERT, UPDATE ON campusfix_db.*
    TO 'campusfix_app'@'127.0.0.1';
