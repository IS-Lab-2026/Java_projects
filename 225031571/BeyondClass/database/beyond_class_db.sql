CREATE DATABASE IF NOT EXISTS beyond_class_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE beyond_class_db;
CREATE TABLE IF NOT EXISTS users (
 user_id INT AUTO_INCREMENT PRIMARY KEY, full_name VARCHAR(100) NOT NULL,
 phone VARCHAR(30) NOT NULL, district VARCHAR(80) NOT NULL,
 username VARCHAR(50) UNIQUE NOT NULL, password_hash VARCHAR(160) NOT NULL,
 role ENUM('Admin','User') NOT NULL DEFAULT 'User'
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS sponsors (
 sponsor_id INT AUTO_INCREMENT PRIMARY KEY, full_name VARCHAR(100) NOT NULL,
 phone VARCHAR(30) NOT NULL, support_type VARCHAR(100) NOT NULL, amount DECIMAL(12,2) NOT NULL
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS requests (
 request_id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL, category VARCHAR(50) NOT NULL,
 assistance VARCHAR(100) NOT NULL, district VARCHAR(80) NOT NULL, description TEXT NOT NULL,
 amount DECIMAL(12,2) NOT NULL, request_date DATE NOT NULL,
 status ENUM('Pending','Approved','Completed','Rejected') NOT NULL DEFAULT 'Pending',
 sponsor_id INT NULL, admin_comment TEXT,
 FOREIGN KEY(user_id) REFERENCES users(user_id),
 FOREIGN KEY(sponsor_id) REFERENCES sponsors(sponsor_id)
) ENGINE=InnoDB;
INSERT INTO users(full_name,phone,district,username,password_hash,role) SELECT 'Demo Admin','0000000000','Huye','admin','a668db65e2d1986f0d9763b72ccf6d76:d1753ddda916d6dd6b31e140527e73aeaf6b9136453a7720692b7b2356ea3712','Admin' WHERE NOT EXISTS (SELECT 1 FROM users WHERE username='admin');
INSERT INTO users(full_name,phone,district,username,password_hash,role) SELECT 'Aline','0000000000','Huye','user','8524ce5ae335a430d6371e9867977237:16053422de727063bfa5a48d1058219215007546f4ffd21cbd88e4f001dd32f3','User' WHERE NOT EXISTS (SELECT 1 FROM users WHERE username='user');
