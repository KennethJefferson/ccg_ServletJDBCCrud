package com.servlet.jdbc.model;

import java.util.Date;

/**
 * User Entity/POJO (Plain Old Java Object)
 *
 * Represents a user in the system with properties matching the LOGIN database table.
 * This class follows the JavaBean conventions:
 * - Private fields
 * - Public getter/setter methods
 * - No-argument constructor
 *
 * Based on Java Servlets Tutorial - JDBC Series
 */
public class User {

    // User properties matching database columns
    private int userId;
    private String userName;
    private String password;
    private String email;
    private Date createdDate;
    private boolean isActive;

    /**
     * Default no-argument constructor
     * Required for JavaBean specification
     */
    public User() {
        // Default constructor
    }

    /**
     * Constructor with essential fields
     *
     * @param userName The user's login name
     * @param password The user's password
     */
    public User(String userName, String password) {
        this.userName = userName;
        this.password = password;
        this.isActive = true;
    }

    /**
     * Full constructor with all fields
     *
     * @param userId      The unique user ID
     * @param userName    The user's login name
     * @param password    The user's password
     * @param email       The user's email address
     * @param createdDate The date the account was created
     * @param isActive    Whether the account is active
     */
    public User(int userId, String userName, String password, String email,
                Date createdDate, boolean isActive) {
        this.userId = userId;
        this.userName = userName;
        this.password = password;
        this.email = email;
        this.createdDate = createdDate;
        this.isActive = isActive;
    }

    // Getters and Setters

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    /**
     * String representation of the User object
     * Useful for debugging and logging
     */
    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", userName='" + userName + '\'' +
                ", email='" + email + '\'' +
                ", createdDate=" + createdDate +
                ", isActive=" + isActive +
                '}';
    }

    /**
     * Equality check based on userId
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User user = (User) obj;
        return userId == user.userId;
    }

    /**
     * Hash code based on userId
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(userId);
    }
}
