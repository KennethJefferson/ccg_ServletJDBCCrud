-- ============================================================
-- SQL Script: Constraints Examples
-- Project: Servlet JDBC CRUD Application
-- Database: Oracle
--
-- This script demonstrates all types of SQL constraints
-- that can be applied to tables.
--
-- Based on Java Servlets Tutorial - JDBC Series (Parts 52-57)
-- ============================================================

-- ============================================================
-- SQL CONSTRAINTS OVERVIEW
--
-- Constraints are rules that enforce data integrity.
-- They can be defined at column level or table level.
--
-- Types of Constraints:
-- 1. PRIMARY KEY - Unique identifier for each row
-- 2. FOREIGN KEY - Links to another table
-- 3. UNIQUE      - All values must be different
-- 4. NOT NULL    - Cannot contain NULL values
-- 5. CHECK       - Values must satisfy a condition
-- 6. DEFAULT     - Provides default value
-- ============================================================


-- ============================================================
-- 1. PRIMARY KEY Constraint
--
-- - Uniquely identifies each row in a table
-- - Cannot contain NULL values
-- - Only one PRIMARY KEY per table
-- - Can be single column or composite (multiple columns)
-- ============================================================

-- Example: Single Column Primary Key
CREATE TABLE pk_example1 (
    id NUMBER PRIMARY KEY,
    name VARCHAR2(50)
);

-- Example: Composite Primary Key (multiple columns)
CREATE TABLE pk_example2 (
    dept_id NUMBER,
    emp_id NUMBER,
    name VARCHAR2(50),
    CONSTRAINT pk_dept_emp PRIMARY KEY (dept_id, emp_id)
);

-- Example: Named Primary Key Constraint
CREATE TABLE pk_example3 (
    id NUMBER CONSTRAINT pk_example3_id PRIMARY KEY,
    name VARCHAR2(50)
);


-- ============================================================
-- 2. FOREIGN KEY Constraint
--
-- - Links a column to the PRIMARY KEY of another table
-- - Enforces referential integrity
-- - Prevents orphan records
-- ============================================================

-- Parent Table
CREATE TABLE departments (
    dept_id NUMBER PRIMARY KEY,
    dept_name VARCHAR2(50) NOT NULL
);

-- Child Table with Foreign Key
CREATE TABLE employees (
    emp_id NUMBER PRIMARY KEY,
    emp_name VARCHAR2(50) NOT NULL,
    dept_id NUMBER,
    CONSTRAINT fk_dept
        FOREIGN KEY (dept_id)
        REFERENCES departments(dept_id)
        ON DELETE SET NULL  -- Set to NULL if parent is deleted
);

-- Alternative: ON DELETE CASCADE (delete child if parent deleted)
CREATE TABLE orders (
    order_id NUMBER PRIMARY KEY,
    customer_id NUMBER,
    CONSTRAINT fk_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
        ON DELETE CASCADE
);


-- ============================================================
-- 3. UNIQUE Constraint
--
-- - All values in the column must be different
-- - Can contain NULL values (unlike PRIMARY KEY)
-- - Multiple UNIQUE constraints allowed per table
-- ============================================================

-- Column-level UNIQUE
CREATE TABLE unique_example1 (
    id NUMBER PRIMARY KEY,
    email VARCHAR2(100) UNIQUE,
    phone VARCHAR2(20) UNIQUE
);

-- Table-level UNIQUE (named constraint)
CREATE TABLE unique_example2 (
    id NUMBER PRIMARY KEY,
    email VARCHAR2(100),
    phone VARCHAR2(20),
    CONSTRAINT unq_email UNIQUE (email),
    CONSTRAINT unq_phone UNIQUE (phone)
);

-- Composite UNIQUE (multiple columns)
CREATE TABLE unique_example3 (
    id NUMBER PRIMARY KEY,
    first_name VARCHAR2(50),
    last_name VARCHAR2(50),
    CONSTRAINT unq_full_name UNIQUE (first_name, last_name)
);


-- ============================================================
-- 4. NOT NULL Constraint
--
-- - Column cannot contain NULL values
-- - Ensures required fields are always filled
-- ============================================================

CREATE TABLE not_null_example (
    id NUMBER PRIMARY KEY,
    username VARCHAR2(50) NOT NULL,    -- Required
    password VARCHAR2(100) NOT NULL,   -- Required
    email VARCHAR2(100)                -- Optional (can be NULL)
);


