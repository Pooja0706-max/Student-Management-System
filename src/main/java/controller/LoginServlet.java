package controller;

import dao.AdminDAO;
import dao.TeacherDAO;
import model.Admin;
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

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private AdminDAO adminDAO;
    private TeacherDAO teacherDAO;

    public void init() {
        adminDAO   = new AdminDAO();
        teacherDAO = new TeacherDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String msg = request.getParameter("msg");
        if (msg != null) request.setAttribute("successMsg", msg);
        request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "Username and password cannot be empty.");
            request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
            return;
        }

        // Try admin first
        Admin admin = adminDAO.authenticate(username, password);
        if (admin != null) {
            HttpSession session = request.getSession();
            session.setAttribute("admin", admin);
            session.setAttribute("userRole", "ADMIN");
            AuditLogger.log("Admin", admin.getUsername(), "LOGIN", "Admin", String.valueOf(admin.getId()), null);
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        // Try teacher
        Teacher teacher = teacherDAO.authenticate(username, password);
        if (teacher != null) {
            HttpSession session = request.getSession();
            session.setAttribute("teacher", teacher);
            session.setAttribute("userRole", "TEACHER");
            // Load and cache assigned classes in session
            List<String> classes = teacher.getEffectiveClasses();
            session.setAttribute("assignedClasses", classes);
            AuditLogger.log("Teacher", teacher.getUsername(), "LOGIN", "Teacher", String.valueOf(teacher.getId()), null);
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        request.setAttribute("error", "Invalid username or password.");
        request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
    }
}
