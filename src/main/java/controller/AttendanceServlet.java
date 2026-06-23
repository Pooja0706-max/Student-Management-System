package controller;

import dao.AttendanceDAO;
import dao.StudentDAO;
import model.Attendance;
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
import java.util.Calendar;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

@WebServlet(urlPatterns = {
    "/attendance", 
    "/attendance/add", 
    "/attendance/insert", 
    "/attendance/edit", 
    "/attendance/update", 
    "/attendance/delete", 
    "/attendance/bulk-insert",
    "/attendance/monthly-report",
    "/attendance/export"
})
public class AttendanceServlet extends HttpServlet {
    private AttendanceDAO attendanceDAO;
    private StudentDAO studentDAO;

    public void init() {
        attendanceDAO = new AttendanceDAO();
        studentDAO = new StudentDAO();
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
            case "/attendance/add":
                List<Student> students;
                if (teacher != null) {
                    students = studentDAO.getStudentsByClasses(teacher.getEffectiveClasses());
                } else {
                    students = studentDAO.getAllStudents();
                }
                request.setAttribute("listStudents", students);
                request.getRequestDispatcher("/jsp/attendance-form.jsp").forward(request, response);
                break;
            case "/attendance/edit":
                int id = Integer.parseInt(request.getParameter("id"));
                Attendance existingAttendance = attendanceDAO.getAttendance(id);
                if (existingAttendance == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Attendance not found");
                    return;
                }
                if (teacher != null) {
                    Student s = studentDAO.getStudent(existingAttendance.getStudentId());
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
                request.setAttribute("attendance", existingAttendance);
                request.getRequestDispatcher("/jsp/attendance-form.jsp").forward(request, response);
                break;
            case "/attendance/delete":
                int delId = Integer.parseInt(request.getParameter("id"));
                Attendance attToDelete = attendanceDAO.getAttendance(delId);
                if (attToDelete != null) {
                    if (teacher != null) {
                        Student s = studentDAO.getStudent(attToDelete.getStudentId());
                        if (s == null || !teacher.getEffectiveClasses().contains(s.getCourse())) {
                            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Student is not in your assigned classes");
                            return;
                        }
                    }
                    attendanceDAO.deleteAttendance(delId);
                    AuditLogger.log(request, "DELETE", "Attendance", String.valueOf(delId), "Date: " + attToDelete.getAttendanceDate() + ", Student: " + attToDelete.getStudentId());
                }
                response.sendRedirect(request.getContextPath() + "/attendance");
                break;
            case "/attendance/monthly-report":
                showMonthlyReport(request, response, teacher);
                break;
            case "/attendance/export":
                exportAttendance(request, response, teacher);
                break;
            default:
                List<Student> studentsList;
                List<String> classes = new ArrayList<>();
                if (teacher != null) {
                    classes = teacher.getEffectiveClasses();
                    studentsList = studentDAO.getStudentsByClasses(classes);
                    if (!classes.isEmpty()) {
                        request.setAttribute("assignedClass", String.join(", ", classes));
                    }
                } else {
                    studentsList = studentDAO.getAllStudents();
                    classes = studentDAO.getDistinctClasses();
                }
                List<Attendance> listAttendance = attendanceDAO.getAllAttendance();
                if (teacher != null && !classes.isEmpty()) {
                    List<Attendance> filtered = new ArrayList<>();
                    for (Attendance a : listAttendance) {
                        Student s = studentDAO.getStudent(a.getStudentId());
                        if (s != null && classes.contains(s.getCourse())) {
                            filtered.add(a);
                        }
                    }
                    listAttendance = filtered;
                }
                request.setAttribute("listAttendance", listAttendance);
                request.setAttribute("listStudents", studentsList);
                request.getRequestDispatcher("/jsp/attendance.jsp").forward(request, response);
                break;
        }
    }

    private void showMonthlyReport(HttpServletRequest request, HttpServletResponse response, Teacher teacher) throws ServletException, IOException {
        String className = request.getParameter("class");
        String yearStr = request.getParameter("year");
        String monthStr = request.getParameter("month");

        Calendar cal = Calendar.getInstance();
        int year = (yearStr != null) ? Integer.parseInt(yearStr) : cal.get(Calendar.YEAR);
        int month = (monthStr != null) ? Integer.parseInt(monthStr) : (cal.get(Calendar.MONTH) + 1);

        List<String> allowedClasses;
        if (teacher != null) {
            allowedClasses = teacher.getEffectiveClasses();
        } else {
            allowedClasses = studentDAO.getDistinctClasses();
        }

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

        List<Attendance> records = attendanceDAO.getMonthlyAttendance(className, year, month);
        Map<String, Double> percentages = attendanceDAO.getAttendancePercentageByClass(className);

        request.setAttribute("monthlyRecords", records);
        request.setAttribute("percentages", percentages);
        request.setAttribute("selectedClass", className);
        request.setAttribute("selectedYear", year);
        request.setAttribute("selectedMonth", month);
        request.setAttribute("classList", allowedClasses);
        request.setAttribute("activeTab", "attendance");

        request.getRequestDispatcher("/jsp/reports.jsp").forward(request, response);
    }

