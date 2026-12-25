-- Step Up Media Management System
-- phpMyAdmin: open the Import tab, choose this file, press Import / Go.
-- To start again from zero, delete (drop) the database stepup_media and import again.

CREATE DATABASE stepup_media CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE stepup_media;

-- Everybody who can login
CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    phone         VARCHAR(30),
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role          ENUM('ADMIN', 'EMPLOYEE', 'CREATOR') NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

-- Job and pay of journalists and other employees
CREATE TABLE employees (
    employee_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL UNIQUE,
    job_title   VARCHAR(60) NOT NULL,
    pay_type    ENUM('HOURLY', 'MONTHLY') NOT NULL,
    pay_amount  DECIMAL(12,2) NOT NULL,       -- for one hour or for one month
    FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB;

-- Hours worked, one row for each employee and day
CREATE TABLE work_hours (
    work_id     INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    work_date   DATE NOT NULL,
    hours       DECIMAL(4,2) NOT NULL,
    UNIQUE (employee_id, work_date),
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
) ENGINE=InnoDB;

-- Video categories and the price of one video
CREATE TABLE categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50) NOT NULL UNIQUE,
    price       DECIMAL(12,2) NOT NULL
) ENGINE=InnoDB;

-- Videos sent by content creators
CREATE TABLE videos (
    video_id     INT AUTO_INCREMENT PRIMARY KEY,
    creator_id   INT NOT NULL,
    title        VARCHAR(150) NOT NULL,
    category_id  INT NOT NULL,
    video_link   VARCHAR(500) NOT NULL,
    status       ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (creator_id)  REFERENCES users(user_id),
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
) ENGINE=InnoDB;

-- Money paid: for one video, or for one month of salary
CREATE TABLE payments (
    payment_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT NOT NULL,
    payment_type ENUM('VIDEO', 'SALARY') NOT NULL,
    video_id     INT NULL UNIQUE,             -- a video is paid only once
    salary_month CHAR(7) NULL,                -- for example 2026-12
    amount       DECIMAL(14,2) NOT NULL,
    paid_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, salary_month),           -- a month is paid only once
    FOREIGN KEY (user_id)  REFERENCES users(user_id),
    FOREIGN KEY (video_id) REFERENCES videos(video_id)
) ENGINE=InnoDB;

-- ---------------- Example data for testing ----------------
-- Passwords: admin123, creator123, employee123 (saved here as hashes)
INSERT INTO users (full_name, phone, username, password_hash, role) VALUES
('System Admin',     '', 'admin',    'gTeh2PgiA8CZP3ruLnbnXw==:8R/BTdamrUBlmiDeRk5H1Tjeflgx5RrQweQY8LfNgvw=', 'ADMIN'),
('Demo Creator',     '', 'creator',  'jFMQIG5lswQSsN0AUvZedw==:7lUJZ9T4/dZBt/ojcl00Nys2wiAtmnegx/ucU5MUQb4=', 'CREATOR'),
('Demo Journalist',  '', 'employee', 'FHK/wG5Qpgz8svBjk4jhSw==:b5KHf731nXFalBCptUUHXot41Qse+uVXWM0/TluISNw=', 'EMPLOYEE');

INSERT INTO employees (user_id, job_title, pay_type, pay_amount) VALUES
(3, 'Journalist', 'HOURLY', 3000);

INSERT INTO categories (name, price) VALUES
('Sports', 20000), ('Entertainment', 15000), ('Politics', 25000);

INSERT INTO videos (creator_id, title, category_id, video_link) VALUES
(2, 'Football final highlights', 1, 'https://example.com/video1'),
(2, 'Music festival',            2, 'https://example.com/video2');

INSERT INTO work_hours (employee_id, work_date, hours) VALUES
(1, CURDATE(), 8);
