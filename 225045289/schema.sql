-- PocketPlan SQLite Database Schema
-- Automatically executed by BudgetModel on startup

CREATE TABLE IF NOT EXISTS users (
    pocket_plan_id TEXT PRIMARY KEY,
    full_name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password_hash TEXT NOT NULL,
    wallet_balance REAL NOT NULL,
    currency TEXT NOT NULL,
    time_frame TEXT NOT NULL,
    total_period_days INTEGER NOT NULL,
    days_left INTEGER NOT NULL,
    period_income REAL NOT NULL,
    savings_goal REAL NOT NULL,
    limit_food REAL NOT NULL DEFAULT 0,
    limit_transport REAL NOT NULL DEFAULT 0,
    limit_rent_bills REAL NOT NULL DEFAULT 0,
    limit_data_airtime REAL NOT NULL DEFAULT 0,
    limit_savings REAL NOT NULL DEFAULT 0,
    limit_unidentified REAL NOT NULL DEFAULT 0,
    limit_other REAL NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS month_plans (
    pocket_plan_id TEXT NOT NULL,
    year_month TEXT NOT NULL,
    income REAL NOT NULL,
    savings_goal REAL NOT NULL,
    limit_food REAL NOT NULL DEFAULT 0,
    limit_transport REAL NOT NULL DEFAULT 0,
    limit_rent_bills REAL NOT NULL DEFAULT 0,
    limit_data_airtime REAL NOT NULL DEFAULT 0,
    limit_savings REAL NOT NULL DEFAULT 0,
    limit_unidentified REAL NOT NULL DEFAULT 0,
    limit_other REAL NOT NULL DEFAULT 0,
    PRIMARY KEY (pocket_plan_id, year_month),
    FOREIGN KEY (pocket_plan_id) REFERENCES users(pocket_plan_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS expenses (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    pocket_plan_id TEXT NOT NULL,
    year_month TEXT NOT NULL,
    category TEXT NOT NULL,
    description TEXT NOT NULL,
    amount REAL NOT NULL,
    expense_date TEXT NOT NULL,
    FOREIGN KEY (pocket_plan_id) REFERENCES users(pocket_plan_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS transactions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    pocket_plan_id TEXT NOT NULL,
    year_month TEXT NOT NULL,
    timestamp TEXT NOT NULL,
    tx_type TEXT NOT NULL,
    category TEXT NOT NULL,
    description TEXT NOT NULL,
    amount REAL NOT NULL,
    balance_after REAL NOT NULL,
    FOREIGN KEY (pocket_plan_id) REFERENCES users(pocket_plan_id) ON DELETE CASCADE
);
