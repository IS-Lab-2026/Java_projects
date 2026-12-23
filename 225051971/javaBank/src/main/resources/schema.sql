-- UniBank SQLite Relational Schema (3 core tables)

CREATE TABLE IF NOT EXISTS students (
    student_id     TEXT PRIMARY KEY,
    name           TEXT NOT NULL,
    pin_hash       TEXT NOT NULL,
    wallet_balance REAL NOT NULL DEFAULT 0.0,
    monthly_budget REAL NOT NULL DEFAULT 500000.0
);

CREATE TABLE IF NOT EXISTS student_loans (
    loan_id           INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id        TEXT NOT NULL,
    purpose           TEXT NOT NULL,
    amount            REAL NOT NULL,
    semester_due_date TEXT NOT NULL,
    status            TEXT NOT NULL CHECK (status IN ('ACTIVE', 'REPAID', 'OVERDUE')),
    FOREIGN KEY (student_id) REFERENCES students(student_id)
);

CREATE TABLE IF NOT EXISTS transactions (
    record_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id  TEXT NOT NULL,
    category    TEXT NOT NULL,
    amount      REAL NOT NULL,
    description TEXT NOT NULL,
    timestamp   TEXT NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id)
);
