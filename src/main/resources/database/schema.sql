CREATE DATABASE IF NOT EXISTS womenshop;
USE womenshop;

CREATE TABLE IF NOT EXISTS financials (
    id INT PRIMARY KEY AUTO_INCREMENT,
    capital DOUBLE DEFAULT 30000.0,
    total_revenue DOUBLE DEFAULT 0.0,
    total_cost DOUBLE DEFAULT 0.0
);

INSERT IGNORE INTO financials (id, capital, total_revenue, total_cost) VALUES (1, 30000.0, 0.0, 0.0);

CREATE TABLE IF NOT EXISTS products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    purchase_price DOUBLE NOT NULL,
    sale_price DOUBLE NOT NULL,
    discount_price DOUBLE DEFAULT 0.0,
    stock_quantity INT DEFAULT 0,
    product_type VARCHAR(50) NOT NULL -- 'CLOTHING', 'SHOES', 'ACCESSORY'
);

CREATE TABLE IF NOT EXISTS clothing (
    product_id INT PRIMARY KEY,
    size INT NOT NULL,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS shoes (
    product_id INT PRIMARY KEY,
    size INT NOT NULL,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- Accessories have no extra fields but we keep the pattern if needed, or just map them directly.
-- For now, Accessory objects will just use the products table.
