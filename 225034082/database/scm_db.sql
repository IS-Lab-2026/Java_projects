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

-- ---------- sample data ----------
INSERT INTO users (username, password, full_name, role) VALUES
 ('admin',  SHA2('admin123',256),  'System Administrator', 'Admin'),
 ('store',  SHA2('store123',256),  'Alice Uwase',          'Warehouse Manager'),
 ('buyer',  SHA2('buyer123',256),  'Eric Habimana',        'Procurement Officer'),
 ('sales',  SHA2('sales123',256),  'Grace Mukamana',       'Sales Officer'),
 ('driver', SHA2('driver123',256), 'Jean Bosco Nkurunziza','Logistics Officer');

INSERT INTO suppliers (name, phone, email, address) VALUES
 ('Kigali Fresh Foods',      '0788111111', 'info@kigalifresh.rw',  'Kigali, Nyabugogo'),
 ('Rwanda Packaging Ltd',    '0788222222', 'sales@rwpack.rw',      'Kigali, Kicukiro'),
 ('Musanze Agro Supplies',   '0788333333', 'agro@musanze.rw',      'Musanze, Muhoza');

INSERT INTO products (name, category, unit_price, stock, reorder_level, supplier_id) VALUES
 ('Rice 25kg bag',     'Food',      32000, 120, 30, 1),
 ('Maize flour 10kg',  'Food',      11000,  15, 25, 3),
 ('Cooking oil 5L',    'Food',      14500,  60, 20, 1),
 ('Carton box (large)','Packaging',   800, 400, 100, 2),
 ('Plastic wrap roll', 'Packaging',  6500,   8, 15, 2),
 ('Irish potatoes 50kg','Produce',  21000,  45, 20, 3);

INSERT INTO stock_movements (product_id, move_type, quantity, reason, moved_by) VALUES
 (1,'IN',120,'Opening stock','admin'),(2,'IN',15,'Opening stock','admin'),
 (3,'IN',60,'Opening stock','admin'),(4,'IN',400,'Opening stock','admin'),
 (5,'IN',8,'Opening stock','admin'),(6,'IN',45,'Opening stock','admin');

INSERT INTO purchase_orders (supplier_id, product_id, quantity, order_date, expected_date, received_date, status, created_by) VALUES
 (1,1,50,'2026-11-01','2026-11-10','2026-11-09','Received','buyer'),
 (2,4,200,'2026-11-05','2026-11-12','2026-11-18','Received','buyer'),
 (3,2,100,'2026-12-01','2026-12-12',NULL,'Approved','buyer'),
 (2,5,40,'2026-12-05','2026-12-15',NULL,'Pending','buyer');

INSERT INTO customer_orders (customer_name, product_id, quantity, total, order_date, status, created_by) VALUES
 ('Nyamirambo Supermarket',1,10,320000,'2026-12-01','Delivered','sales'),
 ('Huye Wholesale',3,12,174000,'2026-12-04','Packed','sales'),
 ('Remera Minimart',6,5,105000,'2026-12-06','Pending','sales');

INSERT INTO shipments (order_id, vehicle, driver, destination, dispatch_date, delivered_date, status) VALUES
 (1,'RAB 123 A','Jean Bosco','Nyamirambo, Kigali','2026-12-02','2026-12-02','Delivered');
