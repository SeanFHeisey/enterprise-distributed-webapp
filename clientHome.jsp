<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Client User Interface</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 0;
            padding: 20px;
            background-color: #f5f5f5;
        }
        .header {
            background-color: #007bff;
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
            color: #007bff;
            margin-bottom: 10px;
        }
        textarea {
            width: 100%;
            height: 100px;
            padding: 10px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-family: monospace;
            font-size: 14px;
            resize: vertical;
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
        .btn-reset {
            background-color: #6c757d;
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
            color: #007bff;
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
        <h1>Client User Interface</h1>
        <p>Welcome <%= session.getAttribute("username") %>! You have read-only access to the database.</p>
    </div>
    
    <div class="container">
        <div class="form-section">
            <h3>Enter SQL Command:</h3>
            <form method="post" action="clientuser">
                <textarea name="sqlCommand" placeholder="Enter your SQL command here..."></textarea>
                <div class="button-group">
                    <button type="submit" name="action" value="execute" class="btn btn-execute">Execute Command</button>
                    <button type="reset" class="btn btn-reset">Reset Form</button>
                    <button type="submit" name="action" value="clear" class="btn btn-clear">Clear Results</button>
                </div>
            </form>
        </div>
        
        <div class="results">
            <h3>Results:</h3>
            <div id="results-content">
                <%= request.getAttribute("results") != null ? request.getAttribute("results") : "No results to display." %>
            </div>
        </div>
    </div>
</body>
</html>