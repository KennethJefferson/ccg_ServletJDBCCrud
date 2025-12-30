# CLAUDE.md - AI Assistant Instructions

## Project Overview

This is a Java Servlet JDBC project demonstrating database connectivity and CRUD operations with Oracle database.

## Key Files

### Controllers (Servlets)
- `LoginDBServlet.java` - Handles user authentication
- `UserCrudServlet.java` - Handles CRUD operations
- `DisplayUsersServlet.java` - Displays user data

### Model Layer
- `DBConnection.java` - Database connection utility
- `User.java` - User entity/POJO
- `UserDAO.java` - Data Access Object for User operations

### Validation
- `ValidateLogin.java` - Login validation logic

## Database Configuration

Update these values in `DBConnection.java`:
```java
DB_URL = "jdbc:oracle:thin:@localhost:1521:xe"
DB_USER = "system"
DB_PASSWORD = "welcome1"
```

## Important Notes

1. **JDBC Driver**: Must be in both:
   - Build path (compile time)
   - WEB-INF/lib (runtime)

2. **SQL Quotes**: String values in queries MUST be quoted:
   ```java
   // WRONG
   "WHERE user_name = " + username
   // CORRECT
   "WHERE user_name = '" + username + "'"
   // BEST (PreparedStatement)
   "WHERE user_name = ?"
   ```

3. **Commit Required**: DML operations require COMMIT:
   ```java
   con.commit(); // After INSERT, UPDATE, DELETE
   ```

4. **ResultSet Iteration**:
   ```java
   while (rs.next()) {  // Use while, not if
       rs.getString(1);  // Index starts at 1
   }
   ```

## Build Commands

```bash
# Compile (from project root)
javac -cp "WEB-INF/lib/*" -d WEB-INF/classes src/main/java/com/servlet/jdbc/**/*.java

# Deploy to Tomcat
# Copy project folder to tomcat/webapps/
```

## Testing

1. Start Oracle database
2. Run SQL scripts in `sql/` folder
3. Deploy to Tomcat
4. Access: `http://localhost:8080/Project_ServletJDBCCrud/`

## Common Issues

- `ClassNotFoundException` → Add ojdbc JAR to WEB-INF/lib
- `ORA-00904` → Check SQL string quoting
- `Connection refused` → Start Oracle listener (`lsnrctl start`)
