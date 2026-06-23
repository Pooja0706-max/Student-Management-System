<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${mark != null ? 'Edit Marks' : 'Add Marks'}" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${pageTitle} - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            <div style="margin-bottom: 2rem;">
                <a href="${pageContext.request.contextPath}/marks" class="btn btn-secondary" style="width: auto;"><i class='bx bx-left-arrow-alt'></i> Back to Directory</a>
            </div>

            <div class="card animate-fade-in form-card" style="max-width: 600px; margin: 0 auto;">
                <div class="card-header">
                    <div class="card-title">${pageTitle}</div>
                </div>
                <div class="card-body" style="padding: 2rem;">
                    <form action="${pageContext.request.contextPath}/marks/${mark != null ? 'update' : 'insert'}" method="post">
                        
                        <c:if test="${mark != null}">
                            <input type="hidden" name="markId" value="${mark.markId}">
                        </c:if>

                        <div class="form-group">
                            <label for="studentId">Student</label>
                            <select id="studentId" name="studentId" class="form-control" required <c:if test="${mark != null}">disabled</c:if>>
                                <option value="">Select Student</option>
                                <c:forEach var="student" items="${listStudents}">
                                    <option value="${student.studentId}" <c:if test="${mark != null && mark.studentId == student.studentId}">selected</c:if>>
                                        ${student.studentId} - ${student.name}
                                    </option>
                                </c:forEach>
                            </select>
                            <c:if test="${mark != null}">
                                <input type="hidden" name="studentId" value="${mark.studentId}">
                            </c:if>
                        </div>
                        
                        <div class="form-row">
                            <div class="form-group">
                                <label for="subject">Subject</label>
                                <input type="text" id="subject" name="subject" class="form-control" value="${mark != null ? mark.subject : ''}" required placeholder="E.g. Mathematics">
                            </div>
                            <div class="form-group">
                                <label for="examType">Exam Type</label>
                                <select id="examType" name="examType" class="form-control" required>
                                    <option value="Unit Test" <c:if test="${mark != null && mark.examType == 'Unit Test'}">selected</c:if>>Unit Test</option>
                                    <option value="Mid-Term" <c:if test="${mark != null && mark.examType == 'Mid-Term'}">selected</c:if>>Mid-Term</option>
                                    <option value="Final" <c:if test="${mark != null && mark.examType == 'Final'}">selected</c:if>>Final</option>
                                    <option value="Assignment" <c:if test="${mark != null && mark.examType == 'Assignment'}">selected</c:if>>Assignment</option>
                                    <option value="Other" <c:if test="${mark != null && mark.examType == 'Other'}">selected</c:if>>Other</option>
                                </select>
                            </div>
                        </div>
                        
                        <div class="form-row">
                            <div class="form-group">
                                <label for="maxMarks">Max Marks</label>
                                <input type="number" id="maxMarks" name="maxMarks" class="form-control" value="${mark != null ? mark.maxMarks : '100'}" required min="1" step="0.5">
                            </div>
                            <div class="form-group">
                                <label for="marks">Marks Obtained</label>
                                <input type="number" id="marks" name="marks" class="form-control" value="${mark != null ? mark.marks : ''}" required min="0" step="0.01">
                            </div>
                        </div>

                        <div class="form-group">
                            <label for="examDate">Exam Date</label>
                            <input type="date" id="examDate" name="examDate" class="form-control" value="${mark != null ? mark.examDate : ''}">
                        </div>

                        <div class="form-actions" style="margin-top: 1.5rem; padding-top: 1.5rem; border-top: 1px solid var(--border-dark);">
                            <a href="${pageContext.request.contextPath}/marks" class="btn btn-secondary" style="padding: 0.75rem 1.5rem; border-radius: 8px;">Cancel</a>
                            <button type="submit" class="btn btn-primary" style="width: auto;">Save Marks</button>
                        </div>
                    </form>
                </div>
            </div>

        </div>
    </div>
    <script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>
