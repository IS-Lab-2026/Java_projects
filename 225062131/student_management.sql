-- ============================================
-- Student Management System - MySQL Database
-- ============================================

DROP DATABASE IF EXISTS student_management;
CREATE DATABASE student_management;
USE student_management;

-- 1. Users (Login)
CREATE TABLE users (
    username VARCHAR(50) PRIMARY KEY,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL
);

INSERT INTO users (username, password, role) VALUES
('admin', 'admin123', 'Administrator');

-- 2. Departments
CREATE TABLE departments (
    department_id INT PRIMARY KEY,
    department_name VARCHAR(100) NOT NULL,
    department_code VARCHAR(20) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- 3. Students
CREATE TABLE students (
    student_id INT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    gender VARCHAR(10) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    department VARCHAR(100)
);

-- 4. Courses
CREATE TABLE courses (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    course_code VARCHAR(20) NOT NULL UNIQUE,
    credits INT NOT NULL,
    department VARCHAR(100)
);

-- 5. Academic Records
CREATE TABLE academic_records (
    record_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_code VARCHAR(20) NOT NULL,
    marks DOUBLE NOT NULL,
    grade VARCHAR(5) NOT NULL,
    semester VARCHAR(20) NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- 6. Attendance
CREATE TABLE attendance (
    attendance_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_code VARCHAR(20) NOT NULL,
    date DATE NOT NULL,
    status VARCHAR(10) NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- Demo data
INSERT INTO departments (department_id, department_name, department_code, description) VALUES
(1, 'Computer Science', 'CS', 'Computing and IT department'),
(2, 'Business', 'BUS', 'Business and management department');

INSERT INTO students (student_id, first_name, last_name, gender, email, phone, department) VALUES
(1001, 'Alice', 'Uwase', 'Female', 'alice@example.com', '0781234567', 'Computer Science'),
(1002, 'Jean', 'Mugisha', 'Male', 'jean@example.com', '0787654321', 'Business');

INSERT INTO courses (course_id, course_name, course_code, credits, department) VALUES
(201, 'Java Programming', 'CS101', 4, 'Computer Science'),
(202, 'Database Systems', 'CS102', 3, 'Computer Science');

INSERT INTO academic_records (record_id, student_id, course_code, marks, grade, semester) VALUES
(1, 1001, 'CS101', 85.5, 'A', 'Semester 1'),
(2, 1002, 'CS102', 72.0, 'B', 'Semester 1');

INSERT INTO attendance (attendance_id, student_id, course_code, date, status) VALUES
(1, 1001, 'CS101', '2026-12-22', 'Present'),
(2, 1002, 'CS102', '2026-12-22', 'Absent');