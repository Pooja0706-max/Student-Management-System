package util;

import dao.AuditLogDAO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import model.Admin;
import model.Teacher;

public class AuditLogger {

    private static final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public static void log(HttpServletRequest request, String action, String entity, String entityId) {
        log(request, action, entity, entityId, null);
    }

    public static void log(HttpServletRequest request, String action, String entity, String entityId, String details) {
        HttpSession session = request.getSession(false);
        String userType = "Unknown";
        String username = "Unknown";
        if (session != null) {
            Admin admin = (Admin) session.getAttribute("admin");
            Teacher teacher = (Teacher) session.getAttribute("teacher");
            if (admin != null) {
                userType = "Admin";
                username = admin.getUsername();
            } else if (teacher != null) {
                userType = "Teacher";
                username = teacher.getUsername();
            }
        }
        auditLogDAO.log(userType, username, action, entity, entityId, details);
    }

    public static void log(String userType, String username, String action, String entity, String entityId, String details) {
        auditLogDAO.log(userType, username, action, entity, entityId, details);
    }
}
