/* Name: Sean Heisey
Course: CNT 4714 – Summer 2025 – Project Four
Assignment title: A Three-Tier Distributed Web-Based Application
Date: July 31, 2025
Class: RootUserServlet
*/

import java.io.*;
import java.sql.*;
import java.util.Properties;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class RootUserServlet extends HttpServlet {
    public void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Check if user is authenticated
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("authenticated") == null) {
            response.sendRedirect("authentication.html");
            return;
        }
        String sqlCommand = request.getParameter("sqlCommand");
        String action = request.getParameter("action");
        if ("clear".equals(action)) {
            // Clear results
            request.setAttribute("results", "");
            request.setAttribute("sqlCommand", "");
            request.getRequestDispatcher("rootHome.jsp").forward(request, response);
            return;
        }
        if ("execute".equals(action) && (sqlCommand == null || sqlCommand.trim().isEmpty())) {
            request.setAttribute("results", "<div class='error'>Please enter a SQL command.</div>");
            request.getRequestDispatcher("rootHome.jsp").forward(request, response);
            return;
        }
        // Load properties for root user
        Properties props = new Properties();
        InputStream input = null;
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try {
            // Load properties file
            input = getServletContext().getResourceAsStream("/WEB-INF/lib/root.properties");
            if (input == null) {
                throw new FileNotFoundException("Properties file not found in /WEB-INF/lib/root.properties");
            }
            props.load(input);
            String url = props.getProperty("db.url");
            String username = props.getProperty("db.username");
            String password = props.getProperty("db.password");
            // Debug output
            System.out.println("Properties loaded successfully");
            System.out.println("URL: " + url);
            System.out.println("Username: " + username);
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Connect to project4 database
            conn = DriverManager.getConnection(url, username, password);
            if ("execute".equals(action)) {
                // Check if this is an insert/update to shipments that might trigger business logic
                boolean isShipmentUpdate = sqlCommand.toLowerCase().contains("shipments") &&
                                         (sqlCommand.toLowerCase().contains("insert") || 
                                          sqlCommand.toLowerCase().contains("update")); 
                stmt = conn.createStatement();
                boolean hasResults = stmt.execute(sqlCommand);
                StringBuilder resultHtml = new StringBuilder();
                if (hasResults) {
                    // SELECT query - display results
                    rs = stmt.getResultSet();
                    resultHtml.append(formatQueryResults(rs));
                } else {
                    // INSERT/UPDATE/DELETE - check for business logic
                    int rowsAffected = stmt.getUpdateCount();
                    // Apply business logic if this was a shipment update
                    if (isShipmentUpdate) {
                        String businessLogicResult = handleBusinessLogic(conn, sqlCommand);
                        resultHtml.append(businessLogicResult);
                    }
                    // Display success message
                    resultHtml.append("<div class='success'>Command executed successfully!</div>");
                    resultHtml.append("<div class='info'>Rows affected: ").append(rowsAffected).append("</div>");
                }
                // Set results and preserve the SQL command
                request.setAttribute("results", resultHtml.toString());
                request.setAttribute("sqlCommand", sqlCommand);
            }
        } catch (SQLException e) {
            // Display SQL error
            String errorMsg = "<div class='error'>SQL Error: " + e.getMessage() + "</div>";
            request.setAttribute("results", errorMsg);
            request.setAttribute("sqlCommand", sqlCommand);
            e.printStackTrace();
        } catch (Exception e) {
            String errorMsg = "<div class='error'>Error: " + e.getMessage() + "</div>";
            request.setAttribute("results", errorMsg);
            request.setAttribute("sqlCommand", sqlCommand);
            e.printStackTrace();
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
        // Forward back to JSP
        request.getRequestDispatcher("rootHome.jsp").forward(request, response);
    }
    private String formatQueryResults(ResultSet rs) throws SQLException {
        StringBuilder html = new StringBuilder();
        // Get column metadata
        ResultSetMetaData rsmd = rs.getMetaData();
        int columnCount = rsmd.getColumnCount();
        html.append("<table>");
        // Display column headers
        html.append("<tr>");
        for (int i = 1; i <= columnCount; i++) {
            html.append("<th>").append(rsmd.getColumnName(i)).append("</th>");
        }
        html.append("</tr>");
        // Display data rows
        int rowCount = 0;
        while (rs.next()) {
            html.append("<tr>");
            for (int i = 1; i <= columnCount; i++) {
                String value = rs.getString(i);
                html.append("<td>").append(value != null ? value : "").append("</td>");
            }
            html.append("</tr>");
            rowCount++;
        }
        html.append("</table>");
        if (rowCount == 0) {
            html.append("<div class='info'>No results found.</div>");
        } else {
            html.append("<div class='info'>").append(rowCount).append(" row(s) returned.</div>");
        }
        return html.toString();
    }
    private String handleBusinessLogic(Connection conn, String sqlCommand) throws SQLException {
        // Check if the command involves quantity >= 100
        // This is a simplified check - in production you'd parse the SQL more carefully
        // Business logic: Increase supplier status by 5 for suppliers with shipments quantity >= 100
        String updateQuery = "UPDATE suppliers SET status = status + 5 WHERE snum IN " +
                           "(SELECT DISTINCT snum FROM shipments WHERE quantity >= 100)";
        Statement stmt = conn.createStatement();
        int suppliersUpdated = stmt.executeUpdate(updateQuery);
        stmt.close();
        // Create alert message as shown in project requirements
        StringBuilder alertMsg = new StringBuilder();
        alertMsg.append("<div class='info'>");
        alertMsg.append("<strong>Business Logic Alert:</strong> Supplier status values have been updated for suppliers with shipments having quantity >= 100.<br>");
        alertMsg.append("Number of suppliers updated: ").append(suppliersUpdated);
        alertMsg.append("</div>");
        return alertMsg.toString();
    }
}