package dao;

import model.Mark;
import util.DBConnection;

import java.sql.*;
import java.util.*;

public class MarkDAO {

    private Mark mapRow(ResultSet rs) throws SQLException {
        Mark m = new Mark(
            rs.getInt("mark_id"),
            rs.getString("student_id"),
            rs.getString("subject"),
            rs.getDouble("marks")
        );
        try { m.setExamType(rs.getString("exam_type")); } catch (SQLException ignored) {}
        try { m.setMaxMarks(rs.getDouble("max_marks")); } catch (SQLException ignored) {}
        try { m.setExamDate(rs.getDate("exam_date")); } catch (SQLException ignored) {}
        try {
            int eid = rs.getInt("exam_id");
            if (!rs.wasNull()) m.setExamId(eid);
        } catch (SQLException ignored) {}
        try { m.setStudentName(rs.getString("student_name")); } catch (SQLException ignored) {}
        return m;
    }

    public boolean addMark(Mark mark) {
        String sql = "INSERT INTO marks (student_id, exam_id, subject, exam_type, max_marks, marks, exam_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, mark.getStudentId());
            if (mark.getExamId() != null) stmt.setInt(2, mark.getExamId()); else stmt.setNull(2, Types.INTEGER);
            stmt.setString(3, mark.getSubject());
            stmt.setString(4, mark.getExamType() != null ? mark.getExamType() : "Unit Test");
            stmt.setDouble(5, mark.getMaxMarks() > 0 ? mark.getMaxMarks() : 100.0);
            stmt.setDouble(6, mark.getMarks());
            stmt.setDate(7, mark.getExamDate());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateMark(Mark mark) {
        String sql = "UPDATE marks SET subject=?, exam_type=?, max_marks=?, marks=?, exam_date=? WHERE mark_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, mark.getSubject());
            stmt.setString(2, mark.getExamType() != null ? mark.getExamType() : "Unit Test");
            stmt.setDouble(3, mark.getMaxMarks() > 0 ? mark.getMaxMarks() : 100.0);
            stmt.setDouble(4, mark.getMarks());
            stmt.setDate(5, mark.getExamDate());
            stmt.setInt(6, mark.getMarkId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteMark(int markId) {
        String sql = "DELETE FROM marks WHERE mark_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, markId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public Mark getMark(int markId) {
        String sql = "SELECT m.*, s.name AS student_name FROM marks m " +
                     "JOIN students s ON m.student_id = s.student_id WHERE m.mark_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, markId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Mark> getAllMarks() {
        List<Mark> list = new ArrayList<>();
        String sql = "SELECT m.*, s.name AS student_name FROM marks m " +
                     "JOIN students s ON m.student_id = s.student_id " +
                     "ORDER BY s.name ASC, m.exam_type ASC, m.subject ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Mark> getMarksByStudent(String studentId) {
        List<Mark> list = new ArrayList<>();
        String sql = "SELECT m.*, s.name AS student_name FROM marks m " +
                     "JOIN students s ON m.student_id = s.student_id " +
                     "WHERE m.student_id = ? ORDER BY m.exam_type ASC, m.subject ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Mark> getMarksByClass(String className) {
        List<Mark> list = new ArrayList<>();
        String sql = "SELECT m.*, s.name AS student_name FROM marks m " +
                     "JOIN students s ON m.student_id = s.student_id " +
                     "WHERE s.course = ? ORDER BY s.name ASC, m.exam_type ASC, m.subject ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Mark> getMarksByClasses(List<String> classes) {
        if (classes == null || classes.isEmpty()) return new ArrayList<>();
        List<Mark> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder("SELECT m.*, s.name AS student_name FROM marks m ")
            .append("JOIN students s ON m.student_id = s.student_id ")
            .append("WHERE s.course IN (");
        for (int i = 0; i < classes.size(); i++) { sb.append(i > 0 ? ",?" : "?"); }
        sb.append(") ORDER BY s.course ASC, s.name ASC, m.exam_type ASC, m.subject ASC");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < classes.size(); i++) stmt.setString(i + 1, classes.get(i));
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Mark> getMarksByClassAndExamType(String className, String examType) {
        List<Mark> list = new ArrayList<>();
        String sql = "SELECT m.*, s.name AS student_name FROM marks m " +
                     "JOIN students s ON m.student_id = s.student_id " +
                     "WHERE s.course = ? AND m.exam_type = ? ORDER BY s.name ASC, m.subject ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            stmt.setString(2, examType);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Report card data: grouped by exam_type, then subject */
    public Map<String, List<Mark>> getReportCardData(String studentId) {
        Map<String, List<Mark>> data = new LinkedHashMap<>();
        List<Mark> marks = getMarksByStudent(studentId);
        for (Mark m : marks) {
            data.computeIfAbsent(m.getExamType() != null ? m.getExamType() : "General", k -> new ArrayList<>()).add(m);
        }
        return data;
    }

    public double getAverageMarks() {
        String sql = "SELECT AVG(marks) FROM marks";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public double getAverageMarksByClass(String className) {
        String sql = "SELECT AVG(m.marks) FROM marks m JOIN students s ON m.student_id = s.student_id WHERE s.course = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) return rs.getDouble(1); }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public String getTopPerformingStudent() {
        String sql = "SELECT m.student_id, s.name, AVG(m.marks) AS avg FROM marks m " +
                     "JOIN students s ON m.student_id = s.student_id GROUP BY m.student_id, s.name ORDER BY avg DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getString("name");
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public String getTopPerformingStudentByClass(String className) {
        String sql = "SELECT m.student_id, s.name, AVG(m.marks) AS avg FROM marks m " +
                     "JOIN students s ON m.student_id = s.student_id WHERE s.course = ? " +
                     "GROUP BY m.student_id, s.name ORDER BY avg DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) return rs.getString("name"); }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public String calculateGrade(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        return "F";
    }
}
