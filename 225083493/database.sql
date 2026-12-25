CREATE DATABASE IF NOT EXISTS smart_queue;
USE smart_queue;
CREATE TABLE IF NOT EXISTS tickets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ticket_no VARCHAR(10) NOT NULL,
    service_type INT NOT NULL,
    pager BOOLEAN NOT NULL,
    issued DATETIME NOT NULL,
    called DATETIME NULL,
    finished DATETIME NULL,
    counter_no INT NULL,
    feedback VARCHAR(15) NULL
);

CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(30) PRIMARY KEY,
    password_hash CHAR(64) NOT NULL,
    role VARCHAR(10) NOT NULL,
    counter_no INT NOT NULL
);
INSERT IGNORE INTO users VALUES
 ('visitor', '5c1e1b5c8936669bfe844210fb7ae7d3411dd9f41614d09ce9732dfc17c266bc', 'VISITOR', 0),
 ('staff1', '10176e7b7b24d317acfcf8d2064cfd2f24e154f7b5a96603077d5ef813d6a6b6', 'STAFF', 1),
 ('staff2', '10176e7b7b24d317acfcf8d2064cfd2f24e154f7b5a96603077d5ef813d6a6b6', 'STAFF', 2),
 ('staff3', '10176e7b7b24d317acfcf8d2064cfd2f24e154f7b5a96603077d5ef813d6a6b6', 'STAFF', 3);
