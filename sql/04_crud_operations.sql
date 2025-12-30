-- ============================================================
-- SQL Script: CRUD Operations Examples
-- Project: Servlet JDBC CRUD Application
-- Database: Oracle
--
-- This script demonstrates all CRUD operations:
-- CREATE (INSERT), READ (SELECT), UPDATE, DELETE
--
-- Based on Java Servlets Tutorial - JDBC Series (Parts 52-57)
-- ============================================================


-- ============================================================
-- SQL COMMAND CATEGORIES
-- ============================================================
--
-- DDL (Data Definition Language):
--   CREATE, ALTER, DROP, TRUNCATE, RENAME
--
-- DML (Data Manipulation Language):
--   SELECT, INSERT, UPDATE, DELETE
--
-- DCL (Data Control Language):
--   GRANT, REVOKE
--
-- TCL (Transaction Control Language):
--   COMMIT, ROLLBACK, SAVEPOINT
-- ============================================================


-- ============================================================
-- CREATE Operation (INSERT)
-- Adds new rows to a table
-- ============================================================

-- Basic INSERT with all columns
INSERT INTO login (user_id, user_name, password, email, created_date, is_active)
VALUES (login_seq.NEXTVAL, 'newuser1', 'newpass1', 'new1@example.com', SYSDATE, 'Y');

-- INSERT with only required columns (others get default values)
INSERT INTO login (user_id, user_name, password)
VALUES (login_seq.NEXTVAL, 'newuser2', 'newpass2');

-- INSERT with explicit column list (recommended practice)
INSERT INTO login (user_id, user_name, password, email)
VALUES (login_seq.NEXTVAL, 'newuser3', 'newpass3', 'new3@example.com');

-- IMPORTANT: Commit to save changes!
COMMIT;


-- ============================================================
-- READ Operation (SELECT)
-- Retrieves data from tables
-- ============================================================

-- Select all columns and all rows
SELECT * FROM login;

-- Select specific columns
SELECT user_id, user_name, email FROM login;

-- Select with alias (rename column in output)
SELECT user_name AS "Username", email AS "Email Address" FROM login;

-- Select with WHERE clause (filter rows)
SELECT * FROM login WHERE user_name = 'user1';

-- Select with comparison operators
SELECT * FROM login WHERE user_id > 2;
SELECT * FROM login WHERE is_active = 'Y';
SELECT * FROM login WHERE email IS NOT NULL;

-- Select with LIKE pattern matching
SELECT * FROM login WHERE user_name LIKE 'user%';    -- Starts with 'user'
SELECT * FROM login WHERE email LIKE '%@example.com'; -- Ends with '@example.com'
SELECT * FROM login WHERE user_name LIKE '%2%';       -- Contains '2'

-- Select with AND/OR conditions
SELECT * FROM login WHERE is_active = 'Y' AND email IS NOT NULL;
SELECT * FROM login WHERE user_name = 'user1' OR user_name = 'user2';

-- Select with IN operator
SELECT * FROM login WHERE user_name IN ('user1', 'user2', 'admin');

-- Select with BETWEEN operator
SELECT * FROM login WHERE user_id BETWEEN 1 AND 5;

-- Select with ORDER BY (sorting)
SELECT * FROM login ORDER BY user_name ASC;           -- Ascending (A-Z)
SELECT * FROM login ORDER BY created_date DESC;       -- Descending (newest first)
SELECT * FROM login ORDER BY is_active, user_name;    -- Multiple columns

-- Select with aggregate functions
SELECT COUNT(*) AS total_users FROM login;
SELECT COUNT(*) AS active_users FROM login WHERE is_active = 'Y';
SELECT MIN(user_id), MAX(user_id) FROM login;

-- Select with GROUP BY
SELECT is_active, COUNT(*) AS count
FROM login
GROUP BY is_active;

-- Select with HAVING (filter after GROUP BY)
SELECT is_active, COUNT(*) AS count
FROM login
GROUP BY is_active
HAVING COUNT(*) > 1;

-- Select with DISTINCT (unique values)
SELECT DISTINCT is_active FROM login;


-- ============================================================
-- UPDATE Operation
-- Modifies existing rows in a table
-- ============================================================

