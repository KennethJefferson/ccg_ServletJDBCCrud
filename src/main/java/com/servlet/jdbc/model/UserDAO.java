package com.servlet.jdbc.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * User Data Access Object (DAO)
 *
 * This class handles all database operations for the User entity.
 * It provides CRUD (Create, Read, Update, Delete) operations:
 * - CREATE: Insert new users into the database
 * - READ: Retrieve users by ID, username, or get all users
 * - UPDATE: Modify existing user data
 * - DELETE: Remove users from the database
 *
 * Based on Java Servlets Tutorial - JDBC Series (Parts 52-57)
 */
public class UserDAO {

    // SQL Queries - Using constants for maintainability
    private static final String INSERT_USER =
            "INSERT INTO login (user_id, user_name, password, email) " +
                    "VALUES (login_seq.NEXTVAL, ?, ?, ?)";

    private static final String SELECT_ALL_USERS =
            "SELECT user_id, user_name, password, email, created_date, is_active FROM login";

    private static final String SELECT_USER_BY_ID =
            "SELECT user_id, user_name, password, email, created_date, is_active " +
                    "FROM login WHERE user_id = ?";

    private static final String SELECT_USER_BY_USERNAME =
            "SELECT user_id, user_name, password, email, created_date, is_active " +
                    "FROM login WHERE user_name = ?";

    private static final String SELECT_PASSWORD_BY_USERNAME =
            "SELECT password FROM login WHERE user_name = ?";

    private static final String UPDATE_USER =
            "UPDATE login SET user_name = ?, password = ?, email = ? WHERE user_id = ?";

    private static final String UPDATE_PASSWORD =
            "UPDATE login SET password = ? WHERE user_name = ?";

    private static final String DELETE_USER =
            "DELETE FROM login WHERE user_id = ?";

    private static final String DELETE_USER_BY_USERNAME =
            "DELETE FROM login WHERE user_name = ?";

    private static final String CHECK_USERNAME_EXISTS =
            "SELECT COUNT(*) FROM login WHERE user_name = ?";

    /**
     * Creates (inserts) a new user into the database
     *
     * @param user The User object to insert
     * @return true if insertion was successful, false otherwise
     */
    public boolean createUser(User user) {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return false;

            PreparedStatement pstmt = con.prepareStatement(INSERT_USER);
            pstmt.setString(1, user.getUserName());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getEmail());

            int rowsAffected = pstmt.executeUpdate();
            con.commit(); // Commit the DML statement

            pstmt.close();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error creating user: " + user.getUserName());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Retrieves all users from the database
     *
     * @return List of all User objects
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();

        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return users;

            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(SELECT_ALL_USERS);

            // Iterate through result set using while loop
            // rs.next() returns true if there's another row
            while (rs.next()) {
                User user = extractUserFromResultSet(rs);
                users.add(user);
            }

            rs.close();
            stmt.close();

        } catch (SQLException e) {
            System.err.println("Error retrieving all users");
            e.printStackTrace();
        }

        return users;
    }

    /**
     * Retrieves a user by their ID
     *
     * @param userId The user's unique ID
     * @return User object if found, null otherwise
     */
    public User getUserById(int userId) {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return null;

            PreparedStatement pstmt = con.prepareStatement(SELECT_USER_BY_ID);
            pstmt.setInt(1, userId);

            ResultSet rs = pstmt.executeQuery();

            // Use if (not while) when expecting single result
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }

            rs.close();
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("Error retrieving user with ID: " + userId);
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Retrieves a user by their username
     *
     * @param userName The user's login name
     * @return User object if found, null otherwise
     */
    public User getUserByUsername(String userName) {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return null;

            PreparedStatement pstmt = con.prepareStatement(SELECT_USER_BY_USERNAME);
            pstmt.setString(1, userName);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }

            rs.close();
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("Error retrieving user: " + userName);
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Gets the password for a specific username
     * Used for login validation
     *
     * @param userName The username to look up
     * @return The password if found, null otherwise
     */
    public String getPasswordByUsername(String userName) {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return null;

            PreparedStatement pstmt = con.prepareStatement(SELECT_PASSWORD_BY_USERNAME);
            pstmt.setString(1, userName);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                // Column index 1 because we're only selecting password
                return rs.getString(1);
            }

            rs.close();
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("Error retrieving password for user: " + userName);
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Updates an existing user's information
     *
     * @param user The User object with updated values
     * @return true if update was successful, false otherwise
     */
    public boolean updateUser(User user) {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return false;

            PreparedStatement pstmt = con.prepareStatement(UPDATE_USER);
            pstmt.setString(1, user.getUserName());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getEmail());
            pstmt.setInt(4, user.getUserId());

            int rowsAffected = pstmt.executeUpdate();
            con.commit();

            pstmt.close();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error updating user: " + user.getUserName());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Updates a user's password
     *
     * @param userName    The username
     * @param newPassword The new password
     * @return true if update was successful, false otherwise
     */
    public boolean updatePassword(String userName, String newPassword) {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return false;

            PreparedStatement pstmt = con.prepareStatement(UPDATE_PASSWORD);
            pstmt.setString(1, newPassword);
            pstmt.setString(2, userName);

            int rowsAffected = pstmt.executeUpdate();
            con.commit();

            pstmt.close();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error updating password for: " + userName);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Deletes a user by their ID
     *
     * @param userId The user's unique ID
     * @return true if deletion was successful, false otherwise
     */
    public boolean deleteUser(int userId) {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return false;

            PreparedStatement pstmt = con.prepareStatement(DELETE_USER);
            pstmt.setInt(1, userId);

            int rowsAffected = pstmt.executeUpdate();
            con.commit();

            pstmt.close();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting user with ID: " + userId);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Deletes a user by their username
     *
     * @param userName The user's login name
     * @return true if deletion was successful, false otherwise
     */
    public boolean deleteUserByUsername(String userName) {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return false;

            PreparedStatement pstmt = con.prepareStatement(DELETE_USER_BY_USERNAME);
            pstmt.setString(1, userName);

            int rowsAffected = pstmt.executeUpdate();
            con.commit();

            pstmt.close();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting user: " + userName);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Checks if a username already exists in the database
     *
     * @param userName The username to check
     * @return true if username exists, false otherwise
     */
    public boolean usernameExists(String userName) {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return false;

            PreparedStatement pstmt = con.prepareStatement(CHECK_USERNAME_EXISTS);
            pstmt.setString(1, userName);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int count = rs.getInt(1);
                return count > 0;
            }

            rs.close();
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("Error checking username: " + userName);
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Helper method to extract User object from ResultSet
     * Centralizes the mapping logic for consistency
     *
     * @param rs The ResultSet positioned at a valid row
     * @return User object populated with data from ResultSet
     * @throws SQLException if there's an error reading the ResultSet
     */
    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();

        // Getting values by column index (1-based)
        // OR by column name - both methods work
        user.setUserId(rs.getInt("user_id"));           // By name
        user.setUserName(rs.getString("user_name"));    // By name
        user.setPassword(rs.getString("password"));      // By name
        user.setEmail(rs.getString("email"));            // By name

        // Handle possible null date
        java.sql.Date sqlDate = rs.getDate("created_date");
        if (sqlDate != null) {
            user.setCreatedDate(new java.util.Date(sqlDate.getTime()));
        }

        // Convert 'Y'/'N' to boolean
        String activeFlag = rs.getString("is_active");
        user.setActive("Y".equalsIgnoreCase(activeFlag));

        return user;
    }
}
