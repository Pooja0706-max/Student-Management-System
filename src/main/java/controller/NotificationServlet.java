package controller;

import dao.NotificationDAO;
import model.Admin;
import model.Notification;
import model.Teacher;
import util.AuditLogger;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"/notifications", "/notifications/add", "/notifications/insert", "/notifications/deactivate", "/notifications/delete"})
public class NotificationServlet extends HttpServlet {
    private NotificationDAO notificationDAO;

    public void init() {
        notificationDAO = new NotificationDAO();
    }

    private boolean isAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("admin") != null;
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && (session.getAttribute("admin") != null || session.getAttribute("teacher") != null);
        if (!loggedIn) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getServletPath();

        switch (action) {
            case "/notifications/add":
                if (!isAdmin(request)) {
                    response.sendRedirect(request.getContextPath() + "/notifications");
                    return;
                }
                List<Notification> allList = notificationDAO.getAll();
                request.setAttribute("listNotifications", allList);
                request.setAttribute("showForm", true);
                request.getRequestDispatcher("/jsp/notifications.jsp").forward(request, response);
                break;
            case "/notifications/deactivate":
                if (!isAdmin(request)) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int id = Integer.parseInt(request.getParameter("id"));
                notificationDAO.deactivate(id);
                AuditLogger.log(request, "DEACTIVATE", "Notification", String.valueOf(id));
                response.sendRedirect(request.getContextPath() + "/notifications");
                break;
            case "/notifications/delete":
                if (!isAdmin(request)) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int delId = Integer.parseInt(request.getParameter("id"));
                notificationDAO.delete(delId);
                AuditLogger.log(request, "DELETE", "Notification", String.valueOf(delId));
                response.sendRedirect(request.getContextPath() + "/notifications");
                break;
            default:
                List<Notification> list;
                if (isAdmin(request)) {
                    list = notificationDAO.getAll();
                } else {
                    list = notificationDAO.getAllActive();
                }
                request.setAttribute("listNotifications", list);
                request.getRequestDispatcher("/jsp/notifications.jsp").forward(request, response);
                break;
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!isAdmin(request)) {
            response.sendRedirect(request.getContextPath() + "/notifications");
            return;
        }

        String action = request.getServletPath();

        if ("/notifications/insert".equals(action)) {
            Notification n = new Notification();
            n.setTitle(request.getParameter("title"));
            n.setMessage(request.getParameter("message"));
            
            String username = "Admin";
            HttpSession session = request.getSession(false);
            if (session != null) {
                Admin admin = (Admin) session.getAttribute("admin");
                if (admin != null) username = admin.getUsername();
            }
            n.setCreatedBy(username);

            notificationDAO.addNotification(n);
            AuditLogger.log(request, "ADD", "Notification", n.getTitle());
            response.sendRedirect(request.getContextPath() + "/notifications");
        }
    }
}
