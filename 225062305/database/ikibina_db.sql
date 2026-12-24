DROP DATABASE IF EXISTS ikibina_db;
CREATE DATABASE ikibina_db;
USE ikibina_db;

CREATE TABLE group_config (
    id INT PRIMARY KEY,
    group_name VARCHAR(120) NOT NULL,
    contribution DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    active_round INT NOT NULL DEFAULT 1
);

INSERT INTO group_config (id, group_name, contribution, active_round)
VALUES (1, 'My Ikibina Group', 0.00, 1);

CREATE TABLE members (
    code VARCHAR(20) PRIMARY KEY,
    turn_no INT NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(30) DEFAULT ''
);

CREATE TABLE payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_code VARCHAR(20) NOT NULL,
    round_no INT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'PAID',
    UNIQUE KEY uq_member_round (member_code, round_no),
    CONSTRAINT fk_payments_member
        FOREIGN KEY (member_code) REFERENCES members(code)
        ON DELETE CASCADE
);

CREATE TABLE payouts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_code VARCHAR(20) NOT NULL,
    round_no INT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_payouts_member
        FOREIGN KEY (member_code) REFERENCES members(code)
        ON DELETE CASCADE
);

SHOW TABLES;
