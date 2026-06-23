<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${empty exam ? 'Schedule Exam' : 'Edit Exam'}" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${empty exam ? 'Schedule Exam' : 'Edit Exam'} - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            <div style="display: flex; align-items: center; gap: 1rem; margin-bottom: 2rem;" class="animate-fade-in">
                <a href="${pageContext.request.contextPath}/exams" class="btn-icon" title="Back to Exams" style="background: var(--bg-card); color: var(--text-muted);">
                    <i class='bx bx-arrow-back'></i>
                </a>
                <div>
                    <h1 style="font-size: 1.6rem; font-weight: 800; color: var(--text-main); margin: 0;">
                        ${empty exam ? 'Schedule New Exam' : 'Edit Exam'}
                    </h1>
                    <p style="color: var(--text-muted); margin-top: 0.3rem;">
                        ${empty exam ? 'Add a new exam to the schedule' : 'Update exam details'}
                    </p>
                </div>
            </div>

            <div class="card animate-fade-in" style="max-width: 680px;">
                <div class="card-header">
                    <div class="card-title">
                        <i class='bx ${empty exam ? "bx-plus-circle" : "bx-edit"}' style="margin-right: 0.5rem;"></i>
                        Exam Details
                    </div>
                </div>

                <form action="${pageContext.request.contextPath}${empty exam ? '/exams/insert' : '/exams/update'}" method="post" id="examForm">
                    <c:if test="${not empty exam}">
                        <input type="hidden" name="examId" value="${exam.examId}">
                    </c:if>

                    <div style="padding: 1.5rem; display: grid; grid-template-columns: 1fr 1fr; gap: 1.25rem;">

                        <div class="form-group" style="grid-column: 1 / -1;">
                            <label for="examName">Exam Name <span style="color: var(--danger);">*</span></label>
                            <input type="text" id="examName" name="examName" class="form-control"
                                   value="${exam.examName}" required placeholder="e.g., Mathematics Final Exam" />
                        </div>

                        <div class="form-group">
                            <label for="examType">Exam Type <span style="color: var(--danger);">*</span></label>
                            <select id="examType" name="examType" class="form-control" required>
                                <option value="">Select Type</option>
                                <c:forEach var="type" items="${['Unit Test', 'Midterm', 'Final', 'Quiz', 'Practical']}">
                                    <option value="${type}" ${exam.examType == type ? 'selected' : ''}>${type}</option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="form-group">
                            <label for="className">Class <span style="color: var(--danger);">*</span></label>
                            <select id="className" name="className" class="form-control" required>
                                <option value="">Select Class</option>
                                <c:forEach var="cls" items="${classList}">
                                    <option value="${cls}" ${exam.className == cls ? 'selected' : ''}>${cls}</option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="form-group">
                            <label for="examDate">Exam Date <span style="color: var(--danger);">*</span></label>
                            <input type="date" id="examDate" name="examDate" class="form-control"
                                   value="<fmt:formatDate pattern='yyyy-MM-dd' value='${exam.examDate}' />" required />
                        </div>

                        <div class="form-group">
                            <label for="maxMarks">Maximum Marks <span style="color: var(--danger);">*</span></label>
                            <input type="number" id="maxMarks" name="maxMarks" class="form-control"
                                   value="${exam.maxMarks}" required min="1" max="1000" step="1" placeholder="e.g., 100" />
                        </div>

                    </div>

                    <div class="form-actions" style="padding: 1.25rem 1.5rem; border-top: 1px solid var(--border-soft);">
                        <a href="${pageContext.request.contextPath}/exams" class="btn btn-secondary">Cancel</a>
                        <button type="submit" class="btn btn-primary" style="width: auto;">
                            <i class='bx ${empty exam ? "bx-calendar-plus" : "bx-save"}'></i>
                            ${empty exam ? 'Schedule Exam' : 'Save Changes'}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>
