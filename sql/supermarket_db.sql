-- Supermarket Stock Management System Database Script
-- Compatible with MySQL 8.0+

CREATE DATABASE IF NOT EXISTS supermarket_stock_db;
USE supermarket_stock_db;

-- Users table: stores ADMIN and STAFF accounts with salted PBKDF2 password hashes
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'STAFF') NOT NULL DEFAULT 'STAFF',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Products table: stores supermarket inventory items
CREATE TABLE IF NOT EXISTS products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(120) NOT NULL,
    category VARCHAR(80) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    price DECIMAL(10, 2) NOT NULL,
    reorder_level INT NOT NULL DEFAULT 10,
    CONSTRAINT chk_products_quantity CHECK (quantity >= 0),
    CONSTRAINT chk_products_price CHECK (price > 0),
    CONSTRAINT chk_products_reorder CHECK (reorder_level >= 0)
);

-- Seed default accounts (idempotent via INSERT IGNORE)
-- Admin credentials: username = 'admin', password = 'admin123'
-- Staff credentials: username = 'staff', password = 'staff123'
INSERT IGNORE INTO users (name, username, password_hash, role) VALUES
    ('Store Administrator', 'admin', '65536:hU1/a3gnnXj1Xa2U3OrltA==:pL5dgdBJYE5xOEN9k5nKkv/guNlcWorX6ZxScrCCG0Y=', 'ADMIN'),
    ('Store Staff', 'staff', '65536:AKCzcZ3otKw36MuSCwawKg==:YzAKet3jcpBWEJM/BNGHFF9HWeAixII1PBgFFw7xOzQ=', 'STAFF');

-- Sample inventory products (includes in-stock, low-stock, and out-of-stock items)
INSERT INTO products (product_name, category, quantity, price, reorder_level)
SELECT * FROM (
    SELECT 'Basmati Rice 5kg' AS product_name, 'Grains' AS category, 45 AS quantity, 420.00 AS price, 10 AS reorder_level
    UNION ALL SELECT 'Whole Wheat Flour 5kg', 'Grains', 8, 240.00, 12
    UNION ALL SELECT 'Sunflower Oil 1L', 'Cooking Oil', 30, 155.00, 10
    UNION ALL SELECT 'Fresh Whole Milk 1L', 'Dairy', 5, 65.00, 15
    UNION ALL SELECT 'Cheddar Cheese 200g', 'Dairy', 0, 180.00, 8
    UNION ALL SELECT 'Brown Bread Loaf', 'Bakery', 18, 45.00, 10
    UNION ALL SELECT 'Arabica Coffee 250g', 'Beverages', 4, 350.00, 6
    UNION ALL SELECT 'Green Tea 25 Bags', 'Beverages', 0, 140.00, 10
    UNION ALL SELECT 'Organic Apples 1kg', 'Produce', 25, 190.00, 8
    UNION ALL SELECT 'Dishwash Liquid 500ml', 'Household', 22, 110.00, 10
) AS seed_products
WHERE NOT EXISTS (SELECT 1 FROM products LIMIT 1);
