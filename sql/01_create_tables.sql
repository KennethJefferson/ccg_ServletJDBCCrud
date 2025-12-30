-- ============================================================
-- SQL Script: Create Tables
-- Project: Servlet JDBC CRUD Application
-- Database: Oracle
--
-- This script creates the database objects required for the
-- application including tables, sequences, and indexes.
--
-- Based on Java Servlets Tutorial - JDBC Series (Parts 52-57)
-- ============================================================

-- Connect to Oracle as SYSTEM user
-- sqlplus system/welcome1

-- ============================================================
-- DDL (Data Definition Language) Commands
-- CREATE - Creates new database objects
-- ============================================================

-- Drop existing objects if they exist (for clean installation)
-- Use with caution in production!
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE login CASCADE CONSTRAINTS';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -942 THEN -- ORA-00942: table or view does not exist
            RAISE;
        END IF;
END;
/

BEGIN
    EXECUTE IMMEDIATE 'DROP SEQUENCE login_seq';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -2289 THEN -- ORA-02289: sequence does not exist
            RAISE;
        END IF;
END;
/

-- ============================================================
-- Create LOGIN table
--
-- This table stores user authentication information.
-- Demonstrates various SQL constraints:
-- - PRIMARY KEY: Unique identifier for each row
-- - UNIQUE: No duplicate usernames allowed
-- - NOT NULL: Required fields cannot be empty
-- - DEFAULT: Automatic values when not provided
-- - CHECK: Values must satisfy a condition
-- ============================================================

CREATE TABLE login (
    -- Primary Key: Unique identifier for each user
    -- NUMBER type is Oracle's numeric data type
    user_id NUMBER PRIMARY KEY,

    -- Username: Must be unique and cannot be null
    -- VARCHAR2 is Oracle's variable-length string type
    user_name VARCHAR2(50) UNIQUE NOT NULL,

    -- Password: Required field (NOT NULL constraint)
    -- In production, always store hashed passwords!
    password VARCHAR2(100) NOT NULL,

    -- Email: Optional field
    email VARCHAR2(100),

    -- Created Date: Defaults to current date/time
    -- SYSDATE is Oracle's function for current date/time
    created_date DATE DEFAULT SYSDATE,

    -- Active Flag: Check constraint limits values
    -- Can only be 'Y' or 'N'
    is_active CHAR(1) DEFAULT 'Y'
        CONSTRAINT chk_is_active CHECK (is_active IN ('Y', 'N'))
);

-- ============================================================
-- Create Sequence for Auto-Increment
--
-- Oracle doesn't have AUTO_INCREMENT like MySQL.
-- We use a SEQUENCE to generate unique IDs.
-- ============================================================

CREATE SEQUENCE login_seq
    START WITH 1      -- First value will be 1
    INCREMENT BY 1    -- Each call adds 1
    NOCACHE           -- Don't pre-allocate numbers
    NOCYCLE;          -- Don't restart after max value

-- ============================================================
-- Create Index for Performance
--
-- Index on username for faster lookups during login
-- ============================================================

CREATE INDEX idx_login_username ON login(user_name);

-- ============================================================
-- Add Comments for Documentation
-- ============================================================

COMMENT ON TABLE login IS 'Stores user authentication information for the JDBC CRUD application';
COMMENT ON COLUMN login.user_id IS 'Primary key - unique identifier for each user';
COMMENT ON COLUMN login.user_name IS 'Login username - must be unique';
COMMENT ON COLUMN login.password IS 'User password (should be hashed in production)';
COMMENT ON COLUMN login.email IS 'User email address (optional)';
COMMENT ON COLUMN login.created_date IS 'Date when the user account was created';
COMMENT ON COLUMN login.is_active IS 'Flag indicating if account is active (Y/N)';

-- ============================================================
-- Verify Table Creation
-- ============================================================

-- Display table structure
DESCRIBE login;

-- Display constraint information
SELECT constraint_name, constraint_type, search_condition
FROM user_constraints
WHERE table_name = 'LOGIN';

PROMPT
PROMPT ============================================================
PROMPT Table LOGIN created successfully!
PROMPT Use 02_insert_sample_data.sql to add sample data.
PROMPT ============================================================
