<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Accountant User Interface</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 0;
            padding: 20px;
            background-color: #f5f5f5;
        }
        .header {
            background-color: #28a745;
            color: white;
            padding: 20px;
            text-align: center;
            margin-bottom: 20px;
            border-radius: 5px;
        }
        .container {
            max-width: 1200px;
            margin: 0 auto;
            background-color: white;
            padding: 20px;
            border-radius: 5px;
            box-shadow: 0 0 10px rgba(0,0,0,0.1);
        }
        .form-section {
            margin-bottom: 20px;
        }
        .form-section h3 {
            color: #28a745;
            margin-bottom: 10px;
        }
        select {
            width: 100%;
            padding: 10px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
        }
        .button-group {
            margin: 20px 0;
        }
        .btn {
            padding: 10px 20px;
            margin: 0 5px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
        }
        .btn-execute {
            background-color: #28a745;
            color: white;
        }
        .btn-clear {
            background-color: #ffc107;
            color: black;
        }
        .btn:hover {
            opacity: 0.8;
        }
        .results {
            margin-top: 20px;
            padding: 20px;
            background-color: #f8f9fa;
            border: 1px solid #dee2e6;
            border-radius: 5px;
            min-height: 200px;
        }
        .results h3 {
            color: #28a745;
            margin-top: 0;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 10px;
        }
        th, td {
            border: 1px solid #ddd;
            padding: 8px;
            text-align: left;
        }
        th {
            background-color: #f2f2f2;
        }
        .error {
            color: #dc3545;
            font-weight: bold;
        }
        .success {
            color: #28a745;
            font-weight: bold;
        }
        .info {
            color: #17a2b8;
            font-weight: bold;
        }
    </style>
</head>
<body>
    <div class="header">
        <h1>Accountant User Interface</h1>
        <p>Welcome <%= session.getAttribute("username") != null ? session.getAttribute("username") : "Accountant" %>! You can execute stored procedures.</p>
    </div>
    
    <div class="container">
        <form method="post" action="accountantuser">
            <div class="form-section">
                <h3>Select Report:</h3>
                <select name="reportType" id="reportType">
                    <option value="">-- Select a Report --</option>
                    <option value="1" <%= "1".equals(request.getParameter("reportType")) ? "selected" : "" %>>Get The Maximum Status Of All Suppliers</option>
                    <option value="2" <%= "2".equals(request.getParameter("reportType")) ? "selected" : "" %>>Get The Sum Of All Parts Weights</option>
                    <option value="3" <%= "3".equals(request.getParameter("reportType")) ? "selected" : "" %>>Get The Sum Of All Parts Weights From Suppliers In City</option>
                    <option value="4" <%= "4".equals(request.getParameter("reportType")) ? "selected" : "" %>>Get The Number Of Shipments</option>
                    <option value="5" <%= "5".equals(request.getParameter("reportType")) ? "selected" : "" %>>Get The Name And Number Of Workers Of The Job With The Most Workers</option>
                </select>
                <div class="button-group">
                    <button type="submit" name="action" value="execute" class="btn btn-execute">Execute Report</button>
                    <button type="submit" name="action" value="clear" class="btn btn-clear">Clear Results</button>
                </div>
            </div>
        </form>
        
        <div class="results">
            <h3>Results:</h3>
            <div id="results-content">
                <%
                    String results = (String) request.getAttribute("results");
                    String error = (String) request.getAttribute("error");
                    String message = (String) request.getAttribute("message");
                    
                    if (error != null) {
                        out.println("<div class='error'>" + error + "</div>");
                    } else if (message != null) {
                        out.println("<div class='info'>" + message + "</div>");
                    } else if (results != null) {
                        out.println(results);
                    } else {
                        out.println("No results to display.");
                    }
                %>
            </div>
        </div>
    </div>
</body>
</html>