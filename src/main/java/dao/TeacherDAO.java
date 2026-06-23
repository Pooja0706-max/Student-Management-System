package dao;

import model.Teacher;
import util.DBConnection;
import util.PasswordHash;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeacherDAO {

    private Teacher mapRow(ResultSet rs) throws SQLException {
        Teacher t = new Teacher(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("password"),
            rs.getString("name"),
            rs.getString("assigned_class")
        );
        try { t.setEmail(rs.getString("email")); } catch (SQLException ignored) {}
        try { t.setPhone(rs.getString("phone")); } catch (SQLException ignored) {}
        try { t.setSubject(rs.getString("subject")); } catch (SQLException ignored) {}
        try { t.setQualification(rs.getString("qualification")); } catch (SQLException ignored) {}
        try { t.setProfilePhoto(rs.getString("profile_photo")); } catch (SQLException ignored) {}
        return t;
    }

    public Teacher authenticate(String username, String password) {
        String hashedPassword = PasswordHash.hashPassword(password);
        String sql = "SELECT * FROM teachers WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, hashedPassword);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Teacher t = mapRow(rs);
                    t.setAssignedClasses(getAssignedClasses(t.getId()));
                    return t;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean addTeacher(Teacher teacher) {
        String hashedPassword = PasswordHash.hashPassword(teacher.getPassword());
        String sql = "INSERT INTO teachers (username, password, name, email, phone, subject, qualification, profile_photo, assigned_class) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, teacher.getUsername());
            stmt.setString(2, hashedPassword);
            stmt.setString(3, teacher.getName());
            stmt.setString(4, teacher.getEmail());
            stmt.setString(5, teacher.getPhone());
            stmt.setString(6, teacher.getSubject());
            stmt.setString(7, teacher.getQualification());
            stmt.setString(8, teacher.getProfilePhoto());
            stmt.setString(9, teacher.getAssignedClass());
            int rows = stmt.executeUpdate();
            if (rows > 0 && teacher.getAssignedClass() != null && !teacher.getAssignedClass().isEmpty()) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) {
                    int newId = keys.getInt(1);
                    assignClassToTeacher(newId, teacher.getAssignedClass());
                }
            }
            return rows > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Teacher> getAllTeachers() {
        List<Teacher> list = new ArrayList<>();
        String sql = "SELECT * FROM teachers ORDER BY name ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Teacher t = mapRow(rs);
                t.setAssignedClasses(getAssignedClasses(t.getId()));
                list.add(t);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Teacher getTeacher(int id) {
        String sql = "SELECT * FROM teachers WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Teacher t = mapRow(rs);
                    t.setAssignedClasses(getAssignedClasses(id));
                    return t;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean updateTeacher(Teacher teacher, boolean updatePassword) {
        String sql = updatePassword
            ? "UPDATE teachers SET username=?, password=?, name=?, email=?, phone=?, subject=?, qualification=?, profile_photo=?, assigned_class=? WHERE id=?"
            : "UPDATE teachers SET username=?, name=?, email=?, phone=?, subject=?, qualification=?, profile_photo=?, assigned_class=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            int idx = 1;
            stmt.setString(idx++, teacher.getUsername());
            if (updatePassword) stmt.setString(idx++, PasswordHash.hashPassword(teacher.getPassword()));
            stmt.setString(idx++, teacher.getName());
            stmt.setString(idx++, teacher.getEmail());
            stmt.setString(idx++, teacher.getPhone());
            stmt.setString(idx++, teacher.getSubject());
            stmt.setString(idx++, teacher.getQualification());
            stmt.setString(idx++, teacher.getProfilePhoto());
            stmt.setString(idx++, teacher.getAssignedClass());
            stmt.setInt(idx, teacher.getId());
            boolean result = stmt.executeUpdate() > 0;
            // Sync primary class to mapping table
            if (result && teacher.getAssignedClass() != null && !teacher.getAssignedClass().isEmpty()) {
                assignClassToTeacher(teacher.getId(), teacher.getAssignedClass());
            }
            return result;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteTeacher(int id) {
        String sql = "DELETE FROM teachers WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<String> getAssignedClasses(int teacherId) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT class_name FROM teacher_class_mapping WHERE teacher_id = ? ORDER BY class_name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teacherId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) list.add(rs.getString("class_name"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean assignClassToTeacher(int teacherId, String className) {
        String sql = "INSERT IGNORE INTO teacher_class_mapping (teacher_id, class_name) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teacherId);
            stmt.setString(2, className);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean removeClassFromTeacher(int teacherId, String className) {
        String sql = "DELETE FROM teacher_class_mapping WHERE teacher_id = ? AND class_name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teacherId);
            stmt.setString(2, className);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean setAssignedClasses(int teacherId, List<String> classes) {
        String deleteSql = "DELETE FROM teacher_class_mapping WHERE teacher_id = ?";
        String insertSql = "INSERT IGNORE INTO teacher_class_mapping (teacher_id, class_name) VALUES (?, ?)";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement del = conn.prepareStatement(deleteSql)) {
                del.setInt(1, teacherId);
                del.executeUpdate();
            }
            try (PreparedStatement ins = conn.prepareStatement(insertSql)) {
                for (String cls : classes) {
                    ins.setInt(1, teacherId);
                    ins.setString(2, cls);
                    ins.addBatch();
                }
                ins.executeBatch();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ignored) {}
            e.printStackTrace(); return false;
        } finally {
            if (conn != null) try { conn.close(); } catch (SQLException ignored) {}
        }
    }
}
