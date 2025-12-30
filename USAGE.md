# Usage Guide - Project_ServletJDBCCrud

## Table of Contents

1. [Getting Started](#getting-started)
2. [Database Setup](#database-setup)
3. [Application Features](#application-features)
4. [Code Examples](#code-examples)
5. [Troubleshooting](#troubleshooting)

## Getting Started

### Environment Setup

1. **Install Oracle Database**
   ```bash
   # Oracle XE is recommended for development
   # Download from Oracle website
   ```

2. **Configure Oracle Listener**
   ```bash
   lsnrctl start
   ```

3. **Verify Oracle Connection**
   ```bash
   sqlplus system/welcome1@localhost:1521/xe
   ```

### JDBC Driver Setup

The JDBC driver must be in TWO locations:

1. **Build Path** (for compilation):
   - Right-click project → Properties
   - Java Build Path → Libraries → Add External JARs
   - Select `ojdbc14.jar` or `ojdbc8.jar`

2. **WEB-INF/lib** (for runtime):
   - Copy the JAR to `webapp/WEB-INF/lib/`
   - This is CRITICAL - without it you'll get `ClassNotFoundException`

## Database Setup

### Step 1: Create Tables

```sql
-- Connect to Oracle
sqlplus system/welcome1

-- Create LOGIN table
CREATE TABLE login (
    user_id NUMBER PRIMARY KEY,
    user_name VARCHAR2(50) UNIQUE NOT NULL,
    password VARCHAR2(100) NOT NULL,
    email VARCHAR2(100),
    created_date DATE DEFAULT SYSDATE,
    is_active CHAR(1) DEFAULT 'Y' CHECK (is_active IN ('Y', 'N'))
);

-- Create sequence for auto-increment
CREATE SEQUENCE login_seq START WITH 1 INCREMENT BY 1;
```

### Step 2: Insert Sample Data

```sql
-- Insert test users
INSERT INTO login (user_id, user_name, password, email)
VALUES (login_seq.NEXTVAL, 'user1', 'pass1', 'user1@example.com');

INSERT INTO login (user_id, user_name, password, email)
VALUES (login_seq.NEXTVAL, 'user2', 'pass2', 'user2@example.com');

-- IMPORTANT: Commit the changes
COMMIT;
```

### Step 3: Verify Data

```sql
SELECT * FROM login;
```

## Application Features

### 1. User Login

**URL**: `http://localhost:8080/Project_ServletJDBCCrud/login.html`

**Flow**:
1. User enters username and password
2. Form submits to `LoginDBServlet`
3. Servlet calls `ValidateLogin.checkLogin()`
4. `ValidateLogin` queries database via `DBConnection`
5. Password comparison determines success/failure

**Code Flow**:
```
login.html → LoginDBServlet → ValidateLogin → DBConnection → Oracle DB
```

### 2. User Registration

**URL**: `http://localhost:8080/Project_ServletJDBCCrud/register.html`

**Features**:
- Create new user accounts
- Validates unique username
- Stores password securely

### 3. User Management (CRUD)

**URL**: `http://localhost:8080/Project_ServletJDBCCrud/user-management.html`

**Operations**:
- **Create**: Add new users
- **Read**: Display all users / search by ID
- **Update**: Modify user details
- **Delete**: Remove users

## Code Examples

### Establishing Database Connection

```java
// Load the Oracle JDBC driver
Class.forName("oracle.jdbc.driver.OracleDriver");

// Establish connection
Connection con = DriverManager.getConnection(
    "jdbc:oracle:thin:@localhost:1521:xe",  // JDBC URL
    "system",                                 // Username
    "welcome1"                                // Password
);

if (con != null) {
    System.out.println("Connection successful!");
}
```

### Using DSN (Data Source Name)

```java
// Connect using DSN
Connection con = DriverManager.getConnection(
    "jdbc:odbc:myoracledsn",  // DSN name
    "system",                  // Username
    "welcome1"                 // Password
);
```

### Executing Queries

```java
// Create statement
Statement stmt = con.createStatement();

// Execute query
ResultSet rs = stmt.executeQuery("SELECT * FROM login");

// Iterate results
while (rs.next()) {
    String username = rs.getString(1);  // By index (1-based)
    String password = rs.getString("password");  // By column name
    System.out.println("User: " + username + ", Pass: " + password);
}
```

### Parameterized Queries (Prevent SQL Injection)

```java
// Use PreparedStatement for security
String sql = "SELECT password FROM login WHERE user_name = ?";
PreparedStatement pstmt = con.prepareStatement(sql);
pstmt.setString(1, username);

ResultSet rs = pstmt.executeQuery();
```

### Insert Operation

```java
String sql = "INSERT INTO login (user_id, user_name, password, email) " +
             "VALUES (login_seq.NEXTVAL, ?, ?, ?)";

PreparedStatement pstmt = con.prepareStatement(sql);
pstmt.setString(1, "newuser");
pstmt.setString(2, "newpass");
pstmt.setString(3, "newuser@email.com");

int rowsAffected = pstmt.executeUpdate();
System.out.println(rowsAffected + " row(s) inserted.");

// Don't forget to commit!
con.commit();
```

### Update Operation

```java
String sql = "UPDATE login SET password = ? WHERE user_name = ?";
PreparedStatement pstmt = con.prepareStatement(sql);
pstmt.setString(1, "newpassword");
pstmt.setString(2, "user1");

int rowsAffected = pstmt.executeUpdate();
con.commit();
```

### Delete Operation

```java
String sql = "DELETE FROM login WHERE user_name = ?";
PreparedStatement pstmt = con.prepareStatement(sql);
pstmt.setString(1, "user1");

int rowsAffected = pstmt.executeUpdate();
con.commit();
```

## Troubleshooting

### ClassNotFoundException: oracle.jdbc.driver.OracleDriver

**Cause**: JDBC driver not in classpath

**Solution**:
1. Ensure `ojdbc14.jar` is in `WEB-INF/lib/`
2. Restart Tomcat server
3. Clean and rebuild project

### ORA-00904: Invalid Identifier

**Cause**: String values not quoted in SQL

**Wrong**:
```java
String sql = "SELECT * FROM login WHERE user_name = " + username;
// Generates: SELECT * FROM login WHERE user_name = user1
```

**Correct**:
```java
String sql = "SELECT * FROM login WHERE user_name = '" + username + "'";
// Or better, use PreparedStatement
```

### Connection Refused

**Cause**: Oracle listener not running or wrong connection details

**Solution**:
```bash
# Check listener status
lsnrctl status

# Start listener
lsnrctl start

# Verify connection details
# Default port: 1521
# Default SID: xe or orcl
```

### Changes Not Persisting

**Cause**: Missing COMMIT statement

**Solution**:
```java
// After INSERT, UPDATE, DELETE
con.commit();

// Or set auto-commit
con.setAutoCommit(true);
```

### ResultSet Closed

**Cause**: Connection closed before processing ResultSet

**Solution**: Process ResultSet before closing connection
```java
try {
    ResultSet rs = stmt.executeQuery(sql);
    while (rs.next()) {
        // Process here
    }
} finally {
    rs.close();
    stmt.close();
    con.close();
}
```

## Best Practices

1. **Always use PreparedStatement** for user input to prevent SQL injection
2. **Close resources** in finally block or use try-with-resources
3. **Use connection pooling** in production (e.g., Apache DBCP)
4. **Never store passwords in plain text** - use hashing
5. **Separate concerns** using MVC pattern
6. **Handle exceptions properly** - log errors, show user-friendly messages
