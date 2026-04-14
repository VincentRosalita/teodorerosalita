-- Run this script in your SQLite database (InterCafe.db) to create all tables.
-- You can run it from: DB Browser for SQLite, or: sqlite3 InterCafe.db < init_database.sql

-- Users table (existing)
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    email TEXT NOT NULL,
    role TEXT DEFAULT 'user'
);

-- Membership levels (required by admin dashboard)
CREATE TABLE IF NOT EXISTS membership_levels (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    discount_pct REAL DEFAULT 0,
    discount_amount REAL DEFAULT 0
);

-- Customers table (user_id links to users so they can access View Balance)
CREATE TABLE IF NOT EXISTS customers (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name TEXT NOT NULL,
    membership_id INTEGER NOT NULL DEFAULT 1,
    balance REAL DEFAULT 0,
    total_topup REAL DEFAULT 0,
    spending REAL DEFAULT 0,
    duration_minutes INTEGER DEFAULT 0,
    user_id INTEGER,
    FOREIGN KEY (membership_id) REFERENCES membership_levels(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Enforce 1 customer per user (multiple NULLs allowed)
CREATE UNIQUE INDEX IF NOT EXISTS idx_customers_user_id ON customers(user_id);

-- Session tracking (deduct balance while user is active)
CREATE TABLE IF NOT EXISTS customer_sessions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    customer_id INTEGER NOT NULL,
    user_id INTEGER NOT NULL,
    start_ts TEXT NOT NULL,
    end_ts TEXT,
    last_tick_ts TEXT NOT NULL,
    minutes_used INTEGER DEFAULT 0,
    cost REAL DEFAULT 0,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);
CREATE INDEX IF NOT EXISTS idx_customer_sessions_open ON customer_sessions(user_id, end_ts);

-- Seed membership levels (only if table is empty)
INSERT INTO membership_levels (name, discount_pct, discount_amount)
SELECT 'NORMAL', 0, 0
UNION ALL SELECT 'Silver VIP Card', 0.05, 5
UNION ALL SELECT 'Gold VIP Card', 0.10, 10
UNION ALL SELECT 'Platinum VIP Card', 0.15, 15
WHERE (SELECT COUNT(*) FROM membership_levels) = 0;
