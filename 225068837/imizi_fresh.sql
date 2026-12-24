 DROP DATABASE IF EXISTS imizi_fresh;
CREATE DATABASE imizi_fresh;
USE imizi_fresh;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL,
    role ENUM('CUSTOMER','VENDOR','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
    status ENUM('APPROVED','PENDING') NOT NULL DEFAULT 'APPROVED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vendor_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    unit VARCHAR(30) NOT NULL,
    price_rwf INT NOT NULL,
    cost_rwf INT NOT NULL DEFAULT 0,
    stock INT NOT NULL DEFAULT 0,
    FOREIGN KEY (vendor_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE cart (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    product_id INT NOT NULL,
    qty INT NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    total_rwf INT NOT NULL,
    address VARCHAR(255) NOT NULL,
    delivery_time VARCHAR(50) NOT NULL,
    mobile_money VARCHAR(30) NOT NULL,
    payment_ref VARCHAR(50) NOT NULL,
    status ENUM('PLACED','PACKED','OUT FOR DELIVERY','DELIVERED') NOT NULL DEFAULT 'PLACED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    due_at DATETIME NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    qty INT NOT NULL,
    unit_price INT NOT NULL,
    cost_price INT NOT NULL DEFAULT 0,
    subtotal INT NOT NULL,
    vendor_id INT NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    FOREIGN KEY (vendor_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE OR REPLACE VIEW orders_summary AS
SELECT o.id,
       CONCAT(o.customer_name, ': ',
              (SELECT GROUP_CONCAT(CONCAT(oi.qty, ' x ', oi.product_name) SEPARATOR ', ')
               FROM order_items oi WHERE oi.order_id = o.id)) AS items,
       o.customer_id,
       o.customer_name,
       (SELECT MIN(oi.vendor_id) FROM order_items oi WHERE oi.order_id = o.id) AS vendor_id,
       o.address,
       o.total_rwf AS total,
       o.total_rwf,
       o.payment_ref,
       o.status,
       o.due_at,
       o.due_at AS due,
       (SELECT SUM((oi.unit_price - oi.cost_price) * oi.qty)
        FROM order_items oi WHERE oi.order_id = o.id) AS profit
FROM orders o;

INSERT INTO users (email, password, name, role, status) VALUES
('home@imizi.rw', 'password123', 'Demo Household', 'CUSTOMER', 'APPROVED'),
('kimironko@imizi.rw', 'password123', 'Kimironko Farm', 'VENDOR', 'APPROVED'),
('admin@imizi.rw', 'password123', 'System Admin', 'ADMIN', 'APPROVED'),
('alice@imizi.rw', 'password123', 'Alice Uwase', 'CUSTOMER', 'APPROVED');

INSERT INTO products (vendor_id, name, unit, price_rwf, cost_rwf, stock) VALUES
(2, 'Tomatoes', 'kg', 900, 600, 50),
(2, 'Carrots', 'kg', 700, 500, 40),
(2, 'Bananas', 'bunch', 2500, 1800, 20);