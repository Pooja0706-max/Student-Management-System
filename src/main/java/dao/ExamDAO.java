package dao;

import model.Exam;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExamDAO {

    private Exam mapRow(ResultSet rs) throws SQLException {
        Exam e = new Exam();
        e.setExamId(rs.getInt("exam_id"));
        e.setExamName(rs.getString("exam_name"));
        e.setExamType(rs.getString("exam_type"));
        e.setClassName(rs.getString("class_name"));
        e.setExamDate(rs.getDate("exam_date"));
        e.setMaxMarks(rs.getDouble("max_marks"));
        e.setCreatedBy(rs.getString("created_by"));
        e.setCreatedAt(rs.getTimestamp("created_at"));
        return e;
    }

    public boolean createExam(Exam exam) {
        String sql = "INSERT INTO exams (exam_name, exam_type, class_name, exam_date, max_marks, created_by) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, exam.getExamName());
            stmt.setString(2, exam.getExamType());
            stmt.setString(3, exam.getClassName());
            stmt.setDate(4, exam.getExamDate());
            stmt.setDouble(5, exam.getMaxMarks() > 0 ? exam.getMaxMarks() : 100.0);
            stmt.setString(6, exam.getCreatedBy());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public Exam getExam(int examId) {
        String sql = "SELECT * FROM exams WHERE exam_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, examId);
            try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) return mapRow(rs); }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Exam> getAllExams() {
        List<Exam> list = new ArrayList<>();
        String sql = "SELECT * FROM exams ORDER BY exam_date DESC, exam_name ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Exam> getExamsByClass(String className) {
        List<Exam> list = new ArrayList<>();
        String sql = "SELECT * FROM exams WHERE class_name = ? ORDER BY exam_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            try (ResultSet rs = stmt.executeQuery()) { while (rs.next()) list.add(mapRow(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Exam> getExamsByClasses(List<String> classes) {
        if (classes == null || classes.isEmpty()) return new ArrayList<>();
        List<Exam> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder("SELECT * FROM exams WHERE class_name IN (");
        for (int i = 0; i < classes.size(); i++) sb.append(i > 0 ? ",?" : "?");
        sb.append(") ORDER BY exam_date DESC");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < classes.size(); i++) stmt.setString(i + 1, classes.get(i));
            try (ResultSet rs = stmt.executeQuery()) { while (rs.next()) list.add(mapRow(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean updateExam(Exam exam) {
        String sql = "UPDATE exams SET exam_name=?, exam_type=?, class_name=?, exam_date=?, max_marks=? WHERE exam_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, exam.getExamName());
            stmt.setString(2, exam.getExamType());
            stmt.setString(3, exam.getClassName());
            stmt.setDate(4, exam.getExamDate());
            stmt.setDouble(5, exam.getMaxMarks());
            stmt.setInt(6, exam.getExamId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteExam(int examId) {
        String sql = "DELETE FROM exams WHERE exam_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, examId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
