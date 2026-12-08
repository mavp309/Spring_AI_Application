-- 1. Create and select the database
CREATE DATABASE IF NOT EXISTS shopdb;
USE shopdb;

-- 2. Reset tables if re-running the script
DROP TABLE IF EXISTS invoice_items;
DROP TABLE IF EXISTS invoices;
DROP TABLE IF EXISTS products;

-- 3. Create tables
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    stock_quantity INT NOT NULL
);

CREATE TABLE invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE invoice_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    FOREIGN KEY (invoice_id) REFERENCES invoices(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- 4. Insert dummy products (includes an out-of-stock item for testing)
INSERT INTO products (name, price, stock_quantity) VALUES
('Whole Milk', 3.50, 25),
('Sourdough Bread', 4.25, 12),
('Organic Eggs (12-pack)', 5.80, 0),
('Red Apples', 1.20, 60),
('Arabica Coffee Beans', 14.99, 8),
('Cheddar Cheese', 6.40, 15),
('Basmati Rice (5kg)', 11.50, 20),
('Olive Oil (1L)', 12.75, 5);

-- 5. Insert dummy invoices
INSERT INTO invoices (invoice_number) VALUES
('INV-101'),
('INV-102'),
('INV-103');

-- 6. Link products and quantities to each invoice
-- INV-101: 2x Whole Milk, 1x Sourdough Bread, 6x Red Apples (Total: 18.45)
INSERT INTO invoice_items (invoice_id, product_id, quantity) VALUES
(1, 1, 2),
(1, 2, 1),
(1, 4, 6);

-- INV-102: 1x Arabica Coffee Beans, 3x Whole Milk (Total: 25.49)
INSERT INTO invoice_items (invoice_id, product_id, quantity) VALUES
(2, 5, 1),
(2, 1, 3);

-- INV-103: 2x Cheddar Cheese, 1x Olive Oil (1L), 1x Basmati Rice (5kg) (Total: 37.05)
INSERT INTO invoice_items (invoice_id, product_id, quantity) VALUES
(3, 6, 2),
(3, 8, 1),
(3, 7, 1);