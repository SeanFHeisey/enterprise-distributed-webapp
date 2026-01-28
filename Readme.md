# Enterprise Distributed Web Application

A three-tier distributed web application using Java Servlets, JSP, and MySQL with role-based access control and server-side business logic.

## Features

- **Role-Based Access Control**: Four user levels (root, client, accountant, system) with distinct permissions
- **Business Logic Layer**: Automatic supplier status updates when shipment quantities exceed thresholds
- **Accountant Interface**: Execute stored procedures via CallableStatement for report generation
- **Secure Authentication**: Session-based credential validation against MySQL database

## Tech Stack

- Java Servlets & JSP
- MySQL Database
- Apache Tomcat 10.1
- JDBC

## Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/SeanFHeisey/enterprise-distributed-webapp.git
   ```

2. **Configure database credentials**
   ```bash
   cp WEB-INF/client.properties.example WEB-INF/client.properties
   cp WEB-INF/root.properties.example WEB-INF/root.properties
   cp WEB-INF/systemapp.properties.example WEB-INF/systemapp.properties
   cp WEB-INF/theaccountant.properties.example WEB-INF/theaccountant.properties
   ```
   Update each file with your MySQL credentials.

3. **Add MySQL Connector**
   - Download [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/)
   - Place JAR in `WEB-INF/lib/`

4. **Deploy to Tomcat**
   - Copy project to `tomcat/webapps/`
   - Start Tomcat

5. **Access**: `http://localhost:8080/enterprise-distributed-webapp/`

## Architecture

```
┌─────────────┐     ┌─────────────────┐     ┌──────────────┐
│   Client    │────▶│  Business Logic │────▶│   MySQL DB   │
│  (Browser)  │◀────│   (Servlets)    │◀────│  (project4)  │
└─────────────┘     └─────────────────┘     └──────────────┘
```

## User Roles

| Role | Access |
|------|--------|
| Root | Full SQL access + business logic |
| Client | SELECT queries only |
| Accountant | Stored procedure reports |