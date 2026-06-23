package dao;

import model.FeePayment;
import model.StudentFee;
import util.DBConnection;

import java.sql.*;
import java.util.*;

public class FeeDAO {

    public boolean recordPayment(FeePayment payment) {
        String sql = "INSERT INTO fee_payments (student_id, amount_paid, payment_date, payment_method, remarks, receipt_number, recorded_by) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, payment.getStudentId());
            stmt.setDouble(2, payment.getAmountPaid());
            stmt.setDate(3, payment.getPaymentDate());
            stmt.setString(4, payment.getPaymentMethod());
            stmt.setString(5, payment.getRemarks());
            stmt.setString(6, payment.getReceiptNumber());
            stmt.setString(7, payment.getRecordedBy());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public FeePayment getPayment(int paymentId) {
        String sql = "SELECT fp.*, s.name AS student_name FROM fee_payments fp " +
                     "JOIN students s ON fp.student_id = s.student_id WHERE fp.payment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, paymentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapPayment(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<FeePayment> getPaymentHistory(String studentId) {
        List<FeePayment> history = new ArrayList<>();
        String sql = "SELECT fp.*, s.name AS student_name FROM fee_payments fp " +
                     "JOIN students s ON fp.student_id = s.student_id " +
                     "WHERE fp.student_id = ? ORDER BY fp.payment_date DESC, fp.payment_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) history.add(mapPayment(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return history;
    }

    public StudentFee getFeeSummary(String studentId) {
        String sql = "SELECT s.student_id, s.name, s.course, " +
                     "COALESCE(sf.total_fee, 10000.00) AS total_fee, " +
                     "COALESCE(SUM(fp.amount_paid), 0) AS paid_fee, " +
                     "sf.due_date, sf.academic_year " +
                     "FROM students s " +
                     "LEFT JOIN student_fees sf ON s.student_id = sf.student_id " +
                     "LEFT JOIN fee_payments fp ON s.student_id = fp.student_id " +
                     "WHERE s.student_id = ? GROUP BY s.student_id, s.name, s.course, sf.total_fee, sf.due_date, sf.academic_year";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapFeeSummary(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<StudentFee> getAllFeesSummary() {
        List<StudentFee> list = new ArrayList<>();
        String sql = "SELECT s.student_id, s.name, s.course, " +
                     "COALESCE(sf.total_fee, 10000.00) AS total_fee, " +
                     "COALESCE(SUM(fp.amount_paid), 0) AS paid_fee, " +
                     "sf.due_date, sf.academic_year " +
                     "FROM students s " +
                     "LEFT JOIN student_fees sf ON s.student_id = sf.student_id " +
                     "LEFT JOIN fee_payments fp ON s.student_id = fp.student_id " +
                     "GROUP BY s.student_id, s.name, s.course, sf.total_fee, sf.due_date, sf.academic_year " +
                     "ORDER BY s.name ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapFeeSummary(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<StudentFee> getFeesByClass(String className) {
        List<StudentFee> list = new ArrayList<>();
        String sql = "SELECT s.student_id, s.name, s.course, " +
                     "COALESCE(sf.total_fee, 10000.00) AS total_fee, " +
                     "COALESCE(SUM(fp.amount_paid), 0) AS paid_fee, " +
                     "sf.due_date, sf.academic_year " +
                     "FROM students s " +
                     "LEFT JOIN student_fees sf ON s.student_id = sf.student_id " +
                     "LEFT JOIN fee_payments fp ON s.student_id = fp.student_id " +
                     "WHERE s.course = ? " +
                     "GROUP BY s.student_id, s.name, s.course, sf.total_fee, sf.due_date, sf.academic_year " +
                     "ORDER BY s.name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) list.add(mapFeeSummary(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<StudentFee> getFeesByClasses(List<String> classes) {
        if (classes == null || classes.isEmpty()) return new ArrayList<>();
        List<StudentFee> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder("SELECT s.student_id, s.name, s.course, ")
            .append("COALESCE(sf.total_fee, 10000.00) AS total_fee, ")
            .append("COALESCE(SUM(fp.amount_paid), 0) AS paid_fee, ")
            .append("sf.due_date, sf.academic_year ")
            .append("FROM students s ")
            .append("LEFT JOIN student_fees sf ON s.student_id = sf.student_id ")
            .append("LEFT JOIN fee_payments fp ON s.student_id = fp.student_id ")
            .append("WHERE s.course IN (");
        for (int i = 0; i < classes.size(); i++) { sb.append(i > 0 ? ",?" : "?"); }
        sb.append(") GROUP BY s.student_id, s.name, s.course, sf.total_fee, sf.due_date, sf.academic_year ")
          .append("ORDER BY s.name ASC");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < classes.size(); i++) stmt.setString(i + 1, classes.get(i));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) list.add(mapFeeSummary(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int countPendingFeesByClass(String className) {
        String sql = "SELECT COUNT(*) FROM (" +
                     "SELECT s.student_id, COALESCE(sf.total_fee, 10000.00) AS total_fee, " +
                     "COALESCE(SUM(fp.amount_paid), 0) AS paid_fee " +
                     "FROM students s LEFT JOIN student_fees sf ON s.student_id = sf.student_id " +
                     "LEFT JOIN fee_payments fp ON s.student_id = fp.student_id " +
                     "WHERE s.course = ? GROUP BY s.student_id, sf.total_fee" +
                     ") AS t WHERE t.total_fee > t.paid_fee";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public boolean updateTotalFee(String studentId, double totalFee) {
        String sql = "INSERT INTO student_fees (student_id, total_fee) VALUES (?, ?) ON DUPLICATE KEY UPDATE total_fee = VALUES(total_fee)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            stmt.setDouble(2, totalFee);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateFeeDetails(String studentId, double totalFee, java.sql.Date dueDate, String academicYear) {
        String sql = "INSERT INTO student_fees (student_id, total_fee, due_date, academic_year) VALUES (?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE total_fee=VALUES(total_fee), due_date=VALUES(due_date), academic_year=VALUES(academic_year)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            stmt.setDouble(2, totalFee);
            stmt.setDate(3, dueDate);
            stmt.setString(4, academicYear);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private StudentFee mapFeeSummary(ResultSet rs) throws SQLException {
        double total = rs.getDouble("total_fee");
        double paid  = rs.getDouble("paid_fee");
        StudentFee sf = new StudentFee(
            rs.getString("student_id"),
            rs.getString("name"),
            rs.getString("course"),
            total, paid, total - paid
        );
        try { sf.setDueDate(rs.getDate("due_date")); } catch (SQLException ignored) {}
        try { sf.setAcademicYear(rs.getString("academic_year")); } catch (SQLException ignored) {}
        return sf;
    }

    private FeePayment mapPayment(ResultSet rs) throws SQLException {
        FeePayment fp = new FeePayment(
            rs.getInt("payment_id"),
            rs.getString("student_id"),
            rs.getDouble("amount_paid"),
            rs.getDate("payment_date"),
            rs.getString("payment_method"),
            rs.getString("remarks")
        );
        try { fp.setReceiptNumber(rs.getString("receipt_number")); } catch (SQLException ignored) {}
        try { fp.setRecordedBy(rs.getString("recorded_by")); } catch (SQLException ignored) {}
        try { fp.setStudentName(rs.getString("student_name")); } catch (SQLException ignored) {}
        return fp;
    }
}