-- Update a single column for one row
UPDATE login
SET email = 'updated@example.com'
WHERE user_name = 'user1';

-- Update multiple columns
UPDATE login
SET email = 'newemail@example.com', is_active = 'N'
WHERE user_name = 'user2';

-- Update with calculated value
UPDATE login
SET password = 'new' || password  -- Concatenate 'new' to existing password
WHERE user_id = 1;

-- Update all rows (DANGEROUS - no WHERE clause!)
-- UPDATE login SET is_active = 'Y';  -- Updates ALL rows!

-- Update with subquery
UPDATE login
SET email = (SELECT 'admin@company.com' FROM dual)
WHERE user_name = 'admin';

-- IMPORTANT: Commit to save changes!
COMMIT;


-- ============================================================
-- DELETE Operation
-- Removes rows from a table
-- ============================================================

-- Delete a specific row
DELETE FROM login WHERE user_name = 'newuser1';

-- Delete with multiple conditions
DELETE FROM login
WHERE is_active = 'N' AND created_date < SYSDATE - 30;

-- Delete all rows (DANGEROUS!)
-- DELETE FROM login;  -- Removes ALL rows but keeps table structure

-- IMPORTANT: Commit to save changes!
COMMIT;


-- ============================================================
-- TRANSACTION CONTROL (TCL)
-- Managing transactions
-- ============================================================

-- COMMIT: Save all changes permanently
COMMIT;

-- ROLLBACK: Undo all changes since last COMMIT
-- ROLLBACK;

-- SAVEPOINT: Create a checkpoint within a transaction
SAVEPOINT sp1;

INSERT INTO login (user_id, user_name, password)
VALUES (login_seq.NEXTVAL, 'temp_user', 'temp_pass');

-- Rollback to savepoint (undo changes after savepoint)
ROLLBACK TO sp1;

-- Auto-commit in SQL*Plus
-- SET AUTOCOMMIT ON;  -- Each statement is committed immediately
-- SET AUTOCOMMIT OFF; -- Manual commit required (default)


-- ============================================================
-- Combined Examples (Real-World Scenarios)
-- ============================================================

-- Scenario 1: Login Validation Query
-- (What the servlet executes during login)
SELECT password
FROM login
WHERE user_name = 'user1';

-- Scenario 2: Check if username exists before registration
SELECT COUNT(*)
FROM login
WHERE user_name = 'newusername';

-- Scenario 3: Get user details for profile display
SELECT user_id, user_name, email, created_date, is_active
FROM login
WHERE user_name = 'user1';

-- Scenario 4: Deactivate inactive accounts (older than 90 days)
UPDATE login
SET is_active = 'N'
WHERE created_date < SYSDATE - 90
AND is_active = 'Y';

-- Scenario 5: Clean up test accounts
DELETE FROM login
WHERE user_name LIKE 'test%'
AND is_active = 'N';


-- ============================================================
-- Error Handling Examples
-- ============================================================

-- Constraint Violation: Duplicate username
-- This will fail due to UNIQUE constraint
-- INSERT INTO login (user_id, user_name, password)
-- VALUES (login_seq.NEXTVAL, 'user1', 'anypassword');
-- Error: ORA-00001: unique constraint violated

-- Not Null Violation: Missing required field
-- This will fail due to NOT NULL constraint
-- INSERT INTO login (user_id, password)
-- VALUES (login_seq.NEXTVAL, 'somepassword');
-- Error: ORA-01400: cannot insert NULL

-- Check Constraint Violation
-- This will fail due to CHECK constraint
-- INSERT INTO login (user_id, user_name, password, is_active)
-- VALUES (login_seq.NEXTVAL, 'baduser', 'pass', 'X');
-- Error: ORA-02290: check constraint violated


-- ============================================================
-- View final data
-- ============================================================

SELECT * FROM login ORDER BY user_id;

PROMPT
PROMPT ============================================================
PROMPT CRUD operations examples completed!
PROMPT
PROMPT Remember:
PROMPT - Always use COMMIT after DML operations
PROMPT - Use WHERE clause with UPDATE and DELETE
PROMPT - Use PreparedStatement in Java to prevent SQL injection
PROMPT ============================================================
