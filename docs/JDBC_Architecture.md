# JDBC Architecture and Concepts

## Overview

JDBC (Java Database Connectivity) is a standard Java API that provides a way for Java applications to connect to and interact with databases. It acts as a bridge between Java applications and database management systems.

## JDBC Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                      Java Application                            │
│                   (Servlets, JSP, etc.)                          │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                         JDBC API                                 │
│    (java.sql.*, javax.sql.* packages)                           │
│                                                                   │
│   ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐  │
│   │ Connection   │  │  Statement   │  │    ResultSet         │  │
│   │ Interface    │  │  Interface   │  │    Interface         │  │
│   └──────────────┘  └──────────────┘  └──────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    JDBC Driver Manager                           │
│               (java.sql.DriverManager)                           │
│                                                                   │
│   Manages list of database drivers and matches connection        │
│   requests with appropriate drivers                              │
└─────────────────────────────────────────────────────────────────┘
                              │
          ┌───────────────────┼───────────────────┐
          ▼                   ▼                   ▼
┌────────────────┐  ┌────────────────┐  ┌────────────────┐
│  Oracle JDBC   │  │   MySQL JDBC   │  │  PostgreSQL    │
│    Driver      │  │    Driver      │  │  JDBC Driver   │
│  (ojdbc.jar)   │  │  (mysql.jar)   │  │                │
└────────────────┘  └────────────────┘  └────────────────┘
          │                   │                   │
          ▼                   ▼                   ▼
┌────────────────┐  ┌────────────────┐  ┌────────────────┐
│  Oracle        │  │    MySQL       │  │  PostgreSQL    │
│  Database      │  │   Database     │  │   Database     │
└────────────────┘  └────────────────┘  └────────────────┘
```

## Key Components

### 1. JDBC API (java.sql.*)

The JDBC API provides interfaces and classes for:

| Interface/Class | Purpose |
|----------------|---------|
| `DriverManager` | Manages database drivers, establishes connections |
| `Connection` | Represents a connection to a database |
| `Statement` | Executes SQL statements |
| `PreparedStatement` | Executes parameterized SQL statements |
| `ResultSet` | Holds query results |
| `SQLException` | Handles database errors |

### 2. Driver Manager

- Central class for managing JDBC drivers
- Maintains a list of registered drivers
- Matches connection requests with appropriate drivers

```java
// Register driver
Class.forName("oracle.jdbc.driver.OracleDriver");

// Get connection through DriverManager
Connection con = DriverManager.getConnection(url, user, password);
```

### 3. JDBC Drivers

| Driver Type | Description |
|-------------|-------------|
| Type 1: JDBC-ODBC Bridge | Uses ODBC driver (deprecated) |
| Type 2: Native-API | Uses database native libraries |
| Type 3: Network Protocol | Uses middleware server |
| Type 4: Thin Driver | Pure Java, communicates directly |

**Oracle Thin Driver (Type 4)** is recommended for Oracle databases.

### 4. Connection Interface

Establishes and manages the connection to the database.

```java
// Connection URL format for Oracle
String url = "jdbc:oracle:thin:@hostname:port:SID";

// Common methods
Connection con = DriverManager.getConnection(url, user, pass);
Statement stmt = con.createStatement();
PreparedStatement pstmt = con.prepareStatement(sql);
con.commit();
con.rollback();
con.close();
```

### 5. Statement Interface

Executes SQL statements against the database.

```java
Statement stmt = con.createStatement();

// Execute SELECT queries
ResultSet rs = stmt.executeQuery("SELECT * FROM users");

// Execute INSERT, UPDATE, DELETE
int rows = stmt.executeUpdate("INSERT INTO users VALUES (...)");
```

### 6. PreparedStatement Interface

Executes parameterized SQL statements (prevents SQL injection).

```java
String sql = "SELECT * FROM login WHERE user_name = ?";
PreparedStatement pstmt = con.prepareStatement(sql);
pstmt.setString(1, username);  // Parameter index starts at 1
ResultSet rs = pstmt.executeQuery();
```

### 7. ResultSet Interface

Holds and iterates through query results.

```java
ResultSet rs = stmt.executeQuery("SELECT * FROM login");

// Iterate through results
while (rs.next()) {
    // Get by column index (1-based)
    String col1 = rs.getString(1);

    // Get by column name
    String username = rs.getString("user_name");
}
```

## Connection URL Formats

| Database | URL Format |
|----------|------------|
| Oracle Thin | `jdbc:oracle:thin:@host:port:SID` |
| Oracle OCI | `jdbc:oracle:oci:@TNS_Name` |
| MySQL | `jdbc:mysql://host:port/database` |
| PostgreSQL | `jdbc:postgresql://host:port/database` |
| SQL Server | `jdbc:sqlserver://host:port;databaseName=db` |

