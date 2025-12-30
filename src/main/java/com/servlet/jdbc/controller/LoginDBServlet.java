package com.servlet.jdbc.controller;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.servlet.jdbc.validation.ValidateLogin;

/**
 * Login Database Servlet
 *
 * This servlet handles user authentication against the database.
 * It receives username and password from the login form,
 * validates them against the database, and responds accordingly.
 *
 * Flow:
 * 1. Receive POST request from login.html
 * 2. Extract username and password parameters
 * 3. Call ValidateLogin to check credentials
 * 4. Return success or error message
 *
 * Based on Java Servlets Tutorial - JDBC Series (Parts 52-57)
 */
@WebServlet("/LoginDBServlet")
public class LoginDBServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /**
     * Handles POST requests from the login form
     * POST is used for login because it doesn't expose credentials in URL
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Set response content type
        response.setContentType("text/html");
        PrintWriter writer = response.getWriter();

        // Get username and password from request
        // These parameter names must match the 'name' attributes in HTML form
        String username = request.getParameter("uname");
        String password = request.getParameter("pass");

        // Debug output
        System.out.println("Login attempt - Username: " + username);

        // Create validator instance
        ValidateLogin vLogin = new ValidateLogin();

        // Check login credentials
        boolean isValidLogin = vLogin.checkLogin(username, password);

        // Build HTML response
        writer.println("<!DOCTYPE html>");
        writer.println("<html>");
        writer.println("<head>");
        writer.println("<title>Login Result</title>");
        writer.println("<link rel='stylesheet' href='css/styles.css'>");
        writer.println("</head>");
        writer.println("<body>");
        writer.println("<div class='container'>");

        if (isValidLogin) {
            // Login successful
            // Create session for the user
            HttpSession session = request.getSession();
            session.setAttribute("username", username);

            writer.println("<div class='success-message'>");
            writer.println("<h2>Login Successful!</h2>");
            writer.println("<p>Welcome, " + username + "!</p>");
            writer.println("<p>You have been successfully authenticated.</p>");
            writer.println("<a href='user-management.html' class='btn'>Go to User Management</a>");
            writer.println("<a href='DisplayUsersServlet' class='btn'>View All Users</a>");
            writer.println("</div>");
        } else {
            // Login failed
            writer.println("<div class='error-message'>");
            writer.println("<h2>Invalid Password</h2>");
            writer.println("<p>The username or password you entered is incorrect.</p>");
            writer.println("<p>Please try again.</p>");
            writer.println("<a href='login.html' class='btn'>Back to Login</a>");
            writer.println("</div>");
        }

        writer.println("</div>");
        writer.println("</body>");
        writer.println("</html>");

        writer.close();
    }

    /**
     * Handles GET requests
     * Redirects to login page (GET should not be used for login)
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.sendRedirect("login.html");
    }
}
