-- Run this script in MySQL Workbench. Safe to run again: no DROP statements.
CREATE DATABASE IF NOT EXISTS karenreserve CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE karenreserve;

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
);
CREATE TABLE IF NOT EXISTS restaurant_tables (
    table_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    table_number INT NOT NULL UNIQUE,
    capacity INT NOT NULL
);
CREATE TABLE IF NOT EXISTS table_reservations (
    table_reservation_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    table_id BIGINT NOT NULL,
    reservation_date DATE NOT NULL,
    reservation_time TIME NOT NULL,
    party_size INT NOT NULL,
    contact_number VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (table_id) REFERENCES restaurant_tables(table_id),
    INDEX ix_table_slot (table_id, reservation_date, reservation_time)
);
CREATE TABLE IF NOT EXISTS menu_items (
    menu_item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    available_portions INT NOT NULL
);
CREATE TABLE IF NOT EXISTS food_reservations (
    food_reservation_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    table_reservation_id BIGINT NULL,
    reservation_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (table_reservation_id) REFERENCES table_reservations(table_reservation_id)
);
CREATE TABLE IF NOT EXISTS food_reservation_items (
    item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    food_reservation_id BIGINT NOT NULL,
    menu_item_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    FOREIGN KEY (food_reservation_id) REFERENCES food_reservations(food_reservation_id),
    FOREIGN KEY (menu_item_id) REFERENCES menu_items(menu_item_id)
);

INSERT IGNORE INTO restaurant_tables (table_id, table_number, capacity) VALUES
(1,1,2),(2,2,2),(3,3,4),(4,4,4),(5,5,6),(6,6,8);
INSERT IGNORE INTO menu_items (menu_item_id, name, category, price, available_portions) VALUES
(1,'Chicken Inasal','Mains',189.00,20),
(2,'Pork Sisig','Mains',249.00,18),
(3,'Grilled Bangus','Mains',229.00,12),
(4,'Garlic Rice','Sides',45.00,40),
(5,'Lumpiang Shanghai','Sides',129.00,20),
(6,'Mango Float','Desserts',99.00,15),
(7,'Iced Tea','Drinks',65.00,30),
(8,'Calamansi Juice','Drinks',75.00,25);
