/* Name: Sean Heisey
Course: CNT 4714 – Summer 2025 – Project Four
Assignment title: A Three-Tier Distributed Web-Based Application
Date: July 31, 2025
Class: AuthenticationServlet
*/

import java.io.*;
import java.sql.*;
import java.util.Properties;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class AuthenticationServlet extends HttpServlet {
    public void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        // Trim whitespace and handle null values
        if (username != null) username = username.trim();
        if (password != null) password = password.trim();
        // Debug output
        System.out.println("=== AUTHENTICATION DEBUG ===");
        System.out.println("Attempting to authenticate user: '" + username + "'");
        System.out.println("Password received: '" + password + "'");
        System.out.println("Username length: " + (username != null ? username.length() : "null"));
        System.out.println("Password length: " + (password != null ? password.length() : "null"));
        // Load system properties for database connection
        Properties props = new Properties();
        InputStream input = null;
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            // Load the properties file from WEB-INF/lib
            input = getServletContext().getResourceAsStream("/WEB-INF/lib/systemapp.properties");
            if (input == null) {
                // Try alternative path
                String realPath = getServletContext().getRealPath("/WEB-INF/lib/systemapp.properties");
                System.out.println("Trying file path: " + realPath);
                if (realPath != null) {
                    input = new FileInputStream(realPath);
                }
            }
            if (input == null) {
                throw new FileNotFoundException("systemapp.properties not found in /WEB-INF/lib/");
            }
            props.load(input);
            System.out.println("Properties loaded successfully");
            // Get database connection properties - check both possible property names
            String url = props.getProperty("db.url");
            if (url == null) url = props.getProperty("url");
            String dbUsername = props.getProperty("db.username");
            if (dbUsername == null) dbUsername = props.getProperty("username");
            String dbPassword = props.getProperty("db.password");
            if (dbPassword == null) dbPassword = props.getProperty("password");
            System.out.println("Database URL: " + url);
            System.out.println("Database Username: " + dbUsername);
            if (url == null || dbUsername == null || dbPassword == null) {
                throw new SQLException("Database connection properties not found");
            }
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Connect to credentialsDB
            conn = DriverManager.getConnection(url, dbUsername, dbPassword);
            System.out.println("Database connection successful");
            // First, let's check what's actually in the database
            String debugQuery = "SELECT * FROM usercredentials";
            Statement debugStmt = conn.createStatement();
            ResultSet debugRs = debugStmt.executeQuery(debugQuery);
            System.out.println("=== Users in database ===");
            while (debugRs.next()) {
                String dbUser = debugRs.getString("login_username");
                String dbPass = debugRs.getString("login_password");
                System.out.println("DB Username: '" + dbUser + "' (length: " + dbUser.length() + ")");
                System.out.println("DB Password: '" + dbPass + "' (length: " + dbPass.length() + ")");
                System.out.println("Username match: " + (username != null && username.equals(dbUser)));
                System.out.println("Password match: " + (password != null && password.equals(dbPass)));
                System.out.println("---");
            }
            debugRs.close();
            debugStmt.close();
            // Check credentials - updated query to match your actual column names
            String query = "SELECT login_username, login_password FROM usercredentials WHERE login_username = ? AND login_password = ?";
            stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, password);
            System.out.println("Executing query: " + query);
            System.out.println("With parameters: '" + username + "', '" + password + "'");
            rs = stmt.executeQuery();
            if (rs.next()) {
                System.out.println("Authentication successful for user: " + username);
                // Valid credentials - create session and set attributes
                HttpSession session = request.getSession();
                session.setAttribute("authenticated", true);
                session.setAttribute("username", username);
                // Redirect based on user type
                if ("root".equals(username)) {
                    System.out.println("Redirecting to rootHome.jsp");
                    response.sendRedirect("rootHome.jsp");
                } else if ("client".equals(username)) {
                    System.out.println("Redirecting to clientHome.jsp");
                    response.sendRedirect("clientHome.jsp");
                } else if ("theaccountant".equals(username)) {
                    System.out.println("Redirecting to accountantHome.jsp");
                    response.sendRedirect("accountantHome.jsp");
                } else {
                    System.out.println("Unknown user type: " + username);
                    response.sendRedirect("errorpage.html");
                }
            } else {
                System.out.println("Authentication failed for user: " + username);
                System.out.println("No matching record found in database");
                // Invalid credentials - redirect to error page
                response.sendRedirect("errorpage.html");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL driver not found: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect("errorpage.html");
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect("errorpage.html");
        } catch (Exception e) {
            System.err.println("General error: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect("errorpage.html");
        } finally {
            // Close resources
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
                if (input != null) input.close();
            } catch (SQLException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}