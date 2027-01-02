-- MediCareX: remaining-module database setup
-- Run this in MySQL Workbench after selecting the medicare_db schema.

USE medicare_db;

-- The existing medications table must contain:
-- medication_id, medication_name, patient_id, quantity_per_dose,
-- compartment_number, stock_quantity, refill_threshold.
--
-- The existing medication_schedules table must contain:
-- schedule_id, medication_id, scheduled_time, days_of_week, is_active.

CREATE TABLE IF NOT EXISTS dose_logs (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    schedule_id INT NOT NULL,
    scheduled_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    confirmed_at DATETIME NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dose_schedule
        FOREIGN KEY (schedule_id)
        REFERENCES medication_schedules(schedule_id)
        ON DELETE CASCADE,
    CONSTRAINT uq_schedule_dose
        UNIQUE (schedule_id, scheduled_date)
);

-- Optional verification:
SELECT * FROM dose_logs ORDER BY scheduled_date DESC, log_id DESC;
