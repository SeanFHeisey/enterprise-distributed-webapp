/* Name: Sean Heisey
Course: CNT 4714 – Summer 2025 – Project Four
Assignment title: A Three-Tier Distributed Web-Based Application
Date: July 31, 2025
Class: AccountantUserServlet
*/

import java.io.*;
import java.sql.*;
import java.util.Properties;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class AccountantUserServlet extends HttpServlet {
    public void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Check if user is authenticated
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("authenticated") == null) {
            response.sendRedirect("authentication.html");
            return;
        }
        String reportType = request.getParameter("reportType");
        String action = request.getParameter("action");
        if ("clear".equals(action)) {
            // Clear results
            request.setAttribute("results", "");
            request.getRequestDispatcher("accountantHome.jsp").forward(request, response);
            return;
        }
        if ("execute".equals(action) && (reportType == null || reportType.trim().isEmpty())) {
            request.setAttribute("results", "<div class='error'>Please select a report.</div>");
            request.getRequestDispatcher("accountantHome.jsp").forward(request, response);
            return;
        }
        // Load properties for accountant user
        Properties props = new Properties();
        InputStream input = null;
        Connection conn = null;
        CallableStatement cstmt = null;
        ResultSet rs = null;
        try {
            // Load properties file
            input = getServletContext().getResourceAsStream("/WEB-INF/lib/theaccountant.properties");
            if (input == null) {
                throw new FileNotFoundException("Properties file not found in /WEB-INF/lib/theaccountant.properties");
            }
            props.load(input);
            // Use consistent property names with other servlets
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
                // Execute stored procedure based on report type
                String procedureCall = "";
                String reportTitle = "";
                switch (reportType) {
                    case "1":
                        procedureCall = "{call Get_The_Maximum_Status_Of_All_Suppliers()}";
                        reportTitle = "Maximum Status of All Suppliers";
                        break;
                    case "2":
                        procedureCall = "{call Get_The_Sum_Of_All_Parts_Weights()}";
                        reportTitle = "Sum of All Parts Weights";
                        break;
                    case "3":
                        procedureCall = "{call Get_The_Sum_Of_All_Parts_Weights_From_Suppliers_In_City(?)}";
                        reportTitle = "Sum of Parts Weights from Suppliers in Specific City";
                        break;
                    case "4":
                        procedureCall = "{call Get_The_Number_Of_Shipments()}";
                        reportTitle = "Total Number of Shipments";
                        break;
                    case "5":
                        procedureCall = "{call Get_The_Name_And_Number_Of_Workers_Of_The_Job_With_The_Most_Workers()}";
                        reportTitle = "Job with Most Workers";
                        break;
                    default:
                        throw new ServletException("Invalid report type");
                }
                cstmt = conn.prepareCall(procedureCall);
                // Handle stored procedure that requires parameter (report type 3)
                if (reportType.equals("3")) {
                    cstmt.setString(1, "London"); // You can make this dynamic if needed
                }
                rs = cstmt.executeQuery();
                // Format results and set as request attribute
                String resultHtml = formatQueryResults(rs, reportTitle);
                request.setAttribute("results", resultHtml);
            } 
        } catch (SQLException e) {
            // Display SQL error
            String errorMsg = "<div class='error'>SQL Error: " + e.getMessage() + "</div>";
            request.setAttribute("results", errorMsg);
            e.printStackTrace();
        } catch (Exception e) {
            String errorMsg = "<div class='error'>Error: " + e.getMessage() + "</div>";
            request.setAttribute("results", errorMsg);
            e.printStackTrace();
        } finally {
            // Close resources
            try {
                if (rs != null) rs.close();
                if (cstmt != null) cstmt.close();
                if (conn != null) conn.close();
                if (input != null) input.close();
            } catch (SQLException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        // Forward back to JSP
        request.getRequestDispatcher("accountantHome.jsp").forward(request, response);
    }
    private String formatQueryResults(ResultSet rs, String reportTitle) throws SQLException {
        StringBuilder html = new StringBuilder();
        html.append("<h3>").append(reportTitle).append("</h3>");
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
}