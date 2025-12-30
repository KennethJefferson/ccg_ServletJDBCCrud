-- ============================================================
-- SQL Script: Insert Sample Data
-- Project: Servlet JDBC CRUD Application
-- Database: Oracle
--
-- This script inserts sample data into the LOGIN table
-- for testing the application.
--
-- Based on Java Servlets Tutorial - JDBC Series (Parts 52-57)
-- ============================================================

-- ============================================================
-- DML (Data Manipulation Language) Commands
-- INSERT - Adds new rows to a table
-- ============================================================

-- Clear existing data (optional - for clean testing)
-- DELETE FROM login;

-- ============================================================
-- Insert Sample Users
--
-- Using the sequence to generate unique IDs:
-- login_seq.NEXTVAL gets the next value from the sequence
-- ============================================================

-- User 1: Basic test user (from tutorial)
INSERT INTO login (user_id, user_name, password, email)
VALUES (login_seq.NEXTVAL, 'user1', 'pass1', 'user1@example.com');

-- User 2: Another test user (from tutorial)
INSERT INTO login (user_id, user_name, password, email)
VALUES (login_seq.NEXTVAL, 'user2', 'pass2', 'user2@example.com');

-- User 3: Admin user
INSERT INTO login (user_id, user_name, password, email)
VALUES (login_seq.NEXTVAL, 'admin', 'admin123', 'admin@example.com');

-- User 4: Test user without email
INSERT INTO login (user_id, user_name, password)
VALUES (login_seq.NEXTVAL, 'testuser', 'testpass');

-- User 5: Inactive user
INSERT INTO login (user_id, user_name, password, email, is_active)
VALUES (login_seq.NEXTVAL, 'inactive_user', 'password', 'inactive@example.com', 'N');

-- ============================================================
-- TCL (Transaction Control Language) Commands
-- COMMIT - Saves all changes permanently
--
-- IMPORTANT: INSERT is a DML statement.
-- Changes are not saved until you COMMIT!
-- ============================================================

COMMIT;

-- ============================================================
-- Verify Data Insertion
-- ============================================================

-- Select all users
SELECT * FROM login;

-- Select specific columns
SELECT user_id, user_name, email, is_active FROM login;

-- Count users
SELECT COUNT(*) AS total_users FROM login;

-- Count active users
SELECT COUNT(*) AS active_users FROM login WHERE is_active = 'Y';

PROMPT
PROMPT ============================================================
PROMPT Sample data inserted successfully!
PROMPT
PROMPT Test Credentials:
PROMPT   Username: user1    Password: pass1
PROMPT   Username: user2    Password: pass2
PROMPT   Username: admin    Password: admin123
PROMPT   Username: testuser Password: testpass
PROMPT ============================================================