### Oracle Connection Examples

```java
// Using SID
"jdbc:oracle:thin:@localhost:1521:xe"

// Using Service Name
"jdbc:oracle:thin:@//localhost:1521/servicename"

// Using DSN (ODBC)
"jdbc:odbc:myoracledsn"
```

## JDBC Connection Steps

```
1. Load Driver        Class.forName("oracle.jdbc.driver.OracleDriver")
        │
        ▼
2. Establish          Connection con = DriverManager.getConnection(
   Connection                            url, user, password);
        │
        ▼
3. Create             Statement stmt = con.createStatement();
   Statement          // or
                      PreparedStatement pstmt = con.prepareStatement(sql);
        │
        ▼
4. Execute            ResultSet rs = stmt.executeQuery(sql);
   Query              // or
                      int rows = stmt.executeUpdate(sql);
        │
        ▼
5. Process            while (rs.next()) {
   Results                String value = rs.getString(1);
                      }
        │
        ▼
6. Close              rs.close();
   Resources          stmt.close();
                      con.close();
```

## Code Example: Complete JDBC Flow

```java
public class JDBCExample {
    public static void main(String[] args) {
        Connection con = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            // 1. Load driver
            Class.forName("oracle.jdbc.driver.OracleDriver");

            // 2. Establish connection
            con = DriverManager.getConnection(
                "jdbc:oracle:thin:@localhost:1521:xe",
                "system",
                "password"
            );

            if (con != null) {
                System.out.println("Connection successful!");

                // 3. Create statement
                stmt = con.createStatement();

                // 4. Execute query
                rs = stmt.executeQuery("SELECT * FROM login");

                // 5. Process results
                while (rs.next()) {
                    // Column index starts at 1
                    String username = rs.getString(1);
                    String password = rs.getString(2);
                    System.out.println(username + " : " + password);
                }
            }

        } catch (ClassNotFoundException e) {
            System.err.println("Driver not found!");
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        } finally {
            // 6. Close resources
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
```

## Best Practices

### 1. Use PreparedStatement

```java
// BAD - Vulnerable to SQL injection
String sql = "SELECT * FROM login WHERE user = '" + username + "'";

// GOOD - Safe from SQL injection
String sql = "SELECT * FROM login WHERE user = ?";
PreparedStatement pstmt = con.prepareStatement(sql);
pstmt.setString(1, username);
```

### 2. Always Close Resources

```java
// Use try-with-resources (Java 7+)
try (Connection con = DriverManager.getConnection(...);
     Statement stmt = con.createStatement();
     ResultSet rs = stmt.executeQuery(sql)) {

    while (rs.next()) {
        // Process results
    }
} // Resources automatically closed
```

### 3. Handle Transactions Properly

```java
try {
    con.setAutoCommit(false);  // Start transaction

    stmt.executeUpdate("INSERT INTO ...");
    stmt.executeUpdate("UPDATE ...");

    con.commit();  // Commit if all successful

} catch (SQLException e) {
    con.rollback();  // Rollback on error
    throw e;
}
```

### 4. Use Connection Pooling in Production

```java
// Example with Apache DBCP
BasicDataSource ds = new BasicDataSource();
ds.setUrl("jdbc:oracle:thin:@localhost:1521:xe");
ds.setUsername("system");
ds.setPassword("password");
ds.setMaxTotal(10);

Connection con = ds.getConnection();  // From pool
```

## Common Errors and Solutions

| Error | Cause | Solution |
|-------|-------|----------|
| ClassNotFoundException | Driver JAR not in classpath | Add ojdbc.jar to build path AND WEB-INF/lib |
| ORA-00904 | Invalid identifier | Use quotes around string values in SQL |
| ORA-00942 | Table does not exist | Check table name and user permissions |
| Connection refused | Database not running | Start Oracle listener (lsnrctl start) |
| NullPointerException | Connection failed | Check credentials and URL |

## References

- [Oracle JDBC Documentation](https://docs.oracle.com/en/database/oracle/oracle-database/19/jjdbc/)
- [Java SE Database Connectivity](https://docs.oracle.com/javase/tutorial/jdbc/)
- Java Servlets Tutorial - JDBC Series (Parts 52-57)
