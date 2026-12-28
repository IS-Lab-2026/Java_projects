CREATE DATABASE IF NOT EXISTS celts_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE celts_db;
CREATE TABLE IF NOT EXISTS borrowers (
 id INT AUTO_INCREMENT PRIMARY KEY,
 reg VARCHAR(32) UNIQUE NOT NULL, full_name VARCHAR(100) NOT NULL,
 department VARCHAR(100) NOT NULL, phone VARCHAR(16) NOT NULL,
 kind ENUM('Student','Lecturer','Staff') NOT NULL
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS users (
 username VARCHAR(32) PRIMARY KEY, password_hash VARCHAR(110) NOT NULL,
 role ENUM('Admin','Student') NOT NULL, borrower INT UNIQUE,
 FOREIGN KEY (borrower) REFERENCES borrowers(id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS equipment (
 id INT AUTO_INCREMENT PRIMARY KEY, code VARCHAR(32) UNIQUE NOT NULL,
 item VARCHAR(100) NOT NULL, category VARCHAR(60) NOT NULL,
 item_condition VARCHAR(60) NOT NULL, maintenance BOOLEAN NOT NULL DEFAULT 0
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS requests (
 id INT AUTO_INCREMENT PRIMARY KEY, borrower INT NOT NULL, equipment INT NOT NULL,
 created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
 state ENUM('Pending','Approved','Rejected','Issued','Cancelled') NOT NULL DEFAULT 'Pending',
 reserved INT AS (IF(state='Approved',equipment,NULL)) STORED UNIQUE,
 FOREIGN KEY (borrower) REFERENCES borrowers(id),
 FOREIGN KEY (equipment) REFERENCES equipment(id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS loans (
 id INT AUTO_INCREMENT PRIMARY KEY, equipment INT NOT NULL, borrower INT NOT NULL,
 issued DATE NOT NULL, due DATE NOT NULL, returned DATE NULL,
 active_item INT AS (IF(returned IS NULL,equipment,NULL)) STORED UNIQUE,
 FOREIGN KEY (borrower) REFERENCES borrowers(id),
 FOREIGN KEY (equipment) REFERENCES equipment(id),
 CHECK (due>=issued), CHECK (returned IS NULL OR returned>=issued)
) ENGINE=InnoDB;
CREATE OR REPLACE VIEW inventory AS
 SELECT e.*, CASE WHEN l.id IS NOT NULL THEN 'Borrowed' WHEN maintenance=1 THEN 'Maintenance'
 WHEN r.id IS NOT NULL THEN 'Reserved' ELSE 'Available' END AS availability
 FROM equipment e LEFT JOIN loans l ON l.active_item=e.id LEFT JOIN requests r ON r.reserved=e.id;
INSERT IGNORE INTO users(username,password_hash,role) VALUES('admin','1ee872f02b4766e10241e9132108f25b:16df288809c512f2b01261908480b1bd820adaafb645542ce90dc2987bafaa5c','Admin');

-- Campus starter inventory. Existing codes keep their current values.
INSERT IGNORE INTO equipment(code,item,category,item_condition,maintenance) VALUES
('PR-01','Projector','Audio visual','Good',0),
('CM-01','Camera','Photography','Good',0),
('LT-01','Laptop','Computers','New',0),
('SP-01','Football','Sports','Good',0),
('LB-01','Microscope','Laboratory','Needs repair',1),
('IT-01','Laptop 02','Computers','Good',0),
('IT-02','Laptop 03','Computers','Good',0),
('IT-03','Graphics tablet','Computers','Good',0),
('IT-04','External SSD','Computers','Good',0),
('IT-05','USB webcam','Computers','Needs repair',1),
('NW-01','Cisco 2911 router','Networking','Good',0),
('NW-02','Cisco 2960 switch','Networking','Good',0),
('NW-03','Wireless access point','Networking','Good',0),
('NW-04','Network cable tester','Networking','Good',0),
('NW-05','Crimping tool kit','Networking','Good',0),
('AV-01','Portable projector','Audio visual','Good',0),
('AV-02','Projection screen','Audio visual','Good',0),
('AV-03','Wireless microphone','Audio visual','Good',0),
('AV-04','Portable speaker','Audio visual','Needs repair',1),
('AV-05','HDMI adapter kit','Audio visual','Good',0),
('PH-01','DSLR camera','Photography','Good',0),
('PH-02','Camera tripod','Photography','Good',0),
('PH-03','Video camera','Photography','Good',0),
('PH-04','LED light panel','Photography','Good',0),
('PH-05','Digital voice recorder','Photography','Good',0),
('SC-01','Digital multimeter','Laboratory','Needs repair',1),
('SC-02','Oscilloscope','Laboratory','Good',0),
('SC-03','Electronic balance','Laboratory','Good',0),
('SC-04','Laboratory thermometer','Laboratory','Good',0),
('SC-05','Microscope 02','Laboratory','Good',0),
('EN-01','Arduino starter kit','Engineering','Good',0),
('EN-02','Raspberry Pi kit','Engineering','Good',0),
('EN-03','Soldering station','Engineering','Good',0),
('EN-04','Digital caliper','Engineering','Good',0),
('EN-05','Robotics kit','Engineering','Good',0),
('PE-01','Basketball','Sports','Good',0),
('PE-02','Volleyball','Sports','Good',0),
('PE-03','Badminton set','Sports','Good',0),
('PE-04','Table tennis set','Sports','Good',0),
('PE-05','Stopwatch','Sports','Good',0),
('ST-01','Scientific calculator','Study aids','Good',0),
('ST-02','Graphing calculator','Study aids','Good',0),
('ST-03','E-book reader','Study aids','Good',0),
('ST-04','Portable document scanner','Study aids','Good',0),
('ST-05','Presentation remote','Study aids','Good',0),
('AR-01','Drawing board','Architecture','Good',0),
('AR-02','Technical drawing set','Architecture','Good',0),
('AR-03','Laser distance meter','Architecture','Good',0),
('AR-04','Survey tripod','Architecture','Needs repair',1),
('AR-05','Measuring tape','Architecture','Good',0);
