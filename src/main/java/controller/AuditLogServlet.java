package controller;

import dao.AuditLogDAO;
import model.AuditLog;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/audit-log")
public class AuditLogServlet extends HttpServlet {
    private AuditLogDAO auditLogDAO;

    public void init() {
        auditLogDAO = new AuditLogDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        boolean isAdmin = session != null && session.getAttribute("admin") != null;
        if (!isAdmin) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        List<AuditLog> logs = auditLogDAO.getAllLogs();
        request.setAttribute("listLogs", logs);
        request.getRequestDispatcher("/jsp/audit-log.jsp").forward(request, response);
    }
}
