package model;

import java.sql.Date;

public class StudentFee {
    private String studentId;
    private String studentName;
    private String className;
    private double totalFee;
    private double paidFee;
    private double pendingFee;
    private Date dueDate;
    private String academicYear;

    public StudentFee() {}

    public StudentFee(String studentId, String studentName, String className,
                      double totalFee, double paidFee, double pendingFee) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.className = className;
        this.totalFee = totalFee;
        this.paidFee = paidFee;
        this.pendingFee = pendingFee;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public double getTotalFee() { return totalFee; }
    public void setTotalFee(double totalFee) { this.totalFee = totalFee; }

    public double getPaidFee() { return paidFee; }
    public void setPaidFee(double paidFee) { this.paidFee = paidFee; }

    public double getPendingFee() { return pendingFee; }
    public void setPendingFee(double pendingFee) { this.pendingFee = pendingFee; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    /** Computed payment status label */
    public String getPaymentStatus() {
        if (pendingFee <= 0) return "Paid";
        if (paidFee > 0) return "Partial";
        return "Pending";
    }
}
