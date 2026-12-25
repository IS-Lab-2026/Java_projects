CREATE DATABASE IF NOT EXISTS umutungo_db;
USE umutungo_db;

CREATE TABLE IF NOT EXISTS plots (
    id INT AUTO_INCREMENT PRIMARY KEY,
    plot_code VARCHAR(50) NOT NULL UNIQUE,
    owner_name VARCHAR(120) NOT NULL,
    location VARCHAR(120) NOT NULL,
    area_sqm DOUBLE NOT NULL,
    total_price DECIMAL(15, 2) NOT NULL,
    amount_paid DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATE NOT NULL DEFAULT (CURRENT_DATE)
);

CREATE TABLE IF NOT EXISTS installments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    plot_id INT NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    payment_date DATE NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    receipt_ref VARCHAR(100) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_installments_plot
        FOREIGN KEY (plot_id) REFERENCES plots(id)
        ON DELETE CASCADE
);
