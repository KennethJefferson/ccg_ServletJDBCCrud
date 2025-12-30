package com.servlet.jdbc.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.servlet.jdbc.model.User;
import com.servlet.jdbc.model.UserDAO;

/**
 * User CRUD Servlet
 *
 * This servlet handles all CRUD (Create, Read, Update, Delete) operations
 * for user management. It demonstrates the complete lifecycle of database
 * operations using JDBC.
 *
 * Operations:
 * - CREATE: Add new users
 * - READ: Display user(s)
 * - UPDATE: Modify user data
 * - DELETE: Remove users
 *
 * Based on Java Servlets Tutorial - JDBC Series (Parts 52-57)
 */
@WebServlet("/UserCrudServlet")
public class UserCrudServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserDAO userDAO;

    /**
     * Initialize the servlet
     */
    @Override
    public void init() throws ServletException {
        super.init();
        userDAO = new UserDAO();
    }

    /**
     * Handles GET requests - Used for READ and DELETE operations
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if (action == null) {
            action = "list"; // Default action
        }

        switch (action) {
            case "list":
                listUsers(request, response);
                break;
            case "view":
                viewUser(request, response);
                break;
            case "delete":
                deleteUser(request, response);
                break;
            case "edit":
                showEditForm(request, response);
                break;
            default:
                listUsers(request, response);
        }
    }

    /**
     * Handles POST requests - Used for CREATE and UPDATE operations
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if (action == null) {
            action = "create";
        }

        switch (action) {
            case "create":
                createUser(request, response);
                break;
            case "update":
                updateUser(request, response);
                break;
            default:
                listUsers(request, response);
        }
    }

    /**
     * CREATE - Add a new user to the database
     */
    private void createUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html");
        PrintWriter writer = response.getWriter();

        // Get form parameters
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String email = request.getParameter("email");

        // Validate inputs
        if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {

            writeErrorPage(writer, "Username and password are required!",
                    "register.html");
            return;
        }

        // Check if username already exists
        if (userDAO.usernameExists(username)) {
            writeErrorPage(writer, "Username '" + username + "' already exists!",
                    "register.html");
            return;
        }

        // Create new user
        User newUser = new User(username, password);
        newUser.setEmail(email);

        boolean success = userDAO.createUser(newUser);

        if (success) {
            writeSuccessPage(writer, "User '" + username + "' created successfully!",
                    "UserCrudServlet?action=list");
        } else {
            writeErrorPage(writer, "Failed to create user. Please try again.",
                    "register.html");
        }

        writer.close();
    }

    /**
     * READ - List all users
     */
    private void listUsers(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html");
        PrintWriter writer = response.getWriter();

        List<User> users = userDAO.getAllUsers();

        writer.println("<!DOCTYPE html>");
        writer.println("<html>");
        writer.println("<head>");
        writer.println("<title>User List</title>");
        writer.println("<link rel='stylesheet' href='css/styles.css'>");
        writer.println("</head>");
        writer.println("<body>");
        writer.println("<div class='container'>");
        writer.println("<h2>All Users</h2>");

        if (users.isEmpty()) {
            writer.println("<p>No users found in the database.</p>");
        } else {
            writer.println("<table class='data-table'>");
            writer.println("<thead>");
            writer.println("<tr>");
            writer.println("<th>ID</th>");
            writer.println("<th>Username</th>");
            writer.println("<th>Email</th>");
            writer.println("<th>Active</th>");
            writer.println("<th>Actions</th>");
            writer.println("</tr>");
            writer.println("</thead>");
            writer.println("<tbody>");

            for (User user : users) {
                writer.println("<tr>");
                writer.println("<td>" + user.getUserId() + "</td>");
                writer.println("<td>" + user.getUserName() + "</td>");
                writer.println("<td>" + (user.getEmail() != null ? user.getEmail() : "N/A") + "</td>");
                writer.println("<td>" + (user.isActive() ? "Yes" : "No") + "</td>");
                writer.println("<td class='actions'>");
                writer.println("<a href='UserCrudServlet?action=view&id=" + user.getUserId() + "' class='btn btn-small'>View</a>");
                writer.println("<a href='UserCrudServlet?action=edit&id=" + user.getUserId() + "' class='btn btn-small'>Edit</a>");
                writer.println("<a href='UserCrudServlet?action=delete&id=" + user.getUserId() + "' class='btn btn-small btn-danger' onclick=\"return confirm('Are you sure?');\">Delete</a>");
                writer.println("</td>");
                writer.println("</tr>");
            }

            writer.println("</tbody>");
            writer.println("</table>");
        }

        writer.println("<br>");
        writer.println("<a href='register.html' class='btn'>Add New User</a>");
        writer.println("<a href='index.html' class='btn'>Home</a>");
        writer.println("</div>");
        writer.println("</body>");
        writer.println("</html>");

        writer.close();
    }

    /**
     * READ - View single user details
     */
    private void viewUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html");
        PrintWriter writer = response.getWriter();

        String idParam = request.getParameter("id");

        if (idParam == null || idParam.trim().isEmpty()) {
            writeErrorPage(writer, "User ID is required!", "UserCrudServlet?action=list");
            return;
        }

        try {
            int userId = Integer.parseInt(idParam);
            User user = userDAO.getUserById(userId);

            if (user == null) {
                writeErrorPage(writer, "User not found!", "UserCrudServlet?action=list");
                return;
            }

            writer.println("<!DOCTYPE html>");
            writer.println("<html>");
            writer.println("<head>");
            writer.println("<title>User Details</title>");
            writer.println("<link rel='stylesheet' href='css/styles.css'>");
            writer.println("</head>");
            writer.println("<body>");
            writer.println("<div class='container'>");
            writer.println("<h2>User Details</h2>");
            writer.println("<div class='user-details'>");
            writer.println("<p><strong>User ID:</strong> " + user.getUserId() + "</p>");
            writer.println("<p><strong>Username:</strong> " + user.getUserName() + "</p>");
            writer.println("<p><strong>Email:</strong> " + (user.getEmail() != null ? user.getEmail() : "N/A") + "</p>");
            writer.println("<p><strong>Created:</strong> " + (user.getCreatedDate() != null ? user.getCreatedDate() : "N/A") + "</p>");
            writer.println("<p><strong>Active:</strong> " + (user.isActive() ? "Yes" : "No") + "</p>");
            writer.println("</div>");
            writer.println("<br>");
            writer.println("<a href='UserCrudServlet?action=edit&id=" + user.getUserId() + "' class='btn'>Edit</a>");
            writer.println("<a href='UserCrudServlet?action=list' class='btn'>Back to List</a>");
            writer.println("</div>");
            writer.println("</body>");
            writer.println("</html>");

        } catch (NumberFormatException e) {
            writeErrorPage(writer, "Invalid user ID!", "UserCrudServlet?action=list");
        }

        writer.close();
    }

    /**
     * Show edit form for a user
     */
    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html");
        PrintWriter writer = response.getWriter();

        String idParam = request.getParameter("id");

        if (idParam == null) {
            writeErrorPage(writer, "User ID is required!", "UserCrudServlet?action=list");
            return;
        }

        try {
            int userId = Integer.parseInt(idParam);
            User user = userDAO.getUserById(userId);

            if (user == null) {
                writeErrorPage(writer, "User not found!", "UserCrudServlet?action=list");
                return;
            }

            writer.println("<!DOCTYPE html>");
            writer.println("<html>");
            writer.println("<head>");
            writer.println("<title>Edit User</title>");
            writer.println("<link rel='stylesheet' href='css/styles.css'>");
            writer.println("</head>");
            writer.println("<body>");
            writer.println("<div class='container'>");
            writer.println("<h2>Edit User</h2>");
            writer.println("<form action='UserCrudServlet' method='post' class='form'>");
            writer.println("<input type='hidden' name='action' value='update'>");
            writer.println("<input type='hidden' name='userId' value='" + user.getUserId() + "'>");

            writer.println("<div class='form-group'>");
            writer.println("<label for='username'>Username:</label>");
            writer.println("<input type='text' id='username' name='username' value='" + user.getUserName() + "' required>");
            writer.println("</div>");

            writer.println("<div class='form-group'>");
            writer.println("<label for='password'>Password:</label>");
            writer.println("<input type='password' id='password' name='password' value='" + user.getPassword() + "' required>");
            writer.println("</div>");

            writer.println("<div class='form-group'>");
            writer.println("<label for='email'>Email:</label>");
            writer.println("<input type='email' id='email' name='email' value='" + (user.getEmail() != null ? user.getEmail() : "") + "'>");
            writer.println("</div>");

            writer.println("<div class='form-group'>");
            writer.println("<button type='submit' class='btn'>Update User</button>");
            writer.println("<a href='UserCrudServlet?action=list' class='btn btn-secondary'>Cancel</a>");
            writer.println("</div>");

            writer.println("</form>");
            writer.println("</div>");
            writer.println("</body>");
            writer.println("</html>");

        } catch (NumberFormatException e) {
            writeErrorPage(writer, "Invalid user ID!", "UserCrudServlet?action=list");
        }

        writer.close();
    }

    /**
     * UPDATE - Modify an existing user
     */
    private void updateUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html");
        PrintWriter writer = response.getWriter();

        String userIdParam = request.getParameter("userId");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String email = request.getParameter("email");

        if (userIdParam == null || username == null || password == null) {
            writeErrorPage(writer, "Missing required fields!",
                    "UserCrudServlet?action=list");
            return;
        }

        try {
            int userId = Integer.parseInt(userIdParam);

            User user = new User();
            user.setUserId(userId);
            user.setUserName(username);
            user.setPassword(password);
            user.setEmail(email);

            boolean success = userDAO.updateUser(user);

            if (success) {
                writeSuccessPage(writer, "User updated successfully!",
                        "UserCrudServlet?action=list");
            } else {
                writeErrorPage(writer, "Failed to update user.",
                        "UserCrudServlet?action=edit&id=" + userId);
            }

        } catch (NumberFormatException e) {
            writeErrorPage(writer, "Invalid user ID!", "UserCrudServlet?action=list");
        }

        writer.close();
    }

    /**
     * DELETE - Remove a user from the database
     */
    private void deleteUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html");
        PrintWriter writer = response.getWriter();

        String idParam = request.getParameter("id");

        if (idParam == null) {
            writeErrorPage(writer, "User ID is required!", "UserCrudServlet?action=list");
            return;
        }

        try {
            int userId = Integer.parseInt(idParam);

            boolean success = userDAO.deleteUser(userId);

            if (success) {
                writeSuccessPage(writer, "User deleted successfully!",
                        "UserCrudServlet?action=list");
            } else {
                writeErrorPage(writer, "Failed to delete user.",
                        "UserCrudServlet?action=list");
            }

        } catch (NumberFormatException e) {
            writeErrorPage(writer, "Invalid user ID!", "UserCrudServlet?action=list");
        }

        writer.close();
    }

    /**
     * Helper method to write success page
     */
    private void writeSuccessPage(PrintWriter writer, String message, String redirectUrl) {
        writer.println("<!DOCTYPE html>");
        writer.println("<html>");
        writer.println("<head>");
        writer.println("<title>Success</title>");
        writer.println("<link rel='stylesheet' href='css/styles.css'>");
        writer.println("<meta http-equiv='refresh' content='2;url=" + redirectUrl + "'>");
        writer.println("</head>");
        writer.println("<body>");
        writer.println("<div class='container'>");
        writer.println("<div class='success-message'>");
        writer.println("<h2>Success!</h2>");
        writer.println("<p>" + message + "</p>");
        writer.println("<p>Redirecting...</p>");
        writer.println("<a href='" + redirectUrl + "' class='btn'>Continue</a>");
        writer.println("</div>");
        writer.println("</div>");
        writer.println("</body>");
        writer.println("</html>");
    }

    /**
     * Helper method to write error page
     */
    private void writeErrorPage(PrintWriter writer, String message, String backUrl) {
        writer.println("<!DOCTYPE html>");
        writer.println("<html>");
        writer.println("<head>");
        writer.println("<title>Error</title>");
        writer.println("<link rel='stylesheet' href='css/styles.css'>");
        writer.println("</head>");
        writer.println("<body>");
        writer.println("<div class='container'>");
        writer.println("<div class='error-message'>");
        writer.println("<h2>Error</h2>");
        writer.println("<p>" + message + "</p>");
        writer.println("<a href='" + backUrl + "' class='btn'>Go Back</a>");
        writer.println("</div>");
        writer.println("</div>");
        writer.println("</body>");
        writer.println("</html>");
    }
}
