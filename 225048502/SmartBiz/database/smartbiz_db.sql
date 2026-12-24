
CREATE DATABASE IF NOT EXISTS smartbiz_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smartbiz_db;

CREATE TABLE IF NOT EXISTS categories (
  category_id INT AUTO_INCREMENT PRIMARY KEY,
  category_name VARCHAR(100) NOT NULL UNIQUE,
  transaction_type ENUM('SALE','COGS','EXPENSE') NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transactions (
  transaction_id INT AUTO_INCREMENT PRIMARY KEY,
  reference_no VARCHAR(30) NOT NULL UNIQUE,
  transaction_date DATE NOT NULL,
  transaction_type ENUM('SALE','COGS','EXPENSE') NOT NULL,
  category_id INT NOT NULL,
  item_or_description VARCHAR(200) NOT NULL,
  quantity INT NOT NULL DEFAULT 1,
  unit_price DECIMAL(12,2) NOT NULL,
  total_amount DECIMAL(12,2) NOT NULL,
  payment_method ENUM('Cash','Mobile Money','Bank Transfer','Card') DEFAULT 'Cash',
  notes TEXT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_transactions_category FOREIGN KEY(category_id) REFERENCES categories(category_id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT chk_quantity CHECK (quantity > 0),
  CONSTRAINT chk_prices CHECK (unit_price > 0 AND total_amount > 0)
) ENGINE=InnoDB;

INSERT IGNORE INTO categories(category_name,transaction_type) VALUES
('Retail Sales','SALE'),('Wholesale Sales','SALE'),
('Stock Purchases','COGS'),('Packaging Materials','COGS'),
('Rent','EXPENSE'),('Utilities','EXPENSE'),('Transport','EXPENSE'),('Salaries','EXPENSE'),('Internet','EXPENSE');

INSERT IGNORE INTO transactions(reference_no,transaction_date,transaction_type,category_id,item_or_description,quantity,unit_price,total_amount,payment_method,notes)
SELECT 'SBZ-2026-0001','2026-01-05','SALE',category_id,'Daily shop sales',1,185000,185000,'Cash','Opening sample sale' FROM categories WHERE category_name='Retail Sales';
INSERT IGNORE INTO transactions(reference_no,transaction_date,transaction_type,category_id,item_or_description,quantity,unit_price,total_amount,payment_method,notes)
SELECT 'SBZ-2026-0002','2026-01-05','COGS',category_id,'Beverages and groceries stock',1,92000,92000,'Mobile Money','Stock replenishment' FROM categories WHERE category_name='Stock Purchases';
INSERT IGNORE INTO transactions(reference_no,transaction_date,transaction_type,category_id,item_or_description,quantity,unit_price,total_amount,payment_method,notes)
SELECT 'SBZ-2026-0003','2026-01-06','EXPENSE',category_id,'Monthly shop rent allocation',1,45000,45000,'Bank Transfer','Operating cost' FROM categories WHERE category_name='Rent';
INSERT IGNORE INTO transactions(reference_no,transaction_date,transaction_type,category_id,item_or_description,quantity,unit_price,total_amount,payment_method,notes)
SELECT 'SBZ-2026-0004','2026-01-07','SALE',category_id,'Retail counter sales',1,236500,236500,'Mobile Money','' FROM categories WHERE category_name='Retail Sales';
INSERT IGNORE INTO transactions(reference_no,transaction_date,transaction_type,category_id,item_or_description,quantity,unit_price,total_amount,payment_method,notes)
SELECT 'SBZ-2026-0005','2026-01-07','COGS',category_id,'Packaging and carrier bags',1,18000,18000,'Cash','' FROM categories WHERE category_name='Packaging Materials';
INSERT IGNORE INTO transactions(reference_no,transaction_date,transaction_type,category_id,item_or_description,quantity,unit_price,total_amount,payment_method,notes)
SELECT 'SBZ-2026-0006','2026-01-08','EXPENSE',category_id,'Electricity and water',1,12500,12500,'Cash','Utilities' FROM categories WHERE category_name='Utilities';
