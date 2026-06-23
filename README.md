# Student Management System

A full-stack Student Management System built with Java Servlets, JSP, JDBC, MySQL, Tomcat 10, HTML, CSS, and JavaScript.

## Features
- **Authentication**: Secure login/logout functionality for administrators.
- **Dashboard**: Overview of key metrics (Total Students, Attendance, Average Marks, Top Performer).
- **Student Management**: Full CRUD operations for student records.
- **Attendance Tracking**: Mark, view, edit, and delete daily attendance.
- **Academic Performance**: Manage student marks across different subjects.
- **Reporting**: Generate detailed reports containing academic marks and recent attendance for a specific student.

## Technology Stack
- **Frontend**: HTML5, CSS3 (Modern, Responsive UI with Custom CSS variables), JavaScript
- **Backend**: Java Servlets (Jakarta EE 10), JSP, JSTL
- **Database**: MySQL 8.0+
- **Server**: Apache Tomcat 10+
- **Build Tool**: Maven

## Setup Guide

1. **Database Setup**
   - Ensure MySQL is running.
   - Execute the `database_schema.sql` script in your MySQL client to create the database, tables, and insert a default admin user.
   - Default Admin Credentials:
     - **Username**: admin
     - **Password**: admin123

2. **Configure Database Connection**
   - If your local MySQL configuration requires a different username/password (default is root with no password), update the constants in `src/main/java/util/DBConnection.java`.

3. **Build the Project**
   - Ensure Maven is installed on your system.
   - Open your terminal and run the following command in the project root directory:
     ```bash
     mvn clean install
     ```
   - This will download dependencies and generate a `StudentManagementSystem.war` file in the `target/` directory.

4. **Deploy to Tomcat**
   - Copy the generated `.war` file to your Tomcat 10 `webapps/` directory, or deploy it directly via your IDE (e.g., IntelliJ IDEA, Eclipse, or VS Code Tomcat extension).
   - Start the Tomcat server.
   - Access the application in your browser at: `http://localhost:8080/StudentManagementSystem/login` (The context path depends on how you deploy it).

## Project Structure
The application follows the MVC (Model-View-Controller) architecture.
- **Models (Entities)**: `src/main/java/model/`
- **Data Access Objects (DAOs)**: `src/main/java/dao/`
- **Controllers (Servlets)**: `src/main/java/controller/`
- **Views (JSPs)**: `src/main/webapp/jsp/`
- **Assets (CSS/JS)**: `src/main/webapp/css/` and `src/main/webapp/js/`
