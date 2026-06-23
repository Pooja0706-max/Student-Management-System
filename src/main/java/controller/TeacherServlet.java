package controller;

import dao.TeacherDAO;
import dao.StudentDAO;
import model.Admin;
import model.Teacher;
import util.AuditLogger;
import util.FileUploadUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@MultipartConfig(maxFileSize = 5 * 1024 * 1024)
@WebServlet(urlPatterns = {"/teachers", "/teachers/add", "/teachers/insert",
                           "/teachers/edit", "/teachers/update", "/teachers/delete",
                           "/teachers/assign-class"})
public class TeacherServlet extends HttpServlet {
    private TeacherDAO teacherDAO;
    private StudentDAO studentDAO;

    public void init() {
        teacherDAO = new TeacherDAO();
        studentDAO = new StudentDAO();
    }

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s != null && s.getAttribute("admin") != null;
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request)) { response.sendRedirect(request.getContextPath() + "/dashboard"); return; }
        String action = request.getServletPath();

        switch (action) {
            case "/teachers/add":
                request.setAttribute("allClasses", studentDAO.getDistinctClasses());
                request.getRequestDispatcher("/jsp/teacher-form.jsp").forward(request, response);
                break;
            case "/teachers/edit":
                int eid = Integer.parseInt(request.getParameter("id"));
                Teacher et = teacherDAO.getTeacher(eid);
                request.setAttribute("teacher", et);
                request.setAttribute("allClasses", studentDAO.getDistinctClasses());
                request.getRequestDispatcher("/jsp/teacher-form.jsp").forward(request, response);
                break;
            case "/teachers/delete":
                int did = Integer.parseInt(request.getParameter("id"));
                teacherDAO.deleteTeacher(did);
                AuditLogger.log(request, "DELETE", "Teacher", String.valueOf(did));
                response.sendRedirect(request.getContextPath() + "/teachers");
                break;
            case "/teachers/assign-class":
                int tid = Integer.parseInt(request.getParameter("id"));
                Teacher at = teacherDAO.getTeacher(tid);
                request.setAttribute("teacher", at);
                request.setAttribute("allClasses", studentDAO.getDistinctClasses());
                request.getRequestDispatcher("/jsp/teacher-form.jsp").forward(request, response);
                break;
            default:
                List<Teacher> list = teacherDAO.getAllTeachers();
                request.setAttribute("listTeachers", list);
                request.getRequestDispatcher("/jsp/teachers.jsp").forward(request, response);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request)) { response.sendRedirect(request.getContextPath() + "/dashboard"); return; }
        String action = request.getServletPath();

        if ("/teachers/insert".equals(action)) {
            String photoPath = null;
            try { photoPath = FileUploadUtil.saveFile(request, "profilePhoto", "teacher_"); } catch (Exception ignored) {}

            Teacher t = buildTeacher(request, photoPath);
            teacherDAO.addTeacher(t);
            // Handle multiple class assignment
            String[] classes = request.getParameterValues("assignedClasses");
            if (classes != null && classes.length > 0) {
                // get newly created teacher by username
                List<Teacher> all = teacherDAO.getAllTeachers();
                for (Teacher existing : all) {
                    if (existing.getUsername().equals(t.getUsername())) {
                        teacherDAO.setAssignedClasses(existing.getId(), Arrays.asList(classes));
                        break;
                    }
                }
            }
            AuditLogger.log(request, "ADD", "Teacher", t.getUsername());
            response.sendRedirect(request.getContextPath() + "/teachers");

        } else if ("/teachers/update".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Teacher existing = teacherDAO.getTeacher(id);
            String photoPath = existing != null ? existing.getProfilePhoto() : null;
            try {
                String newPhoto = FileUploadUtil.saveFile(request, "profilePhoto", "teacher_");
                if (newPhoto != null) { FileUploadUtil.deleteOldFile(request, photoPath); photoPath = newPhoto; }
            } catch (Exception ignored) {}

            Teacher t = buildTeacher(request, photoPath);
            t.setId(id);
            String password = request.getParameter("password");
            boolean updatePwd = password != null && !password.trim().isEmpty();
            if (updatePwd) t.setPassword(password);
            teacherDAO.updateTeacher(t, updatePwd);

            // Sync class assignments
            String[] classes = request.getParameterValues("assignedClasses");
            if (classes != null && classes.length > 0) {
                teacherDAO.setAssignedClasses(id, Arrays.asList(classes));
            }
            AuditLogger.log(request, "UPDATE", "Teacher", String.valueOf(id));
            response.sendRedirect(request.getContextPath() + "/teachers");

        } else if ("/teachers/assign-class".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            String[] classes = request.getParameterValues("assignedClasses");
            if (classes != null) teacherDAO.setAssignedClasses(id, Arrays.asList(classes));
            AuditLogger.log(request, "ASSIGN_CLASS", "Teacher", String.valueOf(id));
            response.sendRedirect(request.getContextPath() + "/teachers");
        }
    }

    private Teacher buildTeacher(HttpServletRequest req, String photoPath) {
        Teacher t = new Teacher();
        t.setUsername(req.getParameter("username"));
        t.setName(req.getParameter("name"));
        t.setEmail(req.getParameter("email"));
        t.setPhone(req.getParameter("phone"));
        t.setSubject(req.getParameter("subject"));
        t.setQualification(req.getParameter("qualification"));
        t.setProfilePhoto(photoPath);
        t.setAssignedClass(req.getParameter("assignedClass"));
        if (req.getParameter("password") != null && !req.getParameter("password").isEmpty())
            t.setPassword(req.getParameter("password"));
        return t;
    }
}
