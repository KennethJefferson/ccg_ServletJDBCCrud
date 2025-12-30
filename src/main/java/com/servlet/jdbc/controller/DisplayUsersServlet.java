package com.servlet.jdbc.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.servlet.jdbc.model.DBConnection;

/**
 * Display Users Servlet
 *
 * This servlet demonstrates how to:
 * - Execute SQL queries using JDBC
 * - Iterate through ResultSet
 * - Use ResultSetMetaData to get column information
 * - Display data in an HTML table
 *
 * Based on Java Servlets Tutorial - JDBC Series (Parts 52-57)
 */
@WebServlet("/DisplayUsersServlet")
public class DisplayUsersServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /**
     * Handles GET requests - displays all users from the database
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter writer = response.getWriter();

        // Start HTML output
        writer.println("<!DOCTYPE html>");
        writer.println("<html>");
        writer.println("<head>");
        writer.println("<title>Display Users</title>");
        writer.println("<link rel='stylesheet' href='css/styles.css'>");
        writer.println("</head>");
        writer.println("<body>");
        writer.println("<div class='container'>");
        writer.println("<h2>Users from Database</h2>");

        try {
            // Execute query to get all users
            String query = "SELECT * FROM login";
            ResultSet rs = DBConnection.dbResultSet(query);

            if (rs != null) {
                // Get metadata to dynamically get column names
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                writer.println("<p>Number of columns: " + columnCount + "</p>");

                // Display column information
                writer.println("<h3>Column Information:</h3>");
                writer.println("<ul>");
                for (int i = 1; i <= columnCount; i++) {
                    writer.println("<li>");
                    writer.println("Column " + i + ": " + metaData.getColumnName(i));
                    writer.println(" (Type: " + metaData.getColumnTypeName(i) + ")");
                    writer.println("</li>");
                }
                writer.println("</ul>");

                // Create table to display data
                writer.println("<table class='data-table'>");
                writer.println("<thead>");
                writer.println("<tr>");

                // Write table headers using column names from metadata
                for (int i = 1; i <= columnCount; i++) {
                    writer.println("<th>" + metaData.getColumnName(i) + "</th>");
                }
                writer.println("</tr>");
                writer.println("</thead>");

                writer.println("<tbody>");

                // Iterate through result set
                // IMPORTANT: Use while loop to get all rows
                // rs.next() moves cursor to next row and returns false when no more rows
                int rowCount = 0;
                while (rs.next()) {
                    rowCount++;
                    writer.println("<tr>");

                    // Get each column value
                    // Can use either column index (1-based) or column name
                    for (int i = 1; i <= columnCount; i++) {
                        // Using column index
                        String value = rs.getString(i);
                        writer.println("<td>" + (value != null ? value : "NULL") + "</td>");
                    }

                    writer.println("</tr>");
                }

                writer.println("</tbody>");
                writer.println("</table>");

                writer.println("<p>Total rows: " + rowCount + "</p>");

                // Demonstrate getting values by column name
                writer.println("<h3>Accessing Values by Column Name vs Index:</h3>");
                writer.println("<pre>");
                writer.println("// By column index (1-based):");
                writer.println("String username = rs.getString(1);");
                writer.println("");
                writer.println("// By column name:");
                writer.println("String username = rs.getString(\"user_name\");");
                writer.println("");
                writer.println("// IMPORTANT: Index is based on SELECT clause, not table structure!");
                writer.println("// SELECT password FROM login  --> password is index 1");
                writer.println("// SELECT user_name, password FROM login --> user_name=1, password=2");
                writer.println("</pre>");

            } else {
                writer.println("<p class='error'>Failed to retrieve data from database.</p>");
            }

        } catch (SQLException e) {
            writer.println("<div class='error-message'>");
            writer.println("<h3>Database Error</h3>");
            writer.println("<p>" + e.getMessage() + "</p>");
            writer.println("</div>");
            e.printStackTrace();
        }

        writer.println("<br>");
        writer.println("<a href='index.html' class='btn'>Home</a>");
        writer.println("<a href='UserCrudServlet?action=list' class='btn'>User Management</a>");
        writer.println("</div>");
        writer.println("</body>");
        writer.println("</html>");

        writer.close();
    }

    /**
     * Handles POST requests - redirects to GET
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
