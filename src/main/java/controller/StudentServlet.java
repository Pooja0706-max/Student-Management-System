package controller;

import dao.StudentDAO;
import model.Student;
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
import java.sql.Date;
import java.util.List;

@MultipartConfig(maxFileSize = 5 * 1024 * 1024)
@WebServlet(urlPatterns = {"/students", "/students/add", "/students/insert",
                           "/students/edit", "/students/update", "/students/delete",
                           "/students/profile"})
public class StudentServlet extends HttpServlet {
    private StudentDAO studentDAO;

    public void init() { studentDAO = new StudentDAO(); }

    private Teacher getTeacher(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s != null ? (Teacher) s.getAttribute("teacher") : null;
    }

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s != null && s.getAttribute("admin") != null;
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();
        Teacher teacher = getTeacher(request);

        switch (action) {
            case "/students/profile": {
                String profileId = request.getParameter("id");
                Student profileStudent = studentDAO.getStudent(profileId);
                if (profileStudent == null) { response.sendRedirect(request.getContextPath() + "/students"); return; }
                if (teacher != null && !teacher.getEffectiveClasses().contains(profileStudent.getCourse())) {
                    response.sendRedirect(request.getContextPath() + "/students"); return;
                }
                request.setAttribute("student", profileStudent);
                
                dao.AttendanceDAO attDAO = new dao.AttendanceDAO();
                dao.MarkDAO mrkDAO = new dao.MarkDAO();
                dao.FeeDAO fDAO = new dao.FeeDAO();
                
                request.setAttribute("attendancePct", attDAO.getAttendancePercentage(profileId));
                request.setAttribute("listMarks", mrkDAO.getMarksByStudent(profileId));
                request.setAttribute("feeSummary", fDAO.getFeeSummary(profileId));
                
                request.getRequestDispatcher("/jsp/student-profile.jsp").forward(request, response);
                break;
            }

            case "/students/add":
                if (teacher != null) {
                    request.setAttribute("allClasses", teacher.getEffectiveClasses());
                } else if (isAdmin(request)) {
                    request.setAttribute("allClasses", studentDAO.getDistinctClasses());
                }
                request.getRequestDispatcher("/jsp/student-form.jsp").forward(request, response);
                break;

            case "/students/edit":
                String id = request.getParameter("id");
                Student existing = studentDAO.getStudent(id);
                if (existing == null) { response.sendRedirect(request.getContextPath() + "/students"); return; }
                if (teacher != null && !teacher.getEffectiveClasses().contains(existing.getCourse())) {
                    response.sendRedirect(request.getContextPath() + "/students"); return;
                }
                request.setAttribute("student", existing);
                if (teacher != null) {
                    request.setAttribute("allClasses", teacher.getEffectiveClasses());
                } else if (isAdmin(request)) {
                    request.setAttribute("allClasses", studentDAO.getDistinctClasses());
                }
                request.getRequestDispatcher("/jsp/student-form.jsp").forward(request, response);
                break;

            case "/students/delete":
                String delId = request.getParameter("id");
                Student toDelete = studentDAO.getStudent(delId);
                if (toDelete != null) {
                    if (teacher != null && !teacher.getEffectiveClasses().contains(toDelete.getCourse())) {
                        response.sendRedirect(request.getContextPath() + "/students"); return;
                    }
                    studentDAO.deleteStudent(delId);
                    AuditLogger.log(request, "DELETE", "Student", delId);
                }
                response.sendRedirect(request.getContextPath() + "/students");
                break;

            default: // /students list
                String search = request.getParameter("search");
                String classFilter = request.getParameter("classFilter");
                String statusFilter = request.getParameter("statusFilter");
                List<Student> students;

                if (teacher != null) {
                    List<String> classes = teacher.getEffectiveClasses();
                    if (search != null && !search.trim().isEmpty()) {
                        students = new java.util.ArrayList<>();
                        for (String cls : classes) students.addAll(studentDAO.searchStudentsByClass(search, cls));
                    } else {
                        students = studentDAO.getStudentsByClasses(classes);
                    }
                    request.setAttribute("assignedClasses", classes);
                } else {
                    if (search != null && !search.trim().isEmpty()) {
                        students = studentDAO.searchStudents(search);
                    } else if (classFilter != null && !classFilter.trim().isEmpty()) {
                        students = studentDAO.getStudentsByClass(classFilter);
                    } else {
                        students = studentDAO.getAllStudents();
                    }
                    request.setAttribute("allClasses", studentDAO.getDistinctClasses());
                }

                // Apply status filter
                if (statusFilter != null && !statusFilter.trim().isEmpty()) {
                    final String sf = statusFilter;
                    students = students.stream().filter(s -> sf.equals(s.getAcademicStatus())).collect(java.util.stream.Collectors.toList());
                }

                // Pagination
                int page = 1, pageSize = 10;
                try { page = Math.max(1, Integer.parseInt(request.getParameter("page"))); } catch (Exception ignored) {}
                int totalRecords = students.size();
                int totalPages   = (int) Math.ceil((double) totalRecords / pageSize);
                int fromIdx = Math.min((page - 1) * pageSize, totalRecords);
                int toIdx   = Math.min(fromIdx + pageSize, totalRecords);
                students = students.subList(fromIdx, toIdx);

                request.setAttribute("listStudents", students);
                request.setAttribute("currentPage", page);
                request.setAttribute("totalPages", totalPages);
                request.setAttribute("totalRecords", totalRecords);
                request.getRequestDispatcher("/jsp/students.jsp").forward(request, response);
                break;
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();
        Teacher teacher = getTeacher(request);

        if ("/students/insert".equals(action)) {
            String course = request.getParameter("course");
            if (teacher != null) {
                if (course == null || !teacher.getEffectiveClasses().contains(course)) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: You cannot assign students to this class.");
                    return;
                }
            }

            String photoPath = null;
            try { photoPath = FileUploadUtil.saveFile(request, "profilePhoto", "student_"); } catch (Exception ignored) {}

            Student s = buildStudent(request, course, photoPath);
            studentDAO.addStudent(s);
            AuditLogger.log(request, "ADD", "Student", s.getStudentId());
            response.sendRedirect(request.getContextPath() + "/students");

        } else if ("/students/update".equals(action)) {
            String course = request.getParameter("course");
            String studentId = request.getParameter("studentId");
            Student existing = studentDAO.getStudent(studentId);
            if (existing == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Student not found");
                return;
            }
            if (teacher != null) {
                if (!teacher.getEffectiveClasses().contains(existing.getCourse())) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: You cannot manage this student.");
                    return;
                }
                if (course == null || !teacher.getEffectiveClasses().contains(course)) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: You cannot assign students to this class.");
                    return;
                }
            }
            String photoPath = existing.getProfilePhoto();
            try {
                String newPhoto = FileUploadUtil.saveFile(request, "profilePhoto", "student_");
                if (newPhoto != null) {
                    FileUploadUtil.deleteOldFile(request, photoPath);
                    photoPath = newPhoto;
                }
            } catch (Exception ignored) {}

            Student s = buildStudent(request, course, photoPath);
            studentDAO.updateStudent(s);
            AuditLogger.log(request, "UPDATE", "Student", s.getStudentId());
            response.sendRedirect(request.getContextPath() + "/students");
        }
    }

    private Student buildStudent(HttpServletRequest req, String course, String photoPath) {
        Student s = new Student();
        s.setStudentId(req.getParameter("studentId"));
        s.setName(req.getParameter("name"));
        s.setEmail(req.getParameter("email"));
        s.setPhone(req.getParameter("phone"));
        s.setCourse(course);
        s.setRollNumber(req.getParameter("rollNumber"));
        s.setGender(req.getParameter("gender"));
        try { s.setDob(Date.valueOf(req.getParameter("dob"))); } catch (Exception ignored) {}
        s.setAddress(req.getParameter("address"));
        s.setParentName(req.getParameter("parentName"));
        s.setContactNumber(req.getParameter("contactNumber"));
        try { s.setAdmissionDate(Date.valueOf(req.getParameter("admissionDate"))); } catch (Exception ignored) {}
        s.setProfilePhoto(photoPath);
        s.setAcademicStatus(req.getParameter("academicStatus") != null ? req.getParameter("academicStatus") : "Active");
        return s;
    }
}
