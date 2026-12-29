CREATE DATABASE IF NOT EXISTS library_tracker;
USE library_tracker;

CREATE TABLE IF NOT EXISTS books (
    book_id VARCHAR(20) PRIMARY KEY,
    title VARCHAR(255) NOT NULL UNIQUE,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    borrower_name VARCHAR(100),
    last_return_time VARCHAR(40)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS loans (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    book_id VARCHAR(20) NOT NULL,
    borrower_name VARCHAR(100) NOT NULL,
    borrowed_at VARCHAR(40) NOT NULL,
    returned_at VARCHAR(40),
    CONSTRAINT fk_loans_book FOREIGN KEY (book_id) REFERENCES books(book_id)
) ENGINE=InnoDB;

INSERT IGNORE INTO books (book_id, title) VALUES
    ('BK-001', 'Introduction to Computer Science'),
    ('BK-002', 'Database Systems Fundamentals'),
    ('BK-003', 'Object-Oriented Programming with Java'),
    ('BK-004', 'Information Systems and Technology'),
    ('BK-005', 'Research Methods for Students');