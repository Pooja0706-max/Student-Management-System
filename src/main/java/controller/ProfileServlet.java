package controller;

import dao.TeacherDAO;
import model.Admin;
import model.Teacher;
import util.FileUploadUtil;
import util.AuditLogger;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(urlPatterns = {"/profile", "/profile/upload-photo", "/profile/change-password"})
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,     // 1 MB
    maxFileSize       = 1024 * 1024 * 5, // 5 MB
    maxRequestSize    = 1024 * 1024 * 10 // 10 MB
)
public class ProfileServlet extends HttpServlet {
    private TeacherDAO teacherDAO;

    public void init() {
        teacherDAO = new TeacherDAO();
    }

    // -------------------------------------------------------------------------
    // GET /profile  – show profile page
    // -------------------------------------------------------------------------
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Admin admin = (Admin) session.getAttribute("admin");
        if (admin != null) {
            request.setAttribute("adminProfile", admin);
        } else {
            Teacher teacher = (Teacher) session.getAttribute("teacher");
            if (teacher != null) {
                // Refresh from DB so we always show up-to-date info
                Teacher refreshed = teacherDAO.getTeacher(teacher.getId());
                Teacher profile = (refreshed != null) ? refreshed : teacher;
                session.setAttribute("teacher", profile);
                request.setAttribute("teacherProfile", profile);
            }
        }

        // Pass any flash messages set during POST redirects
        String msg = (String) session.getAttribute("pwdSuccess");
        if (msg != null) { request.setAttribute("pwdSuccess", msg); session.removeAttribute("pwdSuccess"); }
        String err = (String) session.getAttribute("pwdError");
        if (err != null) { request.setAttribute("pwdError", err); session.removeAttribute("pwdError"); }

        request.getRequestDispatcher("/jsp/profile.jsp").forward(request, response);
    }

    // -------------------------------------------------------------------------
    // POST – routes by servlet path
    // -------------------------------------------------------------------------
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null) { response.sendRedirect(request.getContextPath() + "/login"); return; }

        String path = request.getServletPath();

        if ("/profile/upload-photo".equals(path)) {
            handlePhotoUpload(request, response, session);
        } else if ("/profile/change-password".equals(path)) {
            handlePasswordChange(request, response, session);
        } else {
            // Legacy: generic profile update (kept for backward compat)
            handleProfileUpdate(request, response, session);
        }
    }

    // -------------------------------------------------------------------------
    // Photo upload handler
    // -------------------------------------------------------------------------
    private void handlePhotoUpload(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws IOException {

        Teacher teacher = (Teacher) session.getAttribute("teacher");
        if (teacher == null) { response.sendRedirect(request.getContextPath() + "/profile"); return; }

        try {
            String newPhoto = FileUploadUtil.saveFile(request, "profilePhoto", "teacher_");
            if (newPhoto != null) {
                String old = teacher.getProfilePhoto();
                if (old != null) FileUploadUtil.deleteOldFile(request, old);
                teacher.setProfilePhoto(newPhoto);
                teacherDAO.updateTeacher(teacher, false);
                session.setAttribute("teacher", teacher);
                AuditLogger.log(request, "UPDATE", "Teacher", String.valueOf(teacher.getId()), "Profile photo updated");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/profile");
    }

    // -------------------------------------------------------------------------
    // Password change handler
    // -------------------------------------------------------------------------
    private void handlePasswordChange(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws IOException {

        Teacher teacher = (Teacher) session.getAttribute("teacher");
        if (teacher == null) { response.sendRedirect(request.getContextPath() + "/profile"); return; }

        String currentPassword = request.getParameter("currentPassword");
        String newPassword     = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        // Verify current password
        Teacher fromDB = teacherDAO.getTeacher(teacher.getId());
        if (fromDB == null || !fromDB.getPassword().equals(currentPassword)) {
            session.setAttribute("pwdError", "Current password is incorrect.");
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }

        if (newPassword == null || newPassword.length() < 6) {
            session.setAttribute("pwdError", "New password must be at least 6 characters.");
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            session.setAttribute("pwdError", "New passwords do not match.");
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }

        teacher.setPassword(newPassword);
        teacherDAO.updateTeacher(teacher, true);
        session.setAttribute("teacher", teacher);
        session.setAttribute("pwdSuccess", "Password changed successfully.");
        AuditLogger.log(request, "UPDATE", "Teacher", String.valueOf(teacher.getId()), "Password changed");
        response.sendRedirect(request.getContextPath() + "/profile");
    }

    // -------------------------------------------------------------------------
    // Generic profile update (legacy endpoint)
    // -------------------------------------------------------------------------
    private void handleProfileUpdate(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws IOException {

        Teacher teacher = (Teacher) session.getAttribute("teacher");
        if (teacher == null) { response.sendRedirect(request.getContextPath() + "/profile"); return; }

        teacher.setEmail(request.getParameter("email"));
        teacher.setPhone(request.getParameter("phone"));
        teacher.setSubject(request.getParameter("subject"));
        teacher.setQualification(request.getParameter("qualification"));

        String password = request.getParameter("password");
        boolean updatePwd = password != null && !password.trim().isEmpty();
        if (updatePwd) teacher.setPassword(password);

        try {
            String newPhoto = FileUploadUtil.saveFile(request, "profilePhoto", "teacher_");
            if (newPhoto != null) {
                String old = teacher.getProfilePhoto();
                if (old != null) FileUploadUtil.deleteOldFile(request, old);
                teacher.setProfilePhoto(newPhoto);
            }
        } catch (Exception e) { e.printStackTrace(); }

        teacherDAO.updateTeacher(teacher, updatePwd);
        session.setAttribute("teacher", teacher);
        AuditLogger.log(request, "UPDATE", "Teacher", String.valueOf(teacher.getId()), "Profile updated");
        response.sendRedirect(request.getContextPath() + "/profile");
    }
}
