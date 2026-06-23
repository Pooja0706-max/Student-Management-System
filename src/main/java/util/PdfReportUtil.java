package util;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.*;
import model.Attendance;
import model.FeePayment;
import model.Mark;
import model.Student;
import model.StudentFee;

import jakarta.servlet.http.HttpServletResponse;
import java.awt.Color;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class PdfReportUtil {

    private static final Color PRIMARY_COLOR = new Color(99, 102, 241);
    private static final Color HEADER_BG     = new Color(30, 30, 47);
    private static final Color ROW_ALT       = new Color(245, 245, 250);

    // ─── Report Card ────────────────────────────────────────────────────────────

    public static void generateReportCard(HttpServletResponse response,
                                          Student student,
                                          Map<String, List<Mark>> reportData,
                                          double attendancePct) throws DocumentException, IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=report_card_" + student.getStudentId() + ".pdf");

        Document doc = new Document(PageSize.A4, 50, 50, 60, 50);
        PdfWriter.getInstance(doc, response.getOutputStream());
        doc.open();

        // Title
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, PRIMARY_COLOR);
        Font subFont   = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, Color.DARK_GRAY);
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.DARK_GRAY);
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

        Paragraph title = new Paragraph("STUDENT REPORT CARD", titleFont);
        title.setAlignment(Element.ALIGN_CENTER); doc.add(title);
        doc.add(new Paragraph("Student Management System", subFont) {{ setAlignment(Element.ALIGN_CENTER); }});
        doc.add(Chunk.NEWLINE);

        // Student details table
        PdfPTable infoTable = new PdfPTable(4);
        infoTable.setWidthPercentage(100);
        addInfoCell(infoTable, "Student ID", student.getStudentId(), labelFont, valueFont);
        addInfoCell(infoTable, "Name", student.getName(), labelFont, valueFont);
        addInfoCell(infoTable, "Class", student.getCourse(), labelFont, valueFont);
        addInfoCell(infoTable, "Roll No", student.getRollNumber() != null ? student.getRollNumber() : "-", labelFont, valueFont);
        addInfoCell(infoTable, "Gender", student.getGender(), labelFont, valueFont);
        addInfoCell(infoTable, "DOB", student.getDob() != null ? student.getDob().toString() : "-", labelFont, valueFont);
        addInfoCell(infoTable, "Attendance", String.format("%.1f%%", attendancePct), labelFont, valueFont);
        addInfoCell(infoTable, "Status", student.getAcademicStatus() != null ? student.getAcademicStatus() : "Active", labelFont, valueFont);
        doc.add(infoTable);
        doc.add(Chunk.NEWLINE);

        // Marks per exam type
        double grandTotal = 0, grandMax = 0;
        for (Map.Entry<String, List<Mark>> entry : reportData.entrySet()) {
            String examType = entry.getKey();
            List<Mark> marks = entry.getValue();

            Paragraph examHeader = new Paragraph(examType, subFont);
            examHeader.setSpacingBefore(10);
            doc.add(examHeader);

            PdfPTable marksTable = new PdfPTable(4);
            marksTable.setWidthPercentage(100);
            marksTable.setWidths(new float[]{3f, 1.5f, 1.5f, 1.5f});

            String[] headers = {"Subject", "Max Marks", "Marks Obtained", "Percentage"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE)));
                cell.setBackgroundColor(PRIMARY_COLOR);
                cell.setPadding(6);
                marksTable.addCell(cell);
            }

            double total = 0, max = 0;
            boolean alt = false;
            for (Mark m : marks) {
                Color bg = alt ? ROW_ALT : Color.WHITE; alt = !alt;
                addMarkCell(marksTable, m.getSubject(), bg, valueFont);
                addMarkCell(marksTable, String.format("%.0f", m.getMaxMarks()), bg, valueFont);
                addMarkCell(marksTable, String.format("%.0f", m.getMarks()), bg, valueFont);
                addMarkCell(marksTable, String.format("%.1f%%", m.getPercentage()), bg, valueFont);
                total += m.getMarks(); max += m.getMaxMarks();
            }
            grandTotal += total; grandMax += max;

            // Sub-total row
            PdfPCell subtotalLabel = new PdfPCell(new Phrase("Total", labelFont));
            subtotalLabel.setBackgroundColor(ROW_ALT); subtotalLabel.setPadding(5);
            marksTable.addCell(subtotalLabel);
            PdfPCell subtotalMax = new PdfPCell(new Phrase(String.format("%.0f", max), labelFont));
            subtotalMax.setBackgroundColor(ROW_ALT); subtotalMax.setPadding(5); marksTable.addCell(subtotalMax);
            PdfPCell subtotalObt = new PdfPCell(new Phrase(String.format("%.0f", total), labelFont));
            subtotalObt.setBackgroundColor(ROW_ALT); subtotalObt.setPadding(5); marksTable.addCell(subtotalObt);
            double pct = max > 0 ? (total / max) * 100 : 0;
            PdfPCell subtotalPct = new PdfPCell(new Phrase(String.format("%.1f%%", pct), labelFont));
            subtotalPct.setBackgroundColor(ROW_ALT); subtotalPct.setPadding(5); marksTable.addCell(subtotalPct);

            doc.add(marksTable);
        }

        // Grand summary
        doc.add(Chunk.NEWLINE);
        double overallPct = grandMax > 0 ? (grandTotal / grandMax) * 100 : 0;
        String grade = calcGrade(overallPct);
        String remarks = calcRemarks(overallPct);

        PdfPTable summary = new PdfPTable(4);
        summary.setWidthPercentage(60);
        summary.setHorizontalAlignment(Element.ALIGN_RIGHT);
        addInfoCell(summary, "Grand Total", String.format("%.0f / %.0f", grandTotal, grandMax), labelFont, valueFont);
        addInfoCell(summary, "Overall %", String.format("%.2f%%", overallPct), labelFont, valueFont);
        addInfoCell(summary, "Grade", grade, labelFont, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, PRIMARY_COLOR));
        addInfoCell(summary, "Remarks", remarks, labelFont, valueFont);
        doc.add(summary);

        doc.add(Chunk.NEWLINE);
        doc.add(new Paragraph("Class Teacher's Signature: ______________________                   Principal's Signature: ______________________",
                FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY)));

        doc.close();
    }

    // ─── Attendance Report ───────────────────────────────────────────────────────

    public static void generateAttendancePdf(HttpServletResponse response,
                                              String className, String period,
                                              List<Attendance> records,
                                              Map<String, Double> percentages) throws DocumentException, IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=attendance_" + className + "_" + period + ".pdf");

        Document doc = new Document(PageSize.A4.rotate(), 40, 40, 50, 40);
        PdfWriter.getInstance(doc, response.getOutputStream());
        doc.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, PRIMARY_COLOR);
        Font subFont   = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.DARK_GRAY);
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);

        doc.add(new Paragraph("Attendance Report — Class: " + className, titleFont));
        doc.add(new Paragraph("Period: " + period, subFont));
        doc.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.5f, 3f, 2f, 1.5f, 1.5f});
        String[] headers = {"Student ID", "Student Name", "Date", "Subject", "Status"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, labelFont));
            cell.setBackgroundColor(PRIMARY_COLOR); cell.setPadding(6); table.addCell(cell);
        }
        boolean alt = false;
        for (Attendance a : records) {
            Color bg = alt ? ROW_ALT : Color.WHITE; alt = !alt;
            addMarkCell(table, a.getStudentId(), bg, valueFont);
            addMarkCell(table, a.getStudentName() != null ? a.getStudentName() : a.getStudentId(), bg, valueFont);
            addMarkCell(table, a.getAttendanceDate() != null ? a.getAttendanceDate().toString() : "", bg, valueFont);
            addMarkCell(table, a.getSubject(), bg, valueFont);
            Color statusColor = "Present".equals(a.getStatus()) ? new Color(22,163,74) :
                                "Absent".equals(a.getStatus()) ? new Color(220,38,38) : new Color(245,158,11);
            PdfPCell sc = new PdfPCell(new Phrase(a.getStatus(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, statusColor)));
            sc.setBackgroundColor(bg); sc.setPadding(5); table.addCell(sc);
        }
        doc.add(table);
        doc.close();
    }

    // ─── Marks PDF Report ──────────────────────────────────────────────────────────

    public static void generateMarksPdf(HttpServletResponse response,
                                        String className,
                                        List<Mark> marks) throws DocumentException, IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=marks_" + className + ".pdf");

        Document doc = new Document(PageSize.A4, 40, 40, 50, 40);
        PdfWriter.getInstance(doc, response.getOutputStream());
        doc.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, PRIMARY_COLOR);
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);

        doc.add(new Paragraph("Academic Marks Report — Class: " + className, titleFont));
        doc.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.5f, 2.5f, 2f, 1.5f, 1.2f, 1.2f, 1.2f});
        String[] headers = {"Student ID", "Student Name", "Subject", "Exam Type", "Max Marks", "Marks", "%"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, labelFont));
            cell.setBackgroundColor(PRIMARY_COLOR); cell.setPadding(6); table.addCell(cell);
        }
        boolean alt = false;
        for (Mark m : marks) {
            Color bg = alt ? ROW_ALT : Color.WHITE; alt = !alt;
            addMarkCell(table, m.getStudentId(), bg, valueFont);
            addMarkCell(table, m.getStudentName() != null ? m.getStudentName() : m.getStudentId(), bg, valueFont);
            addMarkCell(table, m.getSubject(), bg, valueFont);
            addMarkCell(table, m.getExamType() != null ? m.getExamType() : "Unit Test", bg, valueFont);
            addMarkCell(table, String.format("%.0f", m.getMaxMarks()), bg, valueFont);
            addMarkCell(table, String.format("%.0f", m.getMarks()), bg, valueFont);
            addMarkCell(table, String.format("%.1f%%", m.getPercentage()), bg, valueFont);
        }
        doc.add(table);
        doc.close();
    }

    // ─── Fee Receipt ────────────────────────────────────────────────────────────

    public static void generateFeeReceipt(HttpServletResponse response,
                                           FeePayment payment, StudentFee feeSummary) throws DocumentException, IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=receipt_" + payment.getPaymentId() + ".pdf");

        Document doc = new Document(new Rectangle(400, 550), 30, 30, 40, 30);
        PdfWriter.getInstance(doc, response.getOutputStream());
        doc.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, PRIMARY_COLOR);
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.DARK_GRAY);
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

        Paragraph title = new Paragraph("FEE RECEIPT", titleFont);
        title.setAlignment(Element.ALIGN_CENTER); doc.add(title);
        doc.add(new Paragraph("Student Management System", FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY)) {{ setAlignment(Element.ALIGN_CENTER); }});
        doc.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        addInfoCell(table, "Receipt No.", "#" + payment.getPaymentId(), labelFont, valueFont);
        addInfoCell(table, "Payment Date", payment.getPaymentDate() != null ? payment.getPaymentDate().toString() : "-", labelFont, valueFont);
        addInfoCell(table, "Student ID", payment.getStudentId(), labelFont, valueFont);
        addInfoCell(table, "Student Name", feeSummary != null ? feeSummary.getStudentName() : "-", labelFont, valueFont);
        addInfoCell(table, "Class", feeSummary != null ? feeSummary.getClassName() : "-", labelFont, valueFont);
        addInfoCell(table, "Payment Method", payment.getPaymentMethod(), labelFont, valueFont);
        addInfoCell(table, "Amount Paid", String.format("₹ %.2f", payment.getAmountPaid()), labelFont, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(22,163,74)));
        addInfoCell(table, "Remaining Balance", feeSummary != null ? String.format("₹ %.2f", feeSummary.getPendingFee()) : "-", labelFont, valueFont);
        if (payment.getRemarks() != null && !payment.getRemarks().isEmpty())
            addInfoCell(table, "Remarks", payment.getRemarks(), labelFont, valueFont);
        doc.add(table);

        doc.add(Chunk.NEWLINE);
        doc.add(new Paragraph("Authorized Signature: ______________________",
                FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY)));
        doc.close();
    }

    // ─── Fee PDF Report ──────────────────────────────────────────────────────────

    public static void generateFeePdf(HttpServletResponse response,
                                      String label,
                                      List<StudentFee> fees) throws DocumentException, IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=fees_" + label + ".pdf");

        Document doc = new Document(PageSize.A4.rotate(), 40, 40, 50, 40);
        PdfWriter.getInstance(doc, response.getOutputStream());
        doc.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, PRIMARY_COLOR);
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);

        doc.add(new Paragraph("Fees Report — " + label, titleFont));
        doc.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(8);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.5f, 2.5f, 1.2f, 1.2f, 1.2f, 1.2f, 1.2f, 1.5f});
        String[] headers = {"Student ID", "Student Name", "Class", "Total Fee", "Paid", "Pending", "Status", "Due Date"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, labelFont));
            cell.setBackgroundColor(PRIMARY_COLOR); cell.setPadding(6); table.addCell(cell);
        }
        boolean alt = false;
        for (StudentFee sf : fees) {
            Color bg = alt ? ROW_ALT : Color.WHITE; alt = !alt;
            addMarkCell(table, sf.getStudentId(), bg, valueFont);
            addMarkCell(table, sf.getStudentName(), bg, valueFont);
            addMarkCell(table, sf.getClassName(), bg, valueFont);
            addMarkCell(table, String.format("₹%.2f", sf.getTotalFee()), bg, valueFont);
            addMarkCell(table, String.format("₹%.2f", sf.getPaidFee()), bg, valueFont);
            addMarkCell(table, String.format("₹%.2f", sf.getPendingFee()), bg, valueFont);
            addMarkCell(table, sf.getPaymentStatus(), bg, valueFont);
            addMarkCell(table, sf.getDueDate() != null ? sf.getDueDate().toString() : "-", bg, valueFont);
        }
        doc.add(table);
        doc.close();
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────────

    private static void addInfoCell(PdfPTable t, String label, String value, Font lf, Font vf) {
        PdfPCell lc = new PdfPCell(new Phrase(label, lf));
        lc.setBorderColor(Color.LIGHT_GRAY); lc.setPadding(5); t.addCell(lc);
        PdfPCell vc = new PdfPCell(new Phrase(value != null ? value : "-", vf));
        vc.setBorderColor(Color.LIGHT_GRAY); vc.setPadding(5); t.addCell(vc);
    }

    private static void addMarkCell(PdfPTable t, String val, Color bg, Font f) {
        PdfPCell c = new PdfPCell(new Phrase(val != null ? val : "-", f));
        c.setBackgroundColor(bg); c.setPadding(5); t.addCell(c);
    }

    private static String calcGrade(double pct) {
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B";
        if (pct >= 60) return "C";
        if (pct >= 50) return "D";
        return "F";
    }

    private static String calcRemarks(double pct) {
        if (pct >= 90) return "Outstanding";
        if (pct >= 80) return "Excellent";
        if (pct >= 70) return "Good";
        if (pct >= 60) return "Satisfactory";
        if (pct >= 50) return "Needs Improvement";
        return "Fail";
    }

    public static void generateStudentRosterPdf(HttpServletResponse response,
                                                String title,
                                                List<Student> students) throws DocumentException, IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=student_roster.pdf");

        Document doc = new Document(PageSize.A4.rotate(), 40, 40, 50, 40);
        PdfWriter.getInstance(doc, response.getOutputStream());
        doc.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, PRIMARY_COLOR);
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);

        doc.add(new Paragraph(title, titleFont));
        doc.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.5f, 2.5f, 1.2f, 1.5f, 2.5f, 1.5f, 1.2f});
        String[] headers = {"Student ID", "Student Name", "Roll No", "Class / Course", "Email", "Phone", "Status"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, labelFont));
            cell.setBackgroundColor(PRIMARY_COLOR); cell.setPadding(6); table.addCell(cell);
        }
        boolean alt = false;
        for (Student s : students) {
            Color bg = alt ? ROW_ALT : Color.WHITE; alt = !alt;
            addMarkCell(table, s.getStudentId(), bg, valueFont);
            addMarkCell(table, s.getName(), bg, valueFont);
            addMarkCell(table, s.getRollNumber() != null ? s.getRollNumber() : "-", bg, valueFont);
            addMarkCell(table, s.getCourse(), bg, valueFont);
            addMarkCell(table, s.getEmail(), bg, valueFont);
            addMarkCell(table, s.getPhone(), bg, valueFont);
            Color statusColor = "Active".equalsIgnoreCase(s.getAcademicStatus()) ? new Color(22,163,74) : new Color(220,38,38);
            PdfPCell sc = new PdfPCell(new Phrase(s.getAcademicStatus(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, statusColor)));
            sc.setBackgroundColor(bg); sc.setPadding(5); table.addCell(sc);
        }
        doc.add(table);
        doc.close();
    }
}

