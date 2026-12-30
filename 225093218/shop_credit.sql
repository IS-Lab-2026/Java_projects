-- Small Shop Credit and Debt Management System (MySQL / MariaDB)
CREATE DATABASE IF NOT EXISTS shop_credit_db;
USE shop_credit_db;

CREATE TABLE IF NOT EXISTS customers (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(100) NOT NULL,
    phone   VARCHAR(15)  NOT NULL UNIQUE,
    address VARCHAR(150) NOT NULL
);

CREATE TABLE IF NOT EXISTS entries (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    type        ENUM('CREDIT','PAYMENT') NOT NULL,
    description VARCHAR(200) NOT NULL,
    amount      BIGINT NOT NULL CHECK (amount > 0),
    entry_date  DATE NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- Sample data (run once)
INSERT INTO customers (name, phone, address) VALUES
    ('Aline Uwase', '0781234567', 'Kicukiro'),
    ('Eric Mugisha', '0722345678', 'Remera');

INSERT INTO entries (customer_id, type, description, amount, entry_date) VALUES
    (1, 'CREDIT',  'Rice 5 kg',       7000, '2026-12-01'),
    (1, 'PAYMENT', 'Part payment',    3000, '2026-12-10'),
    (2, 'CREDIT',  'Sugar and oil',   5500, '2026-12-05');

-- Who owes money, and how much
SELECT c.name, c.phone,
       SUM(CASE e.type WHEN 'CREDIT' THEN e.amount ELSE -e.amount END) AS balance
FROM customers c
JOIN entries e ON e.customer_id = c.id
GROUP BY c.id, c.name, c.phone
HAVING balance > 0
ORDER BY balance DESC;

-- Transaction history of one customer
SELECT entry_date, type, description, amount
FROM entries
WHERE customer_id = 1
ORDER BY entry_date, id;
