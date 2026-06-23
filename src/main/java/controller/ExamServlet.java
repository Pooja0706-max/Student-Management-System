package controller;

import dao.ExamDAO;
import dao.StudentDAO;
import model.Admin;
import model.Exam;
import model.Teacher;
import util.AuditLogger;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Date;
import java.util.List;
import java.util.ArrayList;

@WebServlet(urlPatterns = {"/exams", "/exams/add", "/exams/insert", "/exams/edit", "/exams/update", "/exams/delete"})
public class ExamServlet extends HttpServlet {
    private ExamDAO examDAO;
    private StudentDAO studentDAO;

    public void init() {
        examDAO = new ExamDAO();
        studentDAO = new StudentDAO();
    }

    private Teacher getTeacher(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return (Teacher) session.getAttribute("teacher");
        }
        return null;
    }

    private String getUsername(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Admin admin = (Admin) session.getAttribute("admin");
            if (admin != null) return admin.getUsername();
            Teacher teacher = (Teacher) session.getAttribute("teacher");
            if (teacher != null) return teacher.getUsername();
        }
        return "System";
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && (session.getAttribute("admin") != null || session.getAttribute("teacher") != null);
        if (!loggedIn) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getServletPath();
        Teacher teacher = getTeacher(request);

        switch (action) {
            case "/exams/add": {
                List<String> classes = (teacher != null) ? teacher.getEffectiveClasses() : studentDAO.getDistinctClasses();
                request.setAttribute("classList", classes);
                request.getRequestDispatcher("/jsp/exam-form.jsp").forward(request, response);
                break;
            }
            case "/exams/edit": {
                int id = Integer.parseInt(request.getParameter("id"));
                Exam existingExam = examDAO.getExam(id);
                if (existingExam == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Exam not found");
                    return;
                }
                if (teacher != null && !teacher.getEffectiveClasses().contains(existingExam.getClassName())) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Class not assigned to you");
                    return;
                }
                List<String> classes = (teacher != null) ? teacher.getEffectiveClasses() : studentDAO.getDistinctClasses();
                request.setAttribute("classList", classes);
                request.setAttribute("exam", existingExam);
                request.getRequestDispatcher("/jsp/exam-form.jsp").forward(request, response);
                break;
            }
            case "/exams/delete": {
                int delId = Integer.parseInt(request.getParameter("id"));
                Exam exam = examDAO.getExam(delId);
                if (exam != null) {
                    if (teacher != null && !teacher.getEffectiveClasses().contains(exam.getClassName())) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
                        return;
                    }
                    examDAO.deleteExam(delId);
                    AuditLogger.log(request, "DELETE", "Exam", String.valueOf(delId), "Name: " + exam.getExamName());
                }
                response.sendRedirect(request.getContextPath() + "/exams");
                break;
            }
            default: {
                List<Exam> listExams;
                if (teacher != null) {
                    listExams = examDAO.getExamsByClasses(teacher.getEffectiveClasses());
                } else {
                    listExams = examDAO.getAllExams();
                }
                request.setAttribute("listExams", listExams);
                request.getRequestDispatcher("/jsp/exams.jsp").forward(request, response);
                break;
            }
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && (session.getAttribute("admin") != null || session.getAttribute("teacher") != null);
        if (!loggedIn) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getServletPath();
        Teacher teacher = getTeacher(request);

        if ("/exams/insert".equals(action)) {
            Exam exam = new Exam();
            exam.setExamName(request.getParameter("examName"));
            exam.setExamType(request.getParameter("examType"));
            exam.setClassName(request.getParameter("className"));
            exam.setExamDate(Date.valueOf(request.getParameter("examDate")));
            exam.setMaxMarks(Double.parseDouble(request.getParameter("maxMarks")));
            exam.setCreatedBy(getUsername(request));

            if (teacher != null && !teacher.getEffectiveClasses().contains(exam.getClassName())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Cannot create exam for unassigned class");
                return;
            }

            examDAO.createExam(exam);
            AuditLogger.log(request, "ADD", "Exam", exam.getClassName(), "Name: " + exam.getExamName() + ", Type: " + exam.getExamType());
            response.sendRedirect(request.getContextPath() + "/exams");
        } else if ("/exams/update".equals(action)) {
            int examId = Integer.parseInt(request.getParameter("examId"));
            Exam exam = examDAO.getExam(examId);
            if (exam == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Exam not found");
                return;
            }

            if (teacher != null && !teacher.getEffectiveClasses().contains(exam.getClassName())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
                return;
            }

            exam.setExamName(request.getParameter("examName"));
            exam.setExamType(request.getParameter("examType"));
            exam.setClassName(request.getParameter("className"));
            exam.setExamDate(Date.valueOf(request.getParameter("examDate")));
            exam.setMaxMarks(Double.parseDouble(request.getParameter("maxMarks")));

            if (teacher != null && !teacher.getEffectiveClasses().contains(exam.getClassName())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Cannot assign exam to unassigned class");
                return;
            }

            examDAO.updateExam(exam);
            AuditLogger.log(request, "UPDATE", "Exam", String.valueOf(exam.getExamId()), "Name: " + exam.getExamName() + ", Type: " + exam.getExamType());
            response.sendRedirect(request.getContextPath() + "/exams");
        }
    }
}
