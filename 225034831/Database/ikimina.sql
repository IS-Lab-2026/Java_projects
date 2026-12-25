-- Ikimina Manager - MySQL / MariaDB (XAMPP) schema.
-- The program creates all of this by itself on first start; this file is only for showing or importing it in phpMyAdmin.
CREATE DATABASE IF NOT EXISTS `ikimina` CHARACTER SET utf8mb4;
USE `ikimina`;

CREATE TABLE IF NOT EXISTS members (
  id INT PRIMARY KEY, name VARCHAR(200) NOT NULL, phone VARCHAR(40), role VARCHAR(20) NOT NULL,
  username VARCHAR(60) NOT NULL UNIQUE, pass_hash VARCHAR(64) NOT NULL, active TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS contributions (
  id INT PRIMARY KEY, member_id INT NOT NULL, amount DECIMAL(14,2) NOT NULL, paid_on DATE NOT NULL,
  FOREIGN KEY (member_id) REFERENCES members(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS loans (
  id INT PRIMARY KEY, member_id INT NOT NULL, principal DECIMAL(14,2) NOT NULL, rate_percent DECIMAL(6,2) NOT NULL,
  months INT NOT NULL, issued_on DATE NOT NULL, due_date DATE NOT NULL,
  FOREIGN KEY (member_id) REFERENCES members(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS repayments (
  id INT PRIMARY KEY, loan_id INT NOT NULL, amount DECIMAL(14,2) NOT NULL, paid_on DATE NOT NULL,
  FOREIGN KEY (loan_id) REFERENCES loans(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS fines (
  id INT PRIMARY KEY, member_id INT NOT NULL, amount DECIMAL(14,2) NOT NULL, reason VARCHAR(200),
  fined_on DATE NOT NULL, paid TINYINT(1) NOT NULL DEFAULT 0,
  FOREIGN KEY (member_id) REFERENCES members(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS settings (name VARCHAR(40) PRIMARY KEY, value VARCHAR(100) NOT NULL) ENGINE=InnoDB;
