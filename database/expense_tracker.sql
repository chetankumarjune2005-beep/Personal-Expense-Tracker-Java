-- =====================================================================
-- Personal Expense Tracker - Database Setup Script
-- Run this entire file in MySQL Workbench, phpMyAdmin, or the mysql CLI
-- to create the database and all required tables.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS expense_tracker;
USE expense_tracker;

-- ---------------------------------------------------------------------
-- Table: expenses
-- Stores every individual expense entry.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS expenses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    category VARCHAR(50) NOT NULL,
    expense_date DATE NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- Table: budgets
-- Stores one budget amount per month/year. The UNIQUE constraint means
-- setting a budget for a month that already has one will overwrite it
-- (handled in Java via "INSERT ... ON DUPLICATE KEY UPDATE").
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS budgets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    month INT NOT NULL,
    year INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    UNIQUE KEY uq_month_year (month, year)
);

-- ---------------------------------------------------------------------
-- Optional: a few sample rows so the dashboard isn't empty the first
-- time you run the app. Feel free to delete these later.
-- ---------------------------------------------------------------------
INSERT INTO expenses (title, amount, category, expense_date, description) VALUES
('Grocery shopping', 1450.00, 'Food', CURDATE(), 'Weekly groceries from supermarket'),
('Bus pass', 800.00, 'Travel', CURDATE(), 'Monthly bus pass recharge'),
('Electricity bill', 2100.00, 'Bills', CURDATE(), 'Monthly electricity bill');

INSERT INTO budgets (month, year, amount) VALUES
(MONTH(CURDATE()), YEAR(CURDATE()), 15000.00)
ON DUPLICATE KEY UPDATE amount = VALUES(amount);
