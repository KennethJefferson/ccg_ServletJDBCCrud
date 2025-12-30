# Project_ServletJDBCCrud

A comprehensive Java Servlet application demonstrating JDBC connectivity with Oracle database. This project implements complete CRUD operations (Create, Read, Update, Delete) and showcases SQL fundamentals including DDL, DML, DCL, and TCL commands.

## Overview

This project was created from the Java Servlets Tutorial series (Parts 52-57) covering JDBC integration. It demonstrates the MVC pattern for separating database connectivity, validation logic, and servlet controllers.

## Features

- **JDBC Database Connectivity**: Connect Java applications to Oracle database using JDBC API
- **DSN Configuration**: Data Source Name setup for database connections
- **Complete CRUD Operations**: Create, Read, Update, Delete functionality
- **MVC Architecture**: Separation of concerns with Model, View, and Controller layers
- **Login Authentication**: User authentication against database records
- **SQL Constraint Examples**: Primary Key, Foreign Key, Unique, Not Null, Check, Default
- **Result Set Handling**: Iterating and extracting data from query results

## Project Structure

```
Project_ServletJDBCCrud/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── servlet/
│       │           └── jdbc/
│       │               ├── controller/
│       │               │   ├── LoginDBServlet.java
│       │               │   ├── UserCrudServlet.java
│       │               │   └── DisplayUsersServlet.java
│       │               ├── model/
│       │               │   ├── DBConnection.java
│       │               │   ├── User.java
│       │               │   └── UserDAO.java
│       │               └── validation/
│       │                   └── ValidateLogin.java
│       └── webapp/
│           ├── WEB-INF/
│           │   ├── web.xml
│           │   └── lib/
│           │       └── (ojdbc14.jar - add manually)
│           ├── index.html
│           ├── login.html
│           ├── register.html
│           ├── user-management.html
│           ├── css/
│           │   └── styles.css
│           └── js/
│               └── validation.js
├── sql/
│   ├── 01_create_tables.sql
│   ├── 02_insert_sample_data.sql
│   ├── 03_constraints_examples.sql
│   └── 04_crud_operations.sql
├── docs/
│   └── JDBC_Architecture.md
├── README.md
├── USAGE.md
├── CHANGELOG.md
└── CLAUDE.md
```

## Technology Stack

- **Java**: JDK 8+
- **Servlets**: Java Servlet API 4.0
- **Database**: Oracle Database 11g/12c/19c
- **JDBC**: Oracle JDBC Driver (ojdbc14.jar or ojdbc8.jar)
- **Server**: Apache Tomcat 9.x
- **Frontend**: HTML5, CSS3, JavaScript

## Prerequisites

1. **JDK 8 or higher** installed and configured
2. **Apache Tomcat 9.x** installed
3. **Oracle Database** installed and running
4. **Oracle JDBC Driver** (ojdbc14.jar or ojdbc8.jar)
5. **IDE**: Eclipse IDE for Enterprise Java Developers (recommended)

## Quick Start

### 1. Database Setup

```sql
-- Connect to Oracle as SYSTEM user
sqlplus system/welcome1

-- Run the SQL scripts in order
@sql/01_create_tables.sql
@sql/02_insert_sample_data.sql
```

### 2. DSN Configuration (Windows)

1. Open Control Panel → Administrative Tools → ODBC Data Sources
2. Under "User DSN" tab, click "Add"
3. Select "Microsoft ODBC for Oracle"
4. Enter DSN Name: `myoracledsn`
5. Enter Username: `system`
6. Click OK

### 3. Project Configuration

1. Import project into Eclipse
2. Add `ojdbc14.jar` to:
   - Build Path (Properties → Java Build Path → Add External JARs)
   - `WEB-INF/lib/` folder (for runtime)

### 4. Deploy and Run

1. Right-click project → Run As → Run on Server
2. Select Apache Tomcat
3. Access at: `http://localhost:8080/Project_ServletJDBCCrud/`

## Database Credentials

Update `DBConnection.java` with your Oracle credentials:

```java
private static final String DB_URL = "jdbc:oracle:thin:@localhost:1521:xe";
private static final String DB_USER = "system";
private static final String DB_PASSWORD = "welcome1";
```

## Key Concepts Covered

### JDBC Architecture
- Driver Manager
- Connection Interface
- Statement Interface
- ResultSet Interface

### SQL Commands
- **DDL**: CREATE, ALTER, DROP, TRUNCATE
- **DML**: INSERT, UPDATE, DELETE, SELECT
- **DCL**: GRANT, REVOKE
- **TCL**: COMMIT, ROLLBACK, SAVEPOINT

### Constraints
- PRIMARY KEY
- FOREIGN KEY
- UNIQUE
- NOT NULL
- CHECK
- DEFAULT

## License

This project is for educational purposes, created from the Java Servlets Tutorial course.

## Author

Generated from Java Servlets Tutorial - JDBC Series (Parts 52-57)
