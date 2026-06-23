package util;

import model.Attendance;
import model.Mark;
import model.Student;
import model.StudentFee;

import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class ExcelReportUtil {

    // ─── Attendance Excel ─────────────────────────────────────────────────────

    public static void generateAttendanceExcel(HttpServletResponse response,
                                                String className,
                                                List<Attendance> records,
                                                Map<String, Double> percentages)
            throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=attendance_" + className + ".xlsx");

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Attendance");

            // Header row style
            XSSFCellStyle headerStyle = createHeaderStyle(wb);
            XSSFCellStyle altStyle    = createAltStyle(wb);
            XSSFCellStyle normalStyle = createNormalStyle(wb);

            // Title
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Attendance Report — Class: " + className);
            XSSFCellStyle titleStyle = wb.createCellStyle();
            XSSFFont titleFont = wb.createFont();
            titleFont.setBold(true); titleFont.setFontHeightInPoints((short)14);
            titleFont.setColor(new XSSFColor(new byte[]{(byte)99,(byte)102,(byte)241}, null));
            titleStyle.setFont(titleFont);
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));

            // Column headers
            Row header = sheet.createRow(1);
            String[] cols = {"Student ID", "Student Name", "Date", "Subject", "Status"};
            for (int i = 0; i < cols.length; i++) {
                Cell c = header.createCell(i);
                c.setCellValue(cols[i]);
                c.setCellStyle(headerStyle);
            }

            // Data rows
            int rowIdx = 2;
            for (Attendance a : records) {
                Row row = sheet.createRow(rowIdx);
                XSSFCellStyle style = (rowIdx % 2 == 0) ? normalStyle : altStyle;
                setCell(row, 0, a.getStudentId(), style);
                setCell(row, 1, a.getStudentName() != null ? a.getStudentName() : a.getStudentId(), style);
                setCell(row, 2, a.getAttendanceDate() != null ? a.getAttendanceDate().toString() : "", style);
                setCell(row, 3, a.getSubject(), style);
                setCell(row, 4, a.getStatus(), style);
                rowIdx++;
            }

            // Percentage summary sheet
            if (percentages != null && !percentages.isEmpty()) {
                XSSFSheet pctSheet = wb.createSheet("Attendance %");
                Row ph = pctSheet.createRow(0);
                setCell(ph, 0, "Student ID", headerStyle);
                setCell(ph, 1, "Attendance %", headerStyle);
                int pr = 1;
                for (Map.Entry<String, Double> entry : percentages.entrySet()) {
                    Row pRow = pctSheet.createRow(pr++);
                    setCell(pRow, 0, entry.getKey(), normalStyle);
                    setCell(pRow, 1, String.format("%.1f%%", entry.getValue()), normalStyle);
                }
                pctSheet.autoSizeColumn(0); pctSheet.autoSizeColumn(1);
            }

            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);
            wb.write(response.getOutputStream());
        }
    }

    // ─── Marks Excel ──────────────────────────────────────────────────────────

    public static void generateMarksExcel(HttpServletResponse response,
                                           String className,
                                           List<Mark> marks) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=marks_" + className + ".xlsx");

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Marks");
            XSSFCellStyle headerStyle = createHeaderStyle(wb);
            XSSFCellStyle normalStyle = createNormalStyle(wb);
            XSSFCellStyle altStyle    = createAltStyle(wb);

            Row header = sheet.createRow(0);
            String[] cols = {"Student ID", "Student Name", "Subject", "Exam Type", "Max Marks", "Marks", "Percentage"};
            for (int i = 0; i < cols.length; i++) {
                Cell c = header.createCell(i);
                c.setCellValue(cols[i]);
                c.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (Mark m : marks) {
                Row row = sheet.createRow(rowIdx);
                XSSFCellStyle style = (rowIdx % 2 == 0) ? altStyle : normalStyle;
                setCell(row, 0, m.getStudentId(), style);
                setCell(row, 1, m.getStudentName() != null ? m.getStudentName() : "", style);
                setCell(row, 2, m.getSubject(), style);
                setCell(row, 3, m.getExamType() != null ? m.getExamType() : "General", style);
                setCell(row, 4, String.format("%.0f", m.getMaxMarks()), style);
                setCell(row, 5, String.format("%.0f", m.getMarks()), style);
                setCell(row, 6, String.format("%.1f%%", m.getPercentage()), style);
                rowIdx++;
            }

            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);
            wb.write(response.getOutputStream());
        }
    }

    // ─── Fee Excel ────────────────────────────────────────────────────────────

    public static void generateFeeExcel(HttpServletResponse response,
                                         String label,
                                         List<StudentFee> fees) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=fees_" + label + ".xlsx");

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Fee Summary");
            XSSFCellStyle headerStyle = createHeaderStyle(wb);
            XSSFCellStyle normalStyle = createNormalStyle(wb);
            XSSFCellStyle altStyle    = createAltStyle(wb);

            Row header = sheet.createRow(0);
            String[] cols = {"Student ID", "Name", "Class", "Total Fee", "Paid", "Pending", "Status", "Due Date"};
            for (int i = 0; i < cols.length; i++) {
                Cell c = header.createCell(i);
                c.setCellValue(cols[i]);
                c.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (StudentFee sf : fees) {
                Row row = sheet.createRow(rowIdx);
                XSSFCellStyle style = (rowIdx % 2 == 0) ? altStyle : normalStyle;
                setCell(row, 0, sf.getStudentId(), style);
                setCell(row, 1, sf.getStudentName(), style);
                setCell(row, 2, sf.getClassName(), style);
                setCell(row, 3, String.format("%.2f", sf.getTotalFee()), style);
                setCell(row, 4, String.format("%.2f", sf.getPaidFee()), style);
                setCell(row, 5, String.format("%.2f", sf.getPendingFee()), style);
                setCell(row, 6, sf.getPaymentStatus(), style);
                setCell(row, 7, sf.getDueDate() != null ? sf.getDueDate().toString() : "-", style);
                rowIdx++;
            }

            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);
            wb.write(response.getOutputStream());
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private static void setCell(Row row, int col, String val, CellStyle style) {
        Cell c = row.createCell(col);
        c.setCellValue(val != null ? val : "");
        c.setCellStyle(style);
    }

    private static XSSFCellStyle createHeaderStyle(XSSFWorkbook wb) {
        XSSFCellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(new XSSFColor(new byte[]{(byte)99,(byte)102,(byte)241}, null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        XSSFFont font = wb.createFont();
        font.setBold(true); font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private static XSSFCellStyle createNormalStyle(XSSFWorkbook wb) {
        XSSFCellStyle style = wb.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBottomBorderColor(new XSSFColor(new byte[]{(byte)220,(byte)220,(byte)220}, null));
        return style;
    }

    private static XSSFCellStyle createAltStyle(XSSFWorkbook wb) {
        XSSFCellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(new XSSFColor(new byte[]{(byte)245,(byte)245,(byte)250}, null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        return style;
    }

    public static void generateStudentRosterExcel(HttpServletResponse response,
                                                  String title,
                                                  List<Student> students) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=student_roster.xlsx");

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Student Roster");
            XSSFCellStyle headerStyle = createHeaderStyle(wb);
            XSSFCellStyle normalStyle = createNormalStyle(wb);
            XSSFCellStyle altStyle    = createAltStyle(wb);

            Row header = sheet.createRow(0);
            String[] cols = {"Student ID", "Name", "Roll No", "Class / Course", "Email", "Phone", "Status", "Admission Date"};
            for (int i = 0; i < cols.length; i++) {
                Cell c = header.createCell(i);
                c.setCellValue(cols[i]);
                c.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (Student s : students) {
                Row row = sheet.createRow(rowIdx);
                XSSFCellStyle style = (rowIdx % 2 == 0) ? altStyle : normalStyle;
                setCell(row, 0, s.getStudentId(), style);
                setCell(row, 1, s.getName(), style);
                setCell(row, 2, s.getRollNumber() != null ? s.getRollNumber() : "-", style);
                setCell(row, 3, s.getCourse(), style);
                setCell(row, 4, s.getEmail(), style);
                setCell(row, 5, s.getPhone(), style);
                setCell(row, 6, s.getAcademicStatus(), style);
                setCell(row, 7, s.getAdmissionDate() != null ? s.getAdmissionDate().toString() : "-", style);
                rowIdx++;
            }

            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);
            wb.write(response.getOutputStream());
        }
    }
}

