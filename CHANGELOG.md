# Changelog

All notable changes to Project_ServletJDBCCrud will be documented in this file.

## [1.0.0] - 2024-01-15

### Added
- Initial project setup with MVC architecture
- Database connection layer (`DBConnection.java`)
- User model and DAO classes
- Login authentication servlet
- CRUD operations servlet
- User display servlet
- HTML forms for login, registration, and user management
- SQL scripts for table creation and sample data
- CSS styling for all pages
- Client-side JavaScript validation
- Comprehensive documentation

### Features
- JDBC connectivity with Oracle database
- DSN-based connection support
- Complete CRUD operations (Create, Read, Update, Delete)
- MVC pattern implementation
- SQL examples covering:
  - DDL (CREATE, ALTER, DROP)
  - DML (INSERT, UPDATE, DELETE, SELECT)
  - TCL (COMMIT, ROLLBACK)
- Constraint examples:
  - PRIMARY KEY
  - FOREIGN KEY
  - UNIQUE
  - NOT NULL
  - CHECK
  - DEFAULT

### Technical Details
- Java Servlet API 4.0
- Oracle JDBC Driver (ojdbc14/ojdbc8)
- Apache Tomcat 9.x compatible
- JDK 8+ required

## [0.1.0] - 2024-01-10

### Added
- Basic project structure
- Initial database schema design
- Core JDBC connection code from tutorial

---

## Version History

| Version | Date       | Description                    |
|---------|------------|--------------------------------|
| 1.0.0   | 2024-01-15 | Full CRUD implementation       |
| 0.1.0   | 2024-01-10 | Initial development version    |
