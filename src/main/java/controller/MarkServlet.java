package controller;

import dao.MarkDAO;
import dao.StudentDAO;
import dao.AttendanceDAO;
import model.Mark;
import model.Student;
import model.Teacher;
import util.PdfReportUtil;
import util.ExcelReportUtil;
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
import java.util.Map;
import java.util.ArrayList;

@WebServlet(urlPatterns = {
    "/marks", 
    "/marks/add", 
    "/marks/insert", 
    "/marks/edit", 
    "/marks/update", 
    "/marks/delete", 
    "/marks/report-card", 
    "/marks/export"
})
public class MarkServlet extends HttpServlet {
    private MarkDAO markDAO;
    private StudentDAO studentDAO;
    private AttendanceDAO attendanceDAO;

    public void init() {
        markDAO = new MarkDAO();
        studentDAO = new StudentDAO();
        attendanceDAO = new AttendanceDAO();
    }

    private Teacher getTeacher(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return (Teacher) session.getAttribute("teacher");
        }
        return null;
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getServletPath();
        Teacher teacher = getTeacher(request);
        
        switch (action) {
            case "/marks/add": {
                List<Student> students;
                if (teacher != null) {
                    students = studentDAO.getStudentsByClasses(teacher.getEffectiveClasses());
                } else {
                    students = studentDAO.getAllStudents();
                }
                request.setAttribute("listStudents", students);
                request.getRequestDispatcher("/jsp/mark-form.jsp").forward(request, response);
                break;
            }
            case "/marks/edit": {
                int id = Integer.parseInt(request.getParameter("id"));
                Mark existingMark = markDAO.getMark(id);
                if (existingMark == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Mark not found");
                    return;
                }
                if (teacher != null) {
                    Student s = studentDAO.getStudent(existingMark.getStudentId());
                    if (s == null || !teacher.getEffectiveClasses().contains(s.getCourse())) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Student is not in your assigned classes");
                        return;
                    }
                }
                List<Student> studentsEdit;
                if (teacher != null) {
                    studentsEdit = studentDAO.getStudentsByClasses(teacher.getEffectiveClasses());
                } else {
                    studentsEdit = studentDAO.getAllStudents();
                }
                request.setAttribute("listStudents", studentsEdit);
                request.setAttribute("mark", existingMark);
                request.getRequestDispatcher("/jsp/mark-form.jsp").forward(request, response);
                break;
            }
            case "/marks/delete": {
                int delId = Integer.parseInt(request.getParameter("id"));
                Mark m = markDAO.getMark(delId);
                if (m != null) {
                    if (teacher != null) {
                        Student s = studentDAO.getStudent(m.getStudentId());
                        if (s == null || !teacher.getEffectiveClasses().contains(s.getCourse())) {
                            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
                            return;
                        }
                    }
                    markDAO.deleteMark(delId);
                    AuditLogger.log(request, "DELETE", "Mark", String.valueOf(delId), "Subject: " + m.getSubject() + ", Student: " + m.getStudentId());
                }
                response.sendRedirect(request.getContextPath() + "/marks");
                break;
            }
            case "/marks/report-card": {
                generateReportCardPdf(request, response);
                break;
            }
            case "/marks/export": {
                exportMarks(request, response, teacher);
                break;
            }
            default: {
                List<Mark> listMarks;
                List<Student> studentsList;
                if (teacher != null) {
                    List<String> classes = teacher.getEffectiveClasses();
                    listMarks = markDAO.getMarksByClasses(classes);
                    studentsList = studentDAO.getStudentsByClasses(classes);
                    if (!classes.isEmpty()) {
                        request.setAttribute("assignedClass", String.join(", ", classes));
                    }
                } else {
                    listMarks = markDAO.getAllMarks();
                    studentsList = studentDAO.getAllStudents();
                }
                request.setAttribute("listMarks", listMarks);
                request.setAttribute("listStudents", studentsList);
                request.getRequestDispatcher("/jsp/marks.jsp").forward(request, response);
                break;
            }
        }
    }

    private void generateReportCardPdf(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String studentId = request.getParameter("studentId");
        if (studentId == null || studentId.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Student ID is required");
            return;
        }

        Student student = studentDAO.getStudent(studentId);
        if (student == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Student not found");
            return;
        }

        Teacher teacher = getTeacher(request);
        if (teacher != null && !teacher.getEffectiveClasses().contains(student.getCourse())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Student is not in your assigned classes");
            return;
        }

        Map<String, List<Mark>> reportData = markDAO.getReportCardData(studentId);
        double attendancePct = attendanceDAO.getAttendancePercentage(studentId);

        try {
            PdfReportUtil.generateReportCard(response, student, reportData, attendancePct);
            AuditLogger.log(request, "GENERATE_REPORT_CARD", "Student", studentId, "Name: " + student.getName());
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error generating report card PDF");
        }
    }

    private void exportMarks(HttpServletRequest request, HttpServletResponse response, Teacher teacher) throws ServletException, IOException {
        String format = request.getParameter("format");
        String className = request.getParameter("class");

        List<String> allowedClasses = (teacher != null) ? teacher.getEffectiveClasses() : studentDAO.getDistinctClasses();
        if (className == null || className.trim().isEmpty()) {
            if (!allowedClasses.isEmpty()) {
                className = allowedClasses.get(0);
            } else {
                className = "General";
            }
        }

        if (teacher != null && !allowedClasses.contains(className)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Class not assigned to you");
            return;
        }

        List<Mark> marks = markDAO.getMarksByClass(className);

        try {
            if ("pdf".equalsIgnoreCase(format)) {
                PdfReportUtil.generateMarksPdf(response, className, marks);
            } else if ("excel".equalsIgnoreCase(format)) {
                ExcelReportUtil.generateMarksExcel(response, className, marks);
            }
            AuditLogger.log(request, "EXPORT", "Marks", className, "Format: " + format);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error exporting file");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getServletPath();
        Teacher teacher = getTeacher(request);
        
        if ("/marks/insert".equals(action)) {
            String studentId = request.getParameter("studentId");
            if (teacher != null) {
                Student s = studentDAO.getStudent(studentId);
                if (s == null || !teacher.getEffectiveClasses().contains(s.getCourse())) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Student is not in your assigned classes");
                    return;
                }
            }
            Mark newMark = new Mark();
            newMark.setStudentId(studentId);
            newMark.setSubject(request.getParameter("subject"));
            newMark.setMarks(Double.parseDouble(request.getParameter("marks")));
            newMark.setExamType(request.getParameter("examType"));
            
            String maxMarksStr = request.getParameter("maxMarks");
            double maxMarks = (maxMarksStr != null && !maxMarksStr.isEmpty()) ? Double.parseDouble(maxMarksStr) : 100.0;
            newMark.setMaxMarks(maxMarks);

            String examDateStr = request.getParameter("examDate");
            if (examDateStr != null && !examDateStr.isEmpty()) {
                newMark.setExamDate(Date.valueOf(examDateStr));
            }

            String examIdStr = request.getParameter("examId");
            if (examIdStr != null && !examIdStr.isEmpty()) {
                newMark.setExamId(Integer.parseInt(examIdStr));
            }

            markDAO.addMark(newMark);
            AuditLogger.log(request, "ADD", "Mark", newMark.getStudentId(), "Subject: " + newMark.getSubject() + ", Marks: " + newMark.getMarks() + "/" + newMark.getMaxMarks());
            response.sendRedirect(request.getContextPath() + "/marks");
        } else if ("/marks/update".equals(action)) {
            int markId = Integer.parseInt(request.getParameter("markId"));
            Mark mark = markDAO.getMark(markId);
            if (mark == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Mark not found");
                return;
            }
            if (teacher != null) {
                Student s = studentDAO.getStudent(mark.getStudentId());
                if (s == null || !teacher.getEffectiveClasses().contains(s.getCourse())) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Student is not in your assigned classes");
                    return;
                }
            }
            mark.setSubject(request.getParameter("subject"));
            mark.setMarks(Double.parseDouble(request.getParameter("marks")));
            mark.setExamType(request.getParameter("examType"));
            
            String maxMarksStr = request.getParameter("maxMarks");
            double maxMarks = (maxMarksStr != null && !maxMarksStr.isEmpty()) ? Double.parseDouble(maxMarksStr) : 100.0;
            mark.setMaxMarks(maxMarks);

            String examDateStr = request.getParameter("examDate");
            if (examDateStr != null && !examDateStr.isEmpty()) {
                mark.setExamDate(Date.valueOf(examDateStr));
            }

            markDAO.updateMark(mark);
            AuditLogger.log(request, "UPDATE", "Mark", String.valueOf(mark.getMarkId()), "Subject: " + mark.getSubject() + ", Marks updated to: " + mark.getMarks() + "/" + mark.getMaxMarks());
            response.sendRedirect(request.getContextPath() + "/marks");
        }
    }
}
