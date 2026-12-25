-- SCM database for XAMPP (MariaDB / MySQL)
-- phpMyAdmin -> Import -> choose this file -> Go.
CREATE DATABASE IF NOT EXISTS scm_db;
USE scm_db;

-- remove old tables so the script can be imported again
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS shipments, customer_orders, purchase_orders, stock_movements, products, suppliers, users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    user_id   INT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(30)  NOT NULL UNIQUE,
    password  VARCHAR(64)  NOT NULL,            -- SHA2 hash, never plain text
    full_name VARCHAR(80)  NOT NULL,
    role      VARCHAR(30)  NOT NULL,
    active    TINYINT      NOT NULL DEFAULT 1
);

CREATE TABLE suppliers (
    supplier_id INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(80) NOT NULL,
    phone       VARCHAR(20),
    email       VARCHAR(80),
    address     VARCHAR(120)
);

CREATE TABLE products (
    product_id    INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(80)   NOT NULL,
    category      VARCHAR(40),
    unit_price    DECIMAL(12,2) NOT NULL DEFAULT 0,
    stock         INT           NOT NULL DEFAULT 0,
    reorder_level INT           NOT NULL DEFAULT 10,
    supplier_id   INT NULL,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id) ON DELETE SET NULL
);

CREATE TABLE stock_movements (
    movement_id INT AUTO_INCREMENT PRIMARY KEY,
    product_id  INT         NOT NULL,
    move_type   VARCHAR(3)  NOT NULL,           -- IN or OUT
    quantity    INT         NOT NULL,
    reason      VARCHAR(100),
    moved_by    VARCHAR(30),
    moved_at    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);

CREATE TABLE purchase_orders (
    po_id         INT AUTO_INCREMENT PRIMARY KEY,
    supplier_id   INT NOT NULL,
    product_id    INT NOT NULL,
    quantity      INT NOT NULL,
    order_date    DATE NOT NULL,
    expected_date DATE,
    received_date DATE NULL,
    status        VARCHAR(10) NOT NULL DEFAULT 'Pending',   -- Pending / Approved / Received
    created_by    VARCHAR(30),
    FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id),
    FOREIGN KEY (product_id)  REFERENCES products(product_id) ON DELETE CASCADE
);

CREATE TABLE customer_orders (
    order_id      INT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(80)   NOT NULL,
    product_id    INT           NOT NULL,
    quantity      INT           NOT NULL,
    total         DECIMAL(14,2) NOT NULL,
    order_date    DATE          NOT NULL,
    status        VARCHAR(10)   NOT NULL DEFAULT 'Pending', -- Pending / Packed / Shipped / Delivered
    created_by    VARCHAR(30),
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);

CREATE TABLE shipments (
    shipment_id    INT AUTO_INCREMENT PRIMARY KEY,
    order_id       INT NOT NULL,
    vehicle        VARCHAR(30),
    driver         VARCHAR(60),
    destination    VARCHAR(120),
    dispatch_date  DATE,
    delivered_date DATE NULL,
    status         VARCHAR(12) NOT NULL DEFAULT 'Dispatched', -- Dispatched / In Transit / Delivered
    FOREIGN KEY (order_id) REFERENCES customer_orders(order_id) ON DELETE CASCADE
);

-- ---------- logins only (no sample products or orders) ----------
INSERT INTO users (username, password, full_name, role) VALUES
 ('admin',  SHA2('admin123',256),  'System Administrator', 'Admin'),
 ('store',  SHA2('store123',256),  'Alice Uwase',          'Warehouse Manager'),
 ('buyer',  SHA2('buyer123',256),  'Eric Habimana',        'Procurement Officer'),
 ('sales',  SHA2('sales123',256),  'Grace Mukamana',       'Sales Officer'),
 ('driver', SHA2('driver123',256), 'Jean Bosco Nkurunziza','Logistics Officer');