    private void exportAttendance(HttpServletRequest request, HttpServletResponse response, Teacher teacher) throws ServletException, IOException {
        String format = request.getParameter("format");
        String className = request.getParameter("class");
        String yearStr = request.getParameter("year");
        String monthStr = request.getParameter("month");

        Calendar cal = Calendar.getInstance();
        int year = (yearStr != null) ? Integer.parseInt(yearStr) : cal.get(Calendar.YEAR);
        int month = (monthStr != null) ? Integer.parseInt(monthStr) : (cal.get(Calendar.MONTH) + 1);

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

        List<Attendance> records = attendanceDAO.getMonthlyAttendance(className, year, month);
        Map<String, Double> percentages = attendanceDAO.getAttendancePercentageByClass(className);
        String period = year + "-" + String.format("%02d", month);

        try {
            if ("pdf".equalsIgnoreCase(format)) {
                PdfReportUtil.generateAttendancePdf(response, className, period, records, percentages);
            } else if ("excel".equalsIgnoreCase(format)) {
                ExcelReportUtil.generateAttendanceExcel(response, className, records, percentages);
            }
            AuditLogger.log(request, "EXPORT", "Attendance", className, "Format: " + format + ", Period: " + period);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error exporting file");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getServletPath();
        Teacher teacher = getTeacher(request);
        
        String markedBy = "System";
        HttpSession session = request.getSession(false);
        if (session != null) {
            if (session.getAttribute("admin") != null) {
                markedBy = "Admin";
            } else if (session.getAttribute("teacher") != null) {
                markedBy = teacher.getName();
            }
        }

        if ("/attendance/insert".equals(action)) {
            String studentId = request.getParameter("studentId");
            if (teacher != null) {
                Student s = studentDAO.getStudent(studentId);
                if (s == null || !teacher.getEffectiveClasses().contains(s.getCourse())) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Student is not in your assigned classes");
                    return;
                }
            }
            Attendance newAttendance = new Attendance();
            newAttendance.setStudentId(studentId);
            newAttendance.setAttendanceDate(Date.valueOf(request.getParameter("attendanceDate")));
            String subject = request.getParameter("subject");
            if (subject == null || subject.trim().isEmpty()) {
                subject = "General";
            }
            newAttendance.setSubject(subject);
            newAttendance.setStatus(request.getParameter("status"));
            newAttendance.setMarkedBy(markedBy);
            
            attendanceDAO.addAttendance(newAttendance);
            AuditLogger.log(request, "ADD", "Attendance", newAttendance.getStudentId(), "Date: " + newAttendance.getAttendanceDate() + ", Status: " + newAttendance.getStatus());
            response.sendRedirect(request.getContextPath() + "/attendance");
        } else if ("/attendance/update".equals(action)) {
            int attendanceId = Integer.parseInt(request.getParameter("attendanceId"));
            Attendance attendance = attendanceDAO.getAttendance(attendanceId);
            if (attendance == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Attendance not found");
                return;
            }
            if (teacher != null) {
                Student s = studentDAO.getStudent(attendance.getStudentId());
                if (s == null || !teacher.getEffectiveClasses().contains(s.getCourse())) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Student is not in your assigned classes");
                    return;
                }
            }
            attendance.setStatus(request.getParameter("status"));
            
            attendanceDAO.updateAttendance(attendance);
            AuditLogger.log(request, "UPDATE", "Attendance", String.valueOf(attendance.getAttendanceId()), "Status updated to: " + attendance.getStatus());
            response.sendRedirect(request.getContextPath() + "/attendance");
        } else if ("/attendance/bulk-insert".equals(action)) {
            String dateStr = request.getParameter("attendanceDate");
            String subject = request.getParameter("subject");
            if (subject == null || subject.trim().isEmpty()) {
                subject = "General";
            }
            if (dateStr != null && !dateStr.isEmpty()) {
                Date attendanceDate = Date.valueOf(dateStr);
                String[] studentIds = request.getParameterValues("studentId");
                
                if (studentIds != null) {
                    for (String studentId : studentIds) {
                        if (teacher != null) {
                            Student s = studentDAO.getStudent(studentId);
                            if (s == null || !teacher.getEffectiveClasses().contains(s.getCourse())) {
                                continue;
                            }
                        }
                        String status = request.getParameter("status_" + studentId);
                        if (status != null) {
                            Attendance newAttendance = new Attendance();
                            newAttendance.setStudentId(studentId);
                            newAttendance.setAttendanceDate(attendanceDate);
                            newAttendance.setSubject(subject);
                            newAttendance.setStatus(status);
                            newAttendance.setMarkedBy(markedBy);
                            attendanceDAO.upsertAttendance(newAttendance);
                        }
                    }
                    AuditLogger.log(request, "BULK_ADD", "Attendance", dateStr + " / " + subject, "Students count: " + studentIds.length);
                }
                request.getSession().setAttribute("message", "Bulk attendance saved successfully for " + dateStr + " - " + subject);
            }
            response.sendRedirect(request.getContextPath() + "/attendance");
        }
    }
}
