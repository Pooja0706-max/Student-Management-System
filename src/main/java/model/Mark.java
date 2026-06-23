package model;

import java.sql.Date;

public class Mark {
    private int markId;
    private String studentId;
    private String studentName; // transient, for display
    private Integer examId;
    private String subject;
    private String examType; // Unit Test | Mid-Term | Final | Assignment | Other
    private double maxMarks;
    private double marks;
    private Date examDate;

    public Mark() {}

    public Mark(int markId, String studentId, String subject, double marks) {
        this.markId = markId;
        this.studentId = studentId;
        this.subject = subject;
        this.marks = marks;
        this.maxMarks = 100.0;
        this.examType = "Unit Test";
    }

    public int getMarkId() { return markId; }
    public void setMarkId(int markId) { this.markId = markId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public Integer getExamId() { return examId; }
    public void setExamId(Integer examId) { this.examId = examId; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getExamType() { return examType; }
    public void setExamType(String examType) { this.examType = examType; }

    public double getMaxMarks() { return maxMarks; }
    public void setMaxMarks(double maxMarks) { this.maxMarks = maxMarks; }

    public double getMarks() { return marks; }
    public void setMarks(double marks) { this.marks = marks; }

    public Date getExamDate() { return examDate; }
    public void setExamDate(Date examDate) { this.examDate = examDate; }

    /** Computed percentage for this mark entry */
    public double getPercentage() {
        if (maxMarks <= 0) return 0;
        return (marks / maxMarks) * 100.0;
    }
}