-- ============================================================
-- 5. CHECK Constraint
--
-- - Values must satisfy a Boolean condition
-- - Can reference column values
-- - Multiple CHECK constraints allowed per column
-- ============================================================

-- Simple CHECK constraint
CREATE TABLE check_example1 (
    id NUMBER PRIMARY KEY,
    age NUMBER CHECK (age >= 0 AND age <= 150),
    status CHAR(1) CHECK (status IN ('A', 'I', 'P'))
);

-- Named CHECK constraint
CREATE TABLE check_example2 (
    id NUMBER PRIMARY KEY,
    price NUMBER CONSTRAINT chk_positive_price CHECK (price > 0),
    quantity NUMBER CONSTRAINT chk_quantity CHECK (quantity >= 0),
    discount NUMBER CONSTRAINT chk_discount CHECK (discount BETWEEN 0 AND 100)
);

-- CHECK constraint with multiple columns
CREATE TABLE check_example3 (
    id NUMBER PRIMARY KEY,
    start_date DATE,
    end_date DATE,
    CONSTRAINT chk_dates CHECK (end_date >= start_date)
);


-- ============================================================
-- 6. DEFAULT Constraint
--
-- - Provides a default value if none is specified
-- - Used during INSERT when column is not provided
-- ============================================================

CREATE TABLE default_example (
    id NUMBER PRIMARY KEY,
    username VARCHAR2(50) NOT NULL,
    status CHAR(1) DEFAULT 'A',              -- Default: Active
    created_date DATE DEFAULT SYSDATE,       -- Default: Current date
    country VARCHAR2(50) DEFAULT 'USA',      -- Default: USA
    credits NUMBER DEFAULT 0                  -- Default: 0
);

-- Insert without specifying default columns
INSERT INTO default_example (id, username)
VALUES (1, 'testuser');
-- status will be 'A', created_date will be SYSDATE, etc.


-- ============================================================
-- Complete Example: All Constraints Together
-- ============================================================

CREATE TABLE user_profiles (
    -- PRIMARY KEY
    profile_id NUMBER PRIMARY KEY,

    -- FOREIGN KEY (assuming users table exists)
    -- user_id NUMBER REFERENCES users(user_id),

    -- UNIQUE
    nickname VARCHAR2(50) UNIQUE,

    -- NOT NULL
    display_name VARCHAR2(100) NOT NULL,

    -- CHECK
    age NUMBER CHECK (age >= 13),

    -- DEFAULT
    visibility CHAR(1) DEFAULT 'P' CHECK (visibility IN ('P', 'R', 'A')),
    created_at DATE DEFAULT SYSDATE,

    -- Multiple constraints on one column
    email VARCHAR2(100) UNIQUE NOT NULL,

    -- Table-level constraints
    CONSTRAINT chk_nickname_length CHECK (LENGTH(nickname) >= 3)
);


-- ============================================================
-- Viewing Constraints
-- ============================================================

-- View all constraints for a table
SELECT constraint_name, constraint_type, search_condition
FROM user_constraints
WHERE table_name = 'LOGIN';

/*
Constraint Types:
- P = Primary Key
- R = Foreign Key (References)
- U = Unique
- C = Check (includes NOT NULL)
*/


-- ============================================================
-- Modifying Constraints
-- ============================================================

-- Add constraint to existing table
ALTER TABLE login
ADD CONSTRAINT chk_password_length CHECK (LENGTH(password) >= 4);

-- Drop constraint
ALTER TABLE login
DROP CONSTRAINT chk_password_length;

-- Enable/Disable constraint
ALTER TABLE login
DISABLE CONSTRAINT chk_is_active;

ALTER TABLE login
ENABLE CONSTRAINT chk_is_active;


-- ============================================================
-- Clean up example tables (for development only)
-- ============================================================

-- DROP TABLE pk_example1;
-- DROP TABLE pk_example2;
-- DROP TABLE pk_example3;
-- DROP TABLE employees;
-- DROP TABLE departments;
-- DROP TABLE unique_example1;
-- DROP TABLE unique_example2;
-- DROP TABLE unique_example3;
-- DROP TABLE not_null_example;
-- DROP TABLE check_example1;
-- DROP TABLE check_example2;
-- DROP TABLE check_example3;
-- DROP TABLE default_example;
-- DROP TABLE user_profiles;

PROMPT
PROMPT ============================================================
PROMPT Constraints examples script completed!
PROMPT This script demonstrates all SQL constraint types.
PROMPT ============================================================
