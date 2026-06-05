-- ==========================================================
--  SELS - Smart Gadget Store
--  Database Schema
--  Run this file once to initialize the PostgreSQL database.
-- ==========================================================

-- Create the database (run manually as superuser if needed):
-- CREATE DATABASE sels_db;
-- \c sels_db;

-- ----------------------------------------------------------
-- Table: products
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS products (
    id               SERIAL PRIMARY KEY,
    name             VARCHAR(100)   NOT NULL,
    price            DECIMAL(15, 2) NOT NULL CHECK (price >= 0),
    stock            INT            NOT NULL DEFAULT 0 CHECK (stock >= 0),
    category         VARCHAR(50),
    product_type     VARCHAR(20)    NOT NULL CHECK (product_type IN ('PHYSICAL', 'DIGITAL')),
    -- Physical-only fields
    weight_kg        DECIMAL(8, 2),
    warranty_months  INT,
    -- Digital-only fields
    file_size_mb     DECIMAL(8, 2),
    license_key      VARCHAR(100)
);

-- ----------------------------------------------------------
-- Table: customers
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS customers (
    id    SERIAL PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    phone VARCHAR(20)
);

-- ----------------------------------------------------------
-- Table: transactions
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS transactions (
    id               SERIAL PRIMARY KEY,
    customer_id      INT            REFERENCES customers(id) ON DELETE SET NULL,
    transaction_date TIMESTAMP      NOT NULL DEFAULT NOW(),
    total_amount     DECIMAL(15, 2) NOT NULL
);

-- ----------------------------------------------------------
-- Table: transaction_items
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS transaction_items (
    id             SERIAL PRIMARY KEY,
    transaction_id INT            REFERENCES transactions(id) ON DELETE CASCADE,
    product_id     INT            REFERENCES products(id)     ON DELETE SET NULL,
    quantity       INT            NOT NULL CHECK (quantity > 0),
    subtotal       DECIMAL(15, 2) NOT NULL
);

-- ----------------------------------------------------------
-- Indexes for frequent queries
-- ----------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_products_name       ON products (LOWER(name));
CREATE INDEX IF NOT EXISTS idx_transaction_items_tx ON transaction_items (transaction_id);
CREATE INDEX IF NOT EXISTS idx_transaction_items_prod ON transaction_items (product_id);
