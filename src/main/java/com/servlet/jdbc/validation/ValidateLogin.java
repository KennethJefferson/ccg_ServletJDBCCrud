package com.servlet.jdbc.validation;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.servlet.jdbc.model.DBConnection;
import com.servlet.jdbc.model.UserDAO;

/**
 * Login Validation Class
 *
 * This class handles the validation of user login credentials.
 * It separates the validation logic from the servlet controller,
 * following the MVC pattern where each class has a well-defined purpose.
 *
 * Purpose: Only check login credentials - nothing else
 *
 * Based on Java Servlets Tutorial - JDBC Series (Parts 52-57)
 */
public class ValidateLogin {

    // Use DAO for database operations
    private UserDAO userDAO;

    /**
     * Default constructor
     * Initializes the UserDAO for database operations
     */
    public ValidateLogin() {
        this.userDAO = new UserDAO();
    }

    /**
     * Validates user login credentials
     *
     * This method compares the provided password with the password
     * stored in the database for the given username.
     *
     * @param username The username entered by the user
     * @param password The password entered by the user
     * @return true if credentials are valid, false otherwise
     */
    public boolean checkLogin(String username, String password) {
        // Null check for inputs
        if (username == null || password == null) {
            return false;
        }

        if (username.trim().isEmpty() || password.trim().isEmpty()) {
            return false;
        }

        // Get the stored password from database
        String dbPassword = userDAO.getPasswordByUsername(username);

        // If user doesn't exist, dbPassword will be null
        if (dbPassword == null) {
            System.out.println("User not found: " + username);
            return false;
        }

        // Compare passwords
        // In production, you would compare hashed passwords
        if (dbPassword.equals(password)) {
            System.out.println("Login successful for user: " + username);
            return true;
        } else {
            System.out.println("Invalid password for user: " + username);
            return false;
        }
    }

    /**
     * Alternative login check using direct SQL query
     * Demonstrates the original tutorial approach
     *
     * @param username The username entered by the user
     * @param password The password entered by the user
     * @return true if credentials are valid, false otherwise
     */
    public boolean checkLoginDirect(String username, String password) {
        try {
            // Build the query with proper quoting for string values
            // IMPORTANT: String values in SQL must be in single quotes!
            // Wrong: WHERE user_name = user1
            // Correct: WHERE user_name = 'user1'
            String query = "SELECT password FROM login WHERE user_name = '" + username + "'";

            // NOTE: This approach is vulnerable to SQL injection!
            // In production, always use PreparedStatement instead

            ResultSet rs = DBConnection.dbResultSet(query);

            if (rs != null && rs.next()) {
                // Get password from first column (index 1)
                // The column index is based on the SELECT clause,
                // not the table structure
                String dbPassword = rs.getString(1);

                // Compare with entered password
                return dbPassword != null && dbPassword.equals(password);
            }

        } catch (SQLException e) {
            System.err.println("Error during login validation");
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Checks if a username exists in the database
     *
     * @param username The username to check
     * @return true if username exists, false otherwise
     */
    public boolean userExists(String username) {
        return userDAO.usernameExists(username);
    }

    /**
     * Main method for testing login validation
     */
    public static void main(String[] args) {
        ValidateLogin validator = new ValidateLogin();

        System.out.println("Testing Login Validation...\n");

        // Test case 1: Valid credentials
        System.out.println("Test 1: Valid credentials (user1/pass1)");
        boolean result1 = validator.checkLogin("user1", "pass1");
        System.out.println("Result: " + (result1 ? "SUCCESS" : "FAILED") + "\n");

        // Test case 2: Invalid password
        System.out.println("Test 2: Invalid password (user1/wrongpass)");
        boolean result2 = validator.checkLogin("user1", "wrongpass");
        System.out.println("Result: " + (result2 ? "SUCCESS" : "FAILED") + "\n");

        // Test case 3: Non-existent user
        System.out.println("Test 3: Non-existent user (nobody/pass)");
        boolean result3 = validator.checkLogin("nobody", "pass");
        System.out.println("Result: " + (result3 ? "SUCCESS" : "FAILED") + "\n");

        // Test case 4: Empty inputs
        System.out.println("Test 4: Empty inputs");
        boolean result4 = validator.checkLogin("", "");
        System.out.println("Result: " + (result4 ? "SUCCESS" : "FAILED") + "\n");

        // Close database connection
        DBConnection.closeConnection();
    }
}
