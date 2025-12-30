package com.servlet.jdbc.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Database Connection Utility Class
 *
 * This class handles all database connectivity operations including:
 * - Loading the Oracle JDBC driver
 * - Establishing connections to the database
 * - Executing queries and returning result sets
 * - Managing connection lifecycle
 *
 * Based on Java Servlets Tutorial - JDBC Series (Parts 52-57)
 */
public class DBConnection {

    // Database connection parameters
    // Update these values according to your Oracle installation
    private static final String JDBC_DRIVER = "oracle.jdbc.driver.OracleDriver";

    // JDBC URL format: jdbc:oracle:thin:@hostname:port:SID
    private static final String DB_URL = "jdbc:oracle:thin:@localhost:1521:xe";

    // Alternative: Using DSN (Data Source Name)
    // private static final String DB_URL = "jdbc:odbc:myoracledsn";

    private static final String DB_USER = "system";
    private static final String DB_PASSWORD = "welcome1";

    // Connection instance
    private static Connection connection = null;

    /**
     * Static initializer to load the JDBC driver
     * Class.forName() loads the driver class and registers it with DriverManager
     */
    static {
        try {
            Class.forName(JDBC_DRIVER);
            System.out.println("Oracle JDBC Driver loaded successfully!");
        } catch (ClassNotFoundException e) {
            System.err.println("Error: Oracle JDBC Driver not found!");
            System.err.println("Make sure ojdbc14.jar is in the classpath.");
            e.printStackTrace();
        }
    }

    /**
     * Private constructor to prevent instantiation
     * This class uses static methods only
     */
    private DBConnection() {
        // Utility class - no instantiation
    }

    /**
     * Gets a connection to the database
     *
     * @return Connection object if successful, null otherwise
     */
    public static Connection getConnection() {
        try {
            // Create new connection if none exists or if previous one is closed
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("Database connection established successfully!");
            }
            return connection;
        } catch (SQLException e) {
            System.err.println("Error connecting to database!");
            System.err.println("URL: " + DB_URL);
            System.err.println("User: " + DB_USER);
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Executes a SELECT query and returns the ResultSet
     *
     * @param query The SQL SELECT query to execute
     * @return ResultSet containing the query results
     */
    public static ResultSet dbResultSet(String query) {
        ResultSet rs = null;
        try {
            Connection con = getConnection();
            if (con != null) {
                Statement stmt = con.createStatement();
                rs = stmt.executeQuery(query);
            }
        } catch (SQLException e) {
            System.err.println("Error executing query: " + query);
            e.printStackTrace();
        }
        return rs;
    }

    /**
     * Executes a parameterized SELECT query (safer - prevents SQL injection)
     *
     * @param query The SQL query with ? placeholders
     * @param params The parameters to substitute into the query
     * @return ResultSet containing the query results
     */
    public static ResultSet dbResultSetPrepared(String query, String... params) {
        ResultSet rs = null;
        try {
            Connection con = getConnection();
            if (con != null) {
                PreparedStatement pstmt = con.prepareStatement(query);
                for (int i = 0; i < params.length; i++) {
                    pstmt.setString(i + 1, params[i]); // JDBC index starts at 1
                }
                rs = pstmt.executeQuery();
            }
        } catch (SQLException e) {
            System.err.println("Error executing prepared query: " + query);
            e.printStackTrace();
        }
        return rs;
    }

    /**
     * Executes an INSERT, UPDATE, or DELETE statement
     *
     * @param query The SQL DML statement to execute
     * @return Number of rows affected, or -1 on error
     */
    public static int executeUpdate(String query) {
        try {
            Connection con = getConnection();
            if (con != null) {
                Statement stmt = con.createStatement();
                int rowsAffected = stmt.executeUpdate(query);
                con.commit(); // Important: Commit DML changes
                return rowsAffected;
            }
        } catch (SQLException e) {
            System.err.println("Error executing update: " + query);
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Executes a parameterized INSERT, UPDATE, or DELETE statement
     *
     * @param query The SQL DML statement with ? placeholders
     * @param params The parameters to substitute
     * @return Number of rows affected, or -1 on error
     */
    public static int executeUpdatePrepared(String query, String... params) {
        try {
            Connection con = getConnection();
            if (con != null) {
                PreparedStatement pstmt = con.prepareStatement(query);
                for (int i = 0; i < params.length; i++) {
                    pstmt.setString(i + 1, params[i]);
                }
                int rowsAffected = pstmt.executeUpdate();
                con.commit();
                return rowsAffected;
            }
        } catch (SQLException e) {
            System.err.println("Error executing prepared update: " + query);
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Closes the database connection
     * Should be called when the application shuts down
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection!");
            e.printStackTrace();
        }
    }

    /**
     * Tests the database connection
     *
     * @return true if connection is successful, false otherwise
     */
    public static boolean testConnection() {
        Connection con = getConnection();
        return con != null;
    }

    /**
     * Main method for testing database connectivity
     */
    public static void main(String[] args) {
        System.out.println("Testing Database Connection...\n");

        try {
            // Step 1: Load driver (done in static block)
            System.out.println("Step 1: Driver loaded");

            // Step 2: Get connection
            Connection con = getConnection();

            if (con != null) {
                System.out.println("Step 2: Connection to database was SUCCESSFUL!\n");

                // Step 3: Execute a test query
                System.out.println("Step 3: Executing test query...");
                String query = "SELECT * FROM login";
                ResultSet rs = dbResultSet(query);

                if (rs != null) {
                    System.out.println("\nResults from LOGIN table:");
                    System.out.println("------------------------");

                    // Iterate through result set
                    while (rs.next()) {
                        // Get values by column index (1-based)
                        String username = rs.getString(1);
                        String password = rs.getString(2);
                        System.out.println("Username: " + username + ", Password: " + password);
                    }
                }

                // Step 4: Close connection
                closeConnection();
                System.out.println("\nStep 4: Connection closed successfully!");
            } else {
                System.out.println("Connection FAILED!");
            }

        } catch (SQLException e) {
            System.err.println("Database error occurred!");
            e.printStackTrace();
        }
    }
}
