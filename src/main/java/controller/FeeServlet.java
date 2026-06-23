package controller;

import dao.FeeDAO;
import dao.StudentDAO;
import model.Admin;
import model.FeePayment;
import model.Student;
import model.StudentFee;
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
import java.util.ArrayList;

@WebServlet(urlPatterns = {
    "/fees", 
    "/fees/pay", 
    "/fees/record", 
    "/fees/history", 
    "/fees/update-total", 
    "/fees/receipt",
    "/fees/export"
})
public class FeeServlet extends HttpServlet {
    private FeeDAO feeDAO;
    private StudentDAO studentDAO;

    public void init() {
        feeDAO = new FeeDAO();
        studentDAO = new StudentDAO();
    }

    private boolean isAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("admin") != null;
    }

    private Teacher getTeacher(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return (Teacher) session.getAttribute("teacher");
        }
        return null;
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
            case "/fees/pay":
                if (!isAdmin(request)) {
                    response.sendRedirect(request.getContextPath() + "/fees");
                    return;
                }
                String studentId = request.getParameter("studentId");
                if (studentId != null && !studentId.trim().isEmpty()) {
                    StudentFee feeSummary = feeDAO.getFeeSummary(studentId);
                    request.setAttribute("feeSummary", feeSummary);
                }
                List<Student> students = studentDAO.getAllStudents();
                request.setAttribute("listStudents", students);
                request.getRequestDispatcher("/jsp/fee-pay.jsp").forward(request, response);
                break;

            case "/fees/history":
                String histStudentId = request.getParameter("studentId");
                if (histStudentId != null && !histStudentId.trim().isEmpty()) {
                    StudentFee summary = feeDAO.getFeeSummary(histStudentId);
                    if (teacher != null && (summary == null || !teacher.getEffectiveClasses().contains(summary.getClassName()))) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Student is not in your assigned classes");
                        return;
                    }
                    List<FeePayment> history = feeDAO.getPaymentHistory(histStudentId);
                    request.setAttribute("feeSummary", summary);
                    request.setAttribute("paymentHistory", history);
                    request.setAttribute("searchedStudentId", histStudentId);
                }
                request.getRequestDispatcher("/jsp/fee-history.jsp").forward(request, response);
                break;

            case "/fees/receipt":
                generateReceiptPdf(request, response, teacher);
                break;

            case "/fees/export":
                exportFees(request, response, teacher);
                break;

            default:
                String classFilter = request.getParameter("class");
                List<StudentFee> allFees;
                List<String> classes = (teacher != null) ? teacher.getEffectiveClasses() : studentDAO.getDistinctClasses();

                if (classFilter != null && !classFilter.trim().isEmpty()) {
                    if (teacher != null && !classes.contains(classFilter)) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Class not assigned to you");
                        return;
                    }
                    allFees = feeDAO.getFeesByClass(classFilter);
                } else {
                    if (teacher != null) {
                        allFees = feeDAO.getFeesByClasses(classes);
                    } else {
                        allFees = feeDAO.getAllFeesSummary();
                    }
                }
                request.setAttribute("allFees", allFees);
                request.setAttribute("classList", classes);
                request.setAttribute("selectedClass", classFilter);
                request.getRequestDispatcher("/jsp/fees.jsp").forward(request, response);
                break;
        }
    }

    private void generateReceiptPdf(HttpServletRequest request, HttpServletResponse response, Teacher teacher) throws ServletException, IOException {
        String paymentIdStr = request.getParameter("paymentId");
        if (paymentIdStr == null || paymentIdStr.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Payment ID is required");
            return;
        }

        int paymentId = Integer.parseInt(paymentIdStr);
        FeePayment payment = feeDAO.getPayment(paymentId);
        if (payment == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Payment record not found");
            return;
        }

        StudentFee feeSummary = feeDAO.getFeeSummary(payment.getStudentId());
        if (teacher != null && (feeSummary == null || !teacher.getEffectiveClasses().contains(feeSummary.getClassName()))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Student is not in your assigned classes");
            return;
        }

        try {
            PdfReportUtil.generateFeeReceipt(response, payment, feeSummary);
            AuditLogger.log(request, "GENERATE_RECEIPT", "FeePayment", String.valueOf(paymentId), "Student: " + payment.getStudentId());
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error generating fee receipt PDF");
        }
    }

    private void exportFees(HttpServletRequest request, HttpServletResponse response, Teacher teacher) throws ServletException, IOException {
        String format = request.getParameter("format");
        String classFilter = request.getParameter("class");

        List<String> allowedClasses = (teacher != null) ? teacher.getEffectiveClasses() : studentDAO.getDistinctClasses();
        List<StudentFee> fees;
        String label;

        if (classFilter != null && !classFilter.trim().isEmpty()) {
            if (teacher != null && !allowedClasses.contains(classFilter)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Class not assigned to you");
                return;
            }
            fees = feeDAO.getFeesByClass(classFilter);
            label = "Class_" + classFilter;
        } else {
            if (teacher != null) {
                fees = feeDAO.getFeesByClasses(allowedClasses);
                label = "Assigned_Classes";
            } else {
                fees = feeDAO.getAllFeesSummary();
                label = "All_Students";
            }
        }

        try {
            if ("pdf".equalsIgnoreCase(format)) {
                PdfReportUtil.generateFeePdf(response, label, fees);
            } else if ("excel".equalsIgnoreCase(format)) {
                ExcelReportUtil.generateFeeExcel(response, label, fees);
            }
            AuditLogger.log(request, "EXPORT", "Fees", label, "Format: " + format);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error exporting file");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!isAdmin(request)) {
            response.sendRedirect(request.getContextPath() + "/fees");
            return;
        }

        String action = request.getServletPath();

        if ("/fees/record".equals(action)) {
            FeePayment payment = new FeePayment();
            payment.setStudentId(request.getParameter("studentId"));
            payment.setAmountPaid(Double.parseDouble(request.getParameter("amountPaid")));
            payment.setPaymentDate(Date.valueOf(request.getParameter("paymentDate")));
            payment.setPaymentMethod(request.getParameter("paymentMethod"));
            payment.setRemarks(request.getParameter("remarks"));

            String recordedBy = "Admin";
            HttpSession session = request.getSession(false);
            if (session != null) {
                Admin admin = (Admin) session.getAttribute("admin");
                if (admin != null) {
                    recordedBy = admin.getUsername();
                }
            }
            String receiptNumber = "REC-" + System.currentTimeMillis();
            payment.setReceiptNumber(receiptNumber);
            payment.setRecordedBy(recordedBy);

            feeDAO.recordPayment(payment);
            AuditLogger.log(request, "RECORD_PAYMENT", "FeePayment", payment.getStudentId(), "Amount: " + payment.getAmountPaid() + ", Receipt: " + receiptNumber);
            response.sendRedirect(request.getContextPath() + "/fees");
        } else if ("/fees/update-total".equals(action)) {
            String studentId = request.getParameter("studentId");
            double totalFee = Double.parseDouble(request.getParameter("totalFee"));
            
            String dueDateStr = request.getParameter("dueDate");
            Date dueDate = (dueDateStr != null && !dueDateStr.isEmpty()) ? Date.valueOf(dueDateStr) : null;
            String academicYear = request.getParameter("academicYear");

            feeDAO.updateFeeDetails(studentId, totalFee, dueDate, academicYear);
            AuditLogger.log(request, "UPDATE_FEE_DETAILS", "StudentFee", studentId, "Total: " + totalFee + ", Due Date: " + dueDate + ", Academic Year: " + academicYear);
            response.sendRedirect(request.getContextPath() + "/fees");
        }
    }
}
