CREATE DATABASE IF NOT EXISTS pharmacy_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pharmacy_db;

CREATE TABLE IF NOT EXISTS medicines (
    medicine_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL UNIQUE,
    unit_price INT NOT NULL CHECK (unit_price > 0),
    quantity INT NOT NULL CHECK (quantity >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    UNIQUE KEY customer_identity (name, phone)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS workers (
    worker_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sales (
    sale_id INT PRIMARY KEY AUTO_INCREMENT,
    medicine_id INT NOT NULL,
    customer_id INT NOT NULL,
    worker_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price INT NOT NULL CHECK (unit_price > 0),
    total_price BIGINT NOT NULL,
    sale_datetime DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (medicine_id) REFERENCES medicines(medicine_id),
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (worker_id) REFERENCES workers(worker_id),
    CHECK (total_price = CAST(unit_price AS SIGNED) * quantity)
) ENGINE=InnoDB;

-- Login accounts. Passwords are stored as SHA-256 text, not as plain text.
-- Starter accounts: admin / admin123  and  worker1 / worker123  (change them after the first login).
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    role ENUM('ADMIN','WORKER') NOT NULL
) ENGINE=InnoDB;

INSERT IGNORE INTO users(username, password_hash, role) VALUES
    ('admin',   SHA2('admin123', 256),  'ADMIN'),
    ('worker1', SHA2('worker123', 256), 'WORKER');
