<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Exam Schedule" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Exams - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem; flex-wrap: wrap; gap: 1rem;" class="animate-fade-in">
                <div>
                    <h1 style="font-size: 1.6rem; font-weight: 800; color: var(--text-main); margin: 0;">Exam Schedule</h1>
                    <p style="color: var(--text-muted); margin-top: 0.3rem;">Manage and view all scheduled exams</p>
                </div>
                <a href="${pageContext.request.contextPath}/exams/add" class="btn btn-primary" style="width: auto;">
                    <i class='bx bx-plus'></i> Schedule Exam
                </a>
            </div>

            <div class="card animate-fade-in">
                <div class="card-header">
                    <div class="card-title"><i class='bx bx-book-open' style="margin-right: 0.5rem;"></i>Scheduled Exams</div>
                </div>

                <c:if test="${empty listExams}">
                    <div class="empty-state">
                        <div class="empty-icon"><i class='bx bx-calendar-x'></i></div>
                        <h3>No exams scheduled</h3>
                        <p>No exams have been scheduled yet. Click the button above to schedule one.</p>
                        <a href="${pageContext.request.contextPath}/exams/add" class="btn btn-primary" style="width: auto; margin-top: 1rem;">Schedule Exam</a>
                    </div>
                </c:if>

                <c:if test="${not empty listExams}">
                    <div class="table-responsive">
                        <table>
                            <thead>
                                <tr>
                                    <th>#</th>
                                    <th>Exam Name</th>
                                    <th>Type</th>
                                    <th>Class</th>
                                    <th>Date</th>
                                    <th>Max Marks</th>
                                    <th>Created By</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="exam" items="${listExams}" varStatus="status">
                                    <tr>
                                        <td><strong>${status.count}</strong></td>
                                        <td><span style="font-weight: 600; color: var(--text-main);">${exam.examName}</span></td>
                                        <td>
                                            <span class="badge" style="
                                                background: ${exam.examType == 'Final' ? 'rgba(239,68,68,0.12)' : exam.examType == 'Midterm' ? 'rgba(245,158,11,0.12)' : 'rgba(99,102,241,0.12)'};
                                                color: ${exam.examType == 'Final' ? 'var(--danger)' : exam.examType == 'Midterm' ? '#f59e0b' : 'var(--primary-light)'};
                                            ">${exam.examType}</span>
                                        </td>
                                        <td><span class="badge" style="background: rgba(79,70,229,0.1); color: var(--primary-color);">${exam.className}</span></td>
                                        <td><fmt:formatDate pattern="dd MMM yyyy" value="${exam.examDate}" /></td>
                                        <td><strong><fmt:formatNumber value="${exam.maxMarks}" type="number" maxFractionDigits="0"/></strong></td>
                                        <td style="color: var(--text-muted); font-size: 0.85rem;">${exam.createdBy}</td>
                                        <td>
                                            <div class="action-btns">
                                                <a href="${pageContext.request.contextPath}/exams/edit?id=${exam.examId}" class="btn-icon btn-edit" title="Edit Exam"><i class='bx bx-edit-alt'></i></a>
                                                <a href="${pageContext.request.contextPath}/exams/delete?id=${exam.examId}" class="btn-icon btn-delete" title="Delete Exam"
                                                   onclick="return confirm('Delete exam: ${exam.examName}? This cannot be undone.')"><i class='bx bx-trash'></i></a>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:if>
            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>
