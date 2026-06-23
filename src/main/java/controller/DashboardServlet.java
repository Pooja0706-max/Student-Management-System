package controller;

import dao.*;
import model.*;
import util.AuditLogger;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private StudentDAO studentDAO;
    private AttendanceDAO attendanceDAO;
    private MarkDAO markDAO;
    private FeeDAO feeDAO;
    private NotificationDAO notificationDAO;
    private AuditLogDAO auditLogDAO;

    public void init() {
        studentDAO       = new StudentDAO();
        attendanceDAO    = new AttendanceDAO();
        markDAO          = new MarkDAO();
        feeDAO           = new FeeDAO();
        notificationDAO  = new NotificationDAO();
        auditLogDAO      = new AuditLogDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Teacher teacher = null;
        Admin admin = null;
        if (session != null) {
            teacher = (Teacher) session.getAttribute("teacher");
            admin   = (Admin)   session.getAttribute("admin");
        }

        // Active notifications (shown to all users)
        List<Notification> notifications = notificationDAO.getAllActive();
        request.setAttribute("notifications", notifications);

        if (teacher != null) {
            // ── Teacher Dashboard ──────────────────────────────────────────
            List<String> classes = teacher.getEffectiveClasses();
            request.setAttribute("assignedClasses", classes);

            int totalStudents = studentDAO.getTotalStudentsByClasses(classes);
            request.setAttribute("totalStudents", totalStudents);

            // Today's attendance summary for each class
            java.util.Map<String, java.util.Map<String, Integer>> todaySummaries = new java.util.LinkedHashMap<>();
            for (String cls : classes) {
                todaySummaries.put(cls, attendanceDAO.getTodaySummary(cls));
            }
            request.setAttribute("todaySummaries", todaySummaries);

            // Average marks & top performer
            double avgMarks = 0;
            String topStudent = null;
            if (!classes.isEmpty()) {
                avgMarks   = markDAO.getAverageMarksByClass(classes.get(0));
                topStudent = markDAO.getTopPerformingStudentByClass(classes.get(0));
            }
            request.setAttribute("averageMarks", String.format("%.2f", avgMarks));
            request.setAttribute("topStudent", topStudent != null ? topStudent : "N/A");

            // Pending fees count for teacher's classes
            int pendingFees = 0;
            for (String cls : classes) pendingFees += feeDAO.countPendingFeesByClass(cls);
            request.setAttribute("pendingFees", pendingFees);

            // Recent exam results (last 5 marks)
            List<Mark> recentMarks = new java.util.ArrayList<>();
            for (String cls : classes) {
                recentMarks.addAll(markDAO.getMarksByClass(cls));
                if (recentMarks.size() >= 10) break;
            }
            if (recentMarks.size() > 5) recentMarks = recentMarks.subList(0, 5);
            request.setAttribute("recentMarks", recentMarks);

        } else {
            // ── Admin Dashboard ───────────────────────────────────────────
            int totalStudents  = studentDAO.getTotalStudents();
            int totalAttendance = attendanceDAO.getTotalAttendanceRecords();
            double averageMarks = markDAO.getAverageMarks();
            String topStudent   = markDAO.getTopPerformingStudent();

            request.setAttribute("totalStudents", totalStudents);
            request.setAttribute("totalAttendance", totalAttendance);
            request.setAttribute("averageMarks", String.format("%.2f", averageMarks));
            request.setAttribute("topStudent", topStudent != null ? topStudent : "N/A");

            // All pending fees count
            List<StudentFee> allFees = feeDAO.getAllFeesSummary();
            long pendingCount = allFees.stream().filter(f -> f.getPendingFee() > 0).count();
            request.setAttribute("pendingFees", (int) pendingCount);

            // Recent audit logs
            List<AuditLog> recentLogs = auditLogDAO.getRecentLogs(10);
            request.setAttribute("recentLogs", recentLogs);

            // Distinct classes
            List<String> classes = studentDAO.getDistinctClasses();
            request.setAttribute("totalClasses", classes.size());
        }

        request.getRequestDispatcher("/jsp/dashboard.jsp").forward(request, response);
    }
}
