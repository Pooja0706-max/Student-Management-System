<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Academic Marks" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Marks - Student Management System</title>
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
                    <h1 style="font-size: 1.6rem; font-weight: 800; color: var(--text-main); margin: 0;">Marks Directory</h1>
                    <c:if test="${not empty assignedClass}">
                        <p style="color: var(--text-muted); margin-top: 0.3rem;">Assigned Classes: <strong>${assignedClass}</strong></p>
                    </c:if>
                </div>
                <div style="display: flex; gap: 10px; flex-wrap: wrap;">
                    <div class="dropdown" style="position: relative; display: inline-block;">
                        <button class="btn btn-secondary" style="width: auto;"><i class='bx bx-download'></i> Export Class Marks</button>
                        <div class="dropdown-content" style="display: none; position: absolute; background: var(--bg-card); min-width: 160px; box-shadow: 0 8px 16px rgba(0,0,0,0.2); z-index: 10; border-radius: 8px; border: 1px solid var(--border-dark); right: 0;">
                            <a href="${pageContext.request.contextPath}/marks/export?format=pdf" style="color: var(--text-main); padding: 12px 16px; text-decoration: none; display: block; font-size: 0.9rem;"><i class='bx bxs-file-pdf' style="color: var(--danger);"></i> PDF Report</a>
                            <a href="${pageContext.request.contextPath}/marks/export?format=excel" style="color: var(--text-main); padding: 12px 16px; text-decoration: none; display: block; font-size: 0.9rem;"><i class='bx bxs-file-json' style="color: var(--success);"></i> Excel Spreadsheet</a>
                        </div>
                    </div>
                    <a href="${pageContext.request.contextPath}/marks/add" class="btn btn-primary" style="width: auto;"><i class='bx bx-plus'></i> Add Student Marks</a>
                </div>
            </div>

            <div class="card animate-fade-in">
                <div class="card-header">
                    <div class="card-title">Recorded Marks</div>
                </div>
                
                <c:if test="${empty listMarks}">
                    <div class="empty-state">
                        <div class="empty-icon"><i class='bx bx-file-blank'></i></div>
                        <h3>No academic marks recorded</h3>
                        <p>You haven't recorded any marks for students yet. Add marks to start tracking performance.</p>
                        <a href="${pageContext.request.contextPath}/marks/add" class="btn btn-primary" style="width: auto; margin-top: 1rem;">Add Marks</a>
                    </div>
                </c:if>

                <c:if test="${not empty listMarks}">
                    <div class="table-responsive">
                        <table>
                            <thead>
                                <tr>
                                    <th>Student ID</th>
                                    <th>Name</th>
                                    <th>Subject</th>
                                    <th>Exam Type</th>
                                    <th>Exam Date</th>
                                    <th>Score</th>
                                    <th>Percentage</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="mark" items="${listMarks}">
                                    <tr>
                                        <td><strong>${mark.studentId}</strong></td>
                                        <td><span style="font-weight: 600; color: var(--text-main);">${mark.studentName}</span></td>
                                        <td>${mark.subject}</td>
                                        <td><span class="badge" style="background: rgba(99, 102, 241, 0.1); color: var(--primary-light);">${mark.examType}</span></td>
                                        <td><fmt:formatDate pattern="yyyy-MM-dd" value="${mark.examDate}" /></td>
                                        <td>
                                            <span class="badge ${mark.percentage >= 40 ? 'badge-success' : 'badge-danger'}">
                                                <fmt:formatNumber value="${mark.marks}" type="number" maxFractionDigits="1"/> / <fmt:formatNumber value="${mark.maxMarks}" type="number" maxFractionDigits="0"/>
                                            </span>
                                        </td>
                                        <td><strong><fmt:formatNumber value="${mark.percentage}" type="number" maxFractionDigits="1"/>%</strong></td>
                                        <td>
                                            <div class="action-btns">
                                                <a href="${pageContext.request.contextPath}/marks/report-card?studentId=${mark.studentId}" class="btn-icon" title="Download Report Card" style="background: rgba(34, 197, 94, 0.1); color: var(--success);"><i class='bx bxs-file-pdf'></i></a>
                                                <a href="${pageContext.request.contextPath}/marks/edit?id=${mark.markId}" class="btn-icon btn-edit" title="Edit"><i class='bx bx-edit-alt'></i></a>
                                                <a href="${pageContext.request.contextPath}/marks/delete?id=${mark.markId}" class="btn-icon btn-delete" title="Delete" onclick="return confirm('Are you sure you want to delete this mark record?')"><i class='bx bx-trash'></i></a>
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
    <script>
        // Dropdown toggle logic
        document.addEventListener('DOMContentLoaded', () => {
            const dropdown = document.querySelector('.dropdown');
            if (dropdown) {
                const btn = dropdown.querySelector('.btn');
                const content = dropdown.querySelector('.dropdown-content');
                btn.addEventListener('click', (e) => {
                    e.stopPropagation();
                    content.style.display = content.style.display === 'block' ? 'none' : 'block';
                });
                document.addEventListener('click', () => {
                    content.style.display = 'none';
                });
            }
        });
    </script>
</body>
</html>
