-- URBAN CLOTHING Database Schema
-- Run this script to set up or reset the database for Urban Clothing

-- Users (registration / login)
CREATE TABLE IF NOT EXISTS tbl_register (
    r_id INTEGER PRIMARY KEY AUTOINCREMENT,
    f_name TEXT,
    l_name TEXT,
    email TEXT,
    username TEXT,
    password TEXT,
    status TEXT DEFAULT 'Active',
    type TEXT DEFAULT 'user'
);

-- Products (Urban Clothing)
CREATE TABLE IF NOT EXISTS tbl_products (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT,
    description TEXT,
    price REAL DEFAULT 0,
    quantity INTEGER DEFAULT 0,
    category TEXT
);

-- Orders (one row per product in an order)
CREATE TABLE IF NOT EXISTS tbl_orders (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    product_id INTEGER,
    product_name TEXT,
    quantity INTEGER DEFAULT 1,
    unit_price REAL,
    total REAL,
    order_date TEXT,
    status TEXT DEFAULT 'Pending',
    order_group_id INTEGER
);

-- Checkout summary (one per order group)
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

-- Ratings / reviews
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
