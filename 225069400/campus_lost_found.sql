CREATE DATABASE IF NOT EXISTS campus_lost_found;
USE campus_lost_found;
CREATE TABLE items (
id VARCHAR(20) PRIMARY KEY,
report_type VARCHAR(10) NOT NULL,
title VARCHAR(100) NOT NULL,
category VARCHAR(50) NOT NULL,
description VARCHAR(150),
location VARCHAR(100) NOT NULL,
item_date VARCHAR(30),
status VARCHAR(20) NOT NULL
);
INSERT INTO items (id, report_type, title, category, description, location, item_date, status) VALUES
('F-1', 'Found', 'phone', 'electronic', '0780529793', 'Main building', '21/11/2026', 'Matched'),
('F-2', 'Found', 'laptop', 'electronic', '0798896994', 'Audi1', '21/12/2026', 'Open'),
('L-1', 'Lost', 'laptop', 'electronic', '0780540798', 'Audi1', '21/12/2026', 'Returned'),
('L-2', 'Lost', 'phone', 'electronic', '0732533007', 'Main building', '21/11/2026', 'Open');
