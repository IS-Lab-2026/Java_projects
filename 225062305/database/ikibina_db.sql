CREATE DATABASE IF NOT EXISTS ikibina_db;
USE ikibina_db;

CREATE TABLE IF NOT EXISTS members (
    member_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(30),
    joined_date DATE
);

CREATE TABLE IF NOT EXISTS contributions (
    contribution_id INT AUTO_INCREMENT PRIMARY KEY,
    member_id INT NOT NULL,
    round_number INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    paid_date DATE,
    FOREIGN KEY (member_id) REFERENCES members(member_id)
);

CREATE TABLE IF NOT EXISTS payouts (
    payout_id INT AUTO_INCREMENT PRIMARY KEY,
    member_id INT NOT NULL,
    round_number INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    payout_date DATE,
    FOREIGN KEY (member_id) REFERENCES members(member_id)
);
