package controller;

import dao.AttendanceDAO;
import dao.MarkDAO;
import dao.StudentDAO;
import model.Attendance;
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
import java.util.List;
import java.util.Map;

@WebServlet("/reports")
public class ReportServlet extends HttpServlet {
    private MarkDAO markDAO;
    private AttendanceDAO attendanceDAO;
    private StudentDAO studentDAO;

    public void init() {
        markDAO = new MarkDAO();
        attendanceDAO = new AttendanceDAO();
        studentDAO = new StudentDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String type = request.getParameter("type");
        String format = request.getParameter("format");
        HttpSession session = request.getSession(false);
        Teacher teacher = (session != null) ? (Teacher) session.getAttribute("teacher") : null;

        if ("students".equalsIgnoreCase(type)) {
            List<Student> students;
            String title;
            if (teacher != null) {
                List<String> classes = teacher.getEffectiveClasses();
                students = studentDAO.getStudentsByClasses(classes);
                title = "Student Roster - Assigned Classes (" + String.join(", ", classes) + ")";
            } else {
                students = studentDAO.getAllStudents();
                title = "Student Roster - All Students";
            }

            try {
                if ("pdf".equalsIgnoreCase(format)) {
                    PdfReportUtil.generateStudentRosterPdf(response, title, students);
                    AuditLogger.log(request, "EXPORT_ROSTER", "Students", "All", "Format: PDF");
                    return;
                } else if ("excel".equalsIgnoreCase(format)) {
                    ExcelReportUtil.generateStudentRosterExcel(response, title, students);
                    AuditLogger.log(request, "EXPORT_ROSTER", "Students", "All", "Format: Excel");
                    return;
                }
            } catch (Exception e) {
                e.printStackTrace();
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error exporting student roster");
                return;
            }
        }

        String studentId = request.getParameter("studentId");
        String export = request.getParameter("export");
        
        if (studentId != null && !studentId.trim().isEmpty()) {

            Student student = studentDAO.getStudent(studentId);
            boolean allowed = true;
            if (teacher != null) {
                if (student == null || !teacher.getEffectiveClasses().contains(student.getCourse())) {
                    allowed = false;
                }
            }

            if (allowed && student != null) {
                double attendancePct = attendanceDAO.getAttendancePercentage(studentId);

                if ("pdf".equalsIgnoreCase(export)) {
                    Map<String, List<Mark>> reportData = markDAO.getReportCardData(studentId);
                    try {
                        PdfReportUtil.generateReportCard(response, student, reportData, attendancePct);
                        AuditLogger.log(request, "EXPORT_REPORT_CARD", "Student", studentId, "Format: PDF");
                        return; // Stop execution, output written to response stream
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                List<Mark> studentMarks = markDAO.getMarksByStudent(studentId);
                List<Attendance> studentAttendance = attendanceDAO.getAttendanceByStudent(studentId);
                
                request.setAttribute("studentMarks", studentMarks);
                request.setAttribute("studentAttendance", studentAttendance);
                request.setAttribute("attendancePct", attendancePct);
                request.setAttribute("searchedStudentId", studentId);
                
                if (!studentMarks.isEmpty()) {
                    double totalObtained = 0;
                    double totalMax = 0;
                    for (Mark m : studentMarks) {
                        totalObtained += m.getMarks();
                        totalMax += m.getMaxMarks();
                    }
                    double percentage = totalMax > 0 ? (totalObtained / totalMax) * 100 : 0;
                    request.setAttribute("totalMarks", totalObtained);
                    request.setAttribute("percentage", percentage);
                    request.setAttribute("grade", calculateGrade(percentage));
                }
            } else {
                request.setAttribute("searchedStudentId", studentId);
                request.setAttribute("errorMessage", "Access Denied: Student is not in your assigned class.");
            }
        }
        
        request.getRequestDispatcher("/jsp/reports.jsp").forward(request, response);
    }
    
    private String calculateGrade(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        return "F";
    }
}
