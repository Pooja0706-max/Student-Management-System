package dao;

import model.Student;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student(
            rs.getString("student_id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("course"),
            rs.getString("gender"),
            rs.getDate("dob"),
            rs.getString("address")
        );
        s.setCreatedAt(rs.getTimestamp("created_at"));
        try { s.setRollNumber(rs.getString("roll_number")); } catch (SQLException ignored) {}
        try { s.setParentName(rs.getString("parent_name")); } catch (SQLException ignored) {}
        try { s.setContactNumber(rs.getString("contact_number")); } catch (SQLException ignored) {}
        try { s.setAdmissionDate(rs.getDate("admission_date")); } catch (SQLException ignored) {}
        try { s.setProfilePhoto(rs.getString("profile_photo")); } catch (SQLException ignored) {}
        try { s.setAcademicStatus(rs.getString("academic_status")); } catch (SQLException ignored) {}
        return s;
    }

    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students (student_id, name, email, phone, course, roll_number, gender, dob, address, parent_name, contact_number, admission_date, profile_photo, academic_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlFee = "INSERT INTO student_fees (student_id, total_fee) VALUES (?, 10000.00)";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 PreparedStatement stmtFee = conn.prepareStatement(sqlFee)) {
                stmt.setString(1, student.getStudentId());
                stmt.setString(2, student.getName());
                stmt.setString(3, student.getEmail());
                stmt.setString(4, student.getPhone());
                stmt.setString(5, student.getCourse());
                stmt.setString(6, student.getRollNumber());
                stmt.setString(7, student.getGender());
                stmt.setDate(8, student.getDob());
                stmt.setString(9, student.getAddress());
                stmt.setString(10, student.getParentName());
                stmt.setString(11, student.getContactNumber());
                stmt.setDate(12, student.getAdmissionDate());
                stmt.setString(13, student.getProfilePhoto());
                stmt.setString(14, student.getAcademicStatus() != null ? student.getAcademicStatus() : "Active");
                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    stmtFee.setString(1, student.getStudentId());
                    stmtFee.executeUpdate();
                }
                conn.commit();
                return rows > 0;
            } catch (SQLException e) {
                if (conn != null) conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) try { conn.close(); } catch (SQLException ignored) {}
        }
    }

    public Student getStudent(String studentId) {
        String sql = "SELECT * FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY name ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Student> searchStudents(String query) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE name LIKE ? OR student_id LIKE ? OR email LIKE ? ORDER BY name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String param = "%" + query + "%";
            stmt.setString(1, param); stmt.setString(2, param); stmt.setString(3, param);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Student> getStudentsByClass(String className) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE course = ? ORDER BY roll_number ASC, name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Student> getStudentsByClasses(List<String> classes) {
        if (classes == null || classes.isEmpty()) return new ArrayList<>();
        List<Student> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder("SELECT * FROM students WHERE course IN (");
        for (int i = 0; i < classes.size(); i++) { sb.append(i > 0 ? ",?" : "?"); }
        sb.append(") ORDER BY course ASC, roll_number ASC, name ASC");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < classes.size(); i++) stmt.setString(i + 1, classes.get(i));
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Student> searchStudentsByClass(String query, String className) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE course = ? AND (name LIKE ? OR student_id LIKE ? OR email LIKE ?) ORDER BY name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String param = "%" + query + "%";
            stmt.setString(1, className); stmt.setString(2, param); stmt.setString(3, param); stmt.setString(4, param);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean updateStudent(Student student) {
        String sql = "UPDATE students SET name=?, email=?, phone=?, course=?, roll_number=?, gender=?, dob=?, address=?, parent_name=?, contact_number=?, admission_date=?, profile_photo=?, academic_status=? WHERE student_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, student.getName());
            stmt.setString(2, student.getEmail());
            stmt.setString(3, student.getPhone());
            stmt.setString(4, student.getCourse());
            stmt.setString(5, student.getRollNumber());
            stmt.setString(6, student.getGender());
            stmt.setDate(7, student.getDob());
            stmt.setString(8, student.getAddress());
            stmt.setString(9, student.getParentName());
            stmt.setString(10, student.getContactNumber());
            stmt.setDate(11, student.getAdmissionDate());
            stmt.setString(12, student.getProfilePhoto());
            stmt.setString(13, student.getAcademicStatus() != null ? student.getAcademicStatus() : "Active");
            stmt.setString(14, student.getStudentId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteStudent(String studentId) {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public int getTotalStudents() {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int getTotalStudentsByClass(String className) {
        String sql = "SELECT COUNT(*) FROM students WHERE course = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int getTotalStudentsByClasses(List<String> classes) {
        if (classes == null || classes.isEmpty()) return 0;
        StringBuilder sb = new StringBuilder("SELECT COUNT(*) FROM students WHERE course IN (");
        for (int i = 0; i < classes.size(); i++) { sb.append(i > 0 ? ",?" : "?"); }
        sb.append(")");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < classes.size(); i++) stmt.setString(i + 1, classes.get(i));
            try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public List<String> getDistinctClasses() {
        List<String> list = new ArrayList<>();
        // Always include standard classes 1st to 12th
        list.add("1st Class");
        list.add("2nd Class");
        list.add("3rd Class");
        list.add("4th Class");
        list.add("5th Class");
        list.add("6th Class");
        list.add("7th Class");
        list.add("8th Class");
        list.add("9th Class");
        list.add("10th Class");
        list.add("11th Class");
        list.add("12th Class");
        
        String sql = "SELECT DISTINCT course FROM students ORDER BY course ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String course = rs.getString("course");
                if (course != null && !course.trim().isEmpty() && !list.contains(course)) {
                    list.add(course);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
