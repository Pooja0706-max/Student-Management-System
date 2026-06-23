package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class MigrateDB {
    public static void main(String[] args) {
        String URL = "jdbc:mysql://localhost:3306/student_management_system?useSSL=false&serverTimezone=UTC";
        String USER = "root";
        String PASSWORD = "";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            
            try {
                stmt.execute("CREATE DATABASE IF NOT EXISTS student_management_system");
                System.out.println("Database verified/created.");
            } catch (Exception e) {
                System.out.println("DB create error: " + e.getMessage());
            }

            stmt.execute("USE student_management_system");

            try {
                stmt.execute("CREATE TABLE IF NOT EXISTS admin (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "username VARCHAR(50) NOT NULL UNIQUE," +
                        "password VARCHAR(255) NOT NULL" +
                        ")");
                stmt.execute("INSERT INTO admin (username, password) VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9') ON DUPLICATE KEY UPDATE username=username");
                System.out.println("Admin table verified.");
            } catch (Exception e) {
                System.out.println("Admin table create error: " + e.getMessage());
            }

            try {
                stmt.execute("CREATE TABLE IF NOT EXISTS students (" +
                        "student_id VARCHAR(20) PRIMARY KEY," +
                        "name VARCHAR(100) NOT NULL," +
                        "email VARCHAR(100) NOT NULL UNIQUE," +
                        "phone VARCHAR(20) NOT NULL," +
                        "course VARCHAR(100) NOT NULL," +
                        "gender VARCHAR(10) NOT NULL," +
                        "dob DATE NOT NULL," +
                        "address TEXT NOT NULL," +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                        ")");
                System.out.println("Students table verified.");
            } catch (Exception e) {
                System.out.println("Students table create error: " + e.getMessage());
            }

            try {
                stmt.execute("CREATE TABLE IF NOT EXISTS attendance (" +
                        "attendance_id INT AUTO_INCREMENT PRIMARY KEY," +
                        "student_id VARCHAR(20) NOT NULL," +
                        "attendance_date DATE NOT NULL," +
                        "subject VARCHAR(100) NOT NULL DEFAULT 'General'," +
                        "status ENUM('Present', 'Absent') NOT NULL," +
                        "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE," +
                        "UNIQUE KEY unique_attendance (student_id, attendance_date, subject)" +
                        ")");
                System.out.println("Attendance table verified.");
            } catch (Exception e) {
                System.out.println("Attendance table create error: " + e.getMessage());
            }

            try {
                stmt.execute("ALTER TABLE attendance ADD COLUMN subject VARCHAR(100) NOT NULL DEFAULT 'General'");
                System.out.println("Altered attendance table to add subject column.");
            } catch (Exception e) {
                // Column probably already exists
            }

            try {
                stmt.execute("ALTER TABLE attendance ADD UNIQUE KEY unique_attendance_subject (student_id, attendance_date, subject)");
                System.out.println("Altered attendance table to add unique constraint unique_attendance_subject.");
            } catch (Exception e) {
                // Key probably already exists
            }

            try {
                stmt.execute("CREATE TABLE IF NOT EXISTS marks (" +
                        "mark_id INT AUTO_INCREMENT PRIMARY KEY," +
                        "student_id VARCHAR(20) NOT NULL," +
                        "subject VARCHAR(100) NOT NULL," +
                        "marks DECIMAL(5, 2) NOT NULL," +
                        "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE," +
                        "UNIQUE KEY unique_marks (student_id, subject)" +
                        ")");
                System.out.println("Marks table verified.");
            } catch (Exception e) {
                System.out.println("Marks table create error: " + e.getMessage());
            }

            try {
                stmt.execute("CREATE TABLE IF NOT EXISTS teachers (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "username VARCHAR(50) NOT NULL UNIQUE," +
                        "password VARCHAR(255) NOT NULL," +
                        "name VARCHAR(100) NOT NULL," +
                        "assigned_class VARCHAR(50) UNIQUE DEFAULT NULL" +
                        ")");
                System.out.println("Teachers table verified.");
            } catch (Exception e) {
                System.out.println("Teachers table create error: " + e.getMessage());
            }

            try {
                stmt.execute("CREATE TABLE IF NOT EXISTS student_fees (" +
                        "student_id VARCHAR(20) PRIMARY KEY," +
                        "total_fee DECIMAL(10, 2) NOT NULL DEFAULT 10000.00," +
                        "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE" +
                        ")");
                System.out.println("Student Fees table verified.");
            } catch (Exception e) {
                System.out.println("Student Fees table create error: " + e.getMessage());
            }

            try {
                stmt.execute("CREATE TABLE IF NOT EXISTS fee_payments (" +
                        "payment_id INT AUTO_INCREMENT PRIMARY KEY," +
                        "student_id VARCHAR(20) NOT NULL," +
                        "amount_paid DECIMAL(10, 2) NOT NULL," +
                        "payment_date DATE NOT NULL," +
                        "payment_method VARCHAR(50) NOT NULL," +
                        "remarks VARCHAR(255)," +
                        "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE" +
                        ")");
                System.out.println("Fee Payments table verified.");
            } catch (Exception e) {
                System.out.println("Fee Payments table create error: " + e.getMessage());
            }

            try {
                stmt.execute("INSERT INTO student_fees (student_id, total_fee) " +
                        "SELECT student_id, 10000.00 FROM students " +
                        "WHERE student_id NOT IN (SELECT student_id FROM student_fees)");
                System.out.println("Synced existing students with student_fees table.");
            } catch (Exception e) {
                System.out.println("Failed to sync student_fees: " + e.getMessage());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

