package dao;

import model.Attendance;
import util.DBConnection;

import java.sql.*;
import java.util.*;

public class AttendanceDAO {

    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance a = new Attendance(
            rs.getInt("attendance_id"),
            rs.getString("student_id"),
            rs.getDate("attendance_date"),
            rs.getString("subject"),
            rs.getString("status")
        );
        try { a.setStudentName(rs.getString("student_name")); } catch (SQLException ignored) {}
        try { a.setMarkedBy(rs.getString("marked_by")); } catch (SQLException ignored) {}
        return a;
    }

    public boolean addAttendance(Attendance attendance) {
        String sql = "INSERT INTO attendance (student_id, attendance_date, subject, status, marked_by) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, attendance.getStudentId());
            stmt.setDate(2, attendance.getAttendanceDate());
            stmt.setString(3, attendance.getSubject());
            stmt.setString(4, attendance.getStatus());
            stmt.setString(5, attendance.getMarkedBy());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean upsertAttendance(Attendance attendance) {
        String sql = "INSERT INTO attendance (student_id, attendance_date, subject, status, marked_by) VALUES (?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE status = VALUES(status), marked_by = VALUES(marked_by)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, attendance.getStudentId());
            stmt.setDate(2, attendance.getAttendanceDate());
            stmt.setString(3, attendance.getSubject());
            stmt.setString(4, attendance.getStatus());
            stmt.setString(5, attendance.getMarkedBy());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateAttendance(Attendance attendance) {
        String sql = "UPDATE attendance SET status = ? WHERE attendance_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, attendance.getStatus());
            stmt.setInt(2, attendance.getAttendanceId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteAttendance(int attendanceId) {
        String sql = "DELETE FROM attendance WHERE attendance_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, attendanceId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public Attendance getAttendance(int attendanceId) {
        String sql = "SELECT a.*, s.name AS student_name FROM attendance a " +
                     "JOIN students s ON a.student_id = s.student_id WHERE a.attendance_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, attendanceId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Attendance> getAllAttendance() {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.*, s.name AS student_name FROM attendance a " +
                     "JOIN students s ON a.student_id = s.student_id " +
                     "ORDER BY a.attendance_date DESC, a.subject ASC, s.name ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Attendance> getAttendanceByClass(String className) {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.*, s.name AS student_name FROM attendance a " +
                     "JOIN students s ON a.student_id = s.student_id " +
                     "WHERE s.course = ? ORDER BY a.attendance_date DESC, s.name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Attendance> getAttendanceByStudent(String studentId) {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.*, s.name AS student_name FROM attendance a " +
                     "JOIN students s ON a.student_id = s.student_id " +
                     "WHERE a.student_id = ? ORDER BY a.attendance_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Attendance> getMonthlyAttendance(String className, int year, int month) {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.*, s.name AS student_name FROM attendance a " +
                     "JOIN students s ON a.student_id = s.student_id " +
                     "WHERE s.course = ? AND YEAR(a.attendance_date) = ? AND MONTH(a.attendance_date) = ? " +
                     "ORDER BY s.name ASC, a.attendance_date ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            stmt.setInt(2, year);
            stmt.setInt(3, month);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Returns attendance percentage (Present days / Total days) per student for a class */
    public Map<String, Double> getAttendancePercentageByClass(String className) {
        Map<String, Double> percentMap = new LinkedHashMap<>();
        String sql = "SELECT a.student_id, s.name, " +
                     "SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) AS present_days, " +
                     "COUNT(*) AS total_days " +
                     "FROM attendance a JOIN students s ON a.student_id = s.student_id " +
                     "WHERE s.course = ? GROUP BY a.student_id, s.name ORDER BY s.name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int present = rs.getInt("present_days");
                int total   = rs.getInt("total_days");
                double pct  = total > 0 ? (present * 100.0 / total) : 0;
                percentMap.put(rs.getString("student_id"), pct);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return percentMap;
    }

    /** Returns attendance percentage for a single student */
    public double getAttendancePercentage(String studentId) {
        String sql = "SELECT SUM(CASE WHEN status='Present' THEN 1 ELSE 0 END) AS present_days, COUNT(*) AS total_days " +
                     "FROM attendance WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int present = rs.getInt("present_days");
                int total   = rs.getInt("total_days");
                return total > 0 ? (present * 100.0 / total) : 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    /** Today's attendance summary for a class: {"present":X,"absent":Y,"leave":Z,"total":N} */
    public Map<String, Integer> getTodaySummary(String className) {
        Map<String, Integer> summary = new HashMap<>();
        summary.put("present", 0); summary.put("absent", 0); summary.put("leave", 0); summary.put("total", 0);
        String sql = "SELECT a.status, COUNT(*) AS cnt FROM attendance a " +
                     "JOIN students s ON a.student_id = s.student_id " +
                     "WHERE s.course = ? AND a.attendance_date = CURDATE() GROUP BY a.status";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            ResultSet rs = stmt.executeQuery();
            int total = 0;
            while (rs.next()) {
                String status = rs.getString("status").toLowerCase();
                int cnt = rs.getInt("cnt");
                summary.put(status, cnt);
                total += cnt;
            }
            summary.put("total", total);
        } catch (SQLException e) { e.printStackTrace(); }
        return summary;
    }

    public int getTotalAttendanceRecords() {
        String sql = "SELECT COUNT(*) FROM attendance";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int getTotalAttendanceRecordsByClass(String className) {
        String sql = "SELECT COUNT(*) FROM attendance a JOIN students s ON a.student_id = s.student_id WHERE s.course = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
