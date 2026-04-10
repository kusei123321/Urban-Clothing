-- MIGRATE database to URBAN CLOTHING schema
-- Run this in SQLiteStudio on your user database if tables have old structure

-- 1. Ensure tbl_products has URBAN CLOTHING columns
-- If you have old schema (product_name, bread_type, stock), run these to add new columns:
-- (Skip if tbl_products already has name, description, quantity, category)

-- Add new columns to tbl_products if missing (run each line separately, ignore errors if column exists)
ALTER TABLE tbl_products ADD COLUMN name TEXT;
ALTER TABLE tbl_products ADD COLUMN description TEXT;
ALTER TABLE tbl_products ADD COLUMN quantity INTEGER DEFAULT 0;
ALTER TABLE tbl_products ADD COLUMN category TEXT;

-- Copy data from old columns to new (if you had product_name, bread_type, stock)
UPDATE tbl_products SET name = product_name WHERE name IS NULL AND product_name IS NOT NULL;
UPDATE tbl_products SET description = bread_type WHERE description IS NULL AND bread_type IS NOT NULL;
UPDATE tbl_products SET quantity = stock WHERE quantity = 0 AND stock IS NOT NULL;

-- 2. Create tbl_orders if not exists
CREATE TABLE IF NOT EXISTS tbl_orders (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    product_id INTEGER,
    product_name TEXT,
    quantity INTEGER DEFAULT 1,
    unit_price REAL,
    total REAL,
    order_date TEXT,
    status TEXT DEFAULT 'Pending'
);

-- 3. Create tbl_checkout if not exists
CREATE TABLE IF NOT EXISTS tbl_checkout (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    order_id INTEGER,
    user_id INTEGER,
    transaction_id TEXT,
    customer_name TEXT,
    phone_number TEXT,
    address TEXT,
    payment_mode TEXT,
    checkout_date TEXT
);

-- 4. Create tbl_ratings if not exists
CREATE TABLE IF NOT EXISTS tbl_ratings (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    order_id INTEGER,
    user_id INTEGER,
    product_id INTEGER,
    product_name TEXT,
    rating INTEGER DEFAULT 0,
    created_at TEXT,
    review TEXT
);

-- 5. tbl_register: Your schema uses "id" as PK - that's correct.
--    The app's login uses column 1 for user id, which works with "id".
