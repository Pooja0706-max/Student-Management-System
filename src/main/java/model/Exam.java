package model;

import java.sql.Date;
import java.sql.Timestamp;

public class Exam {
    private int examId;
    private String examName;
    private String examType; // Unit Test | Mid-Term | Final | Assignment | Other
    private String className;
    private Date examDate;
    private double maxMarks;
    private String createdBy;
    private Timestamp createdAt;

    public Exam() {}

    public int getExamId() { return examId; }
    public void setExamId(int examId) { this.examId = examId; }

    public String getExamName() { return examName; }
    public void setExamName(String examName) { this.examName = examName; }

    public String getExamType() { return examType; }
    public void setExamType(String examType) { this.examType = examType; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public Date getExamDate() { return examDate; }
    public void setExamDate(Date examDate) { this.examDate = examDate; }

    public double getMaxMarks() { return maxMarks; }
    public void setMaxMarks(double maxMarks) { this.maxMarks = maxMarks; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
