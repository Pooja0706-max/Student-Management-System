<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Reports" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Reports - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
    <style>
        .report-grid {
            display: grid; grid-template-columns: repeat(auto-fit, minmax(280px, 1fr)); gap: 1.25rem; margin-bottom: 2rem;
        }
        .report-action-card {
            background: var(--bg-card); border: 1px solid var(--border-soft); border-radius: 14px;
            padding: 1.5rem; display: flex; flex-direction: column; gap: 0.8rem;
            transition: transform 0.2s, box-shadow 0.2s;
        }
        .report-action-card:hover { transform: translateY(-3px); box-shadow: 0 8px 28px rgba(0,0,0,0.25); }
        .report-icon {
            width: 48px; height: 48px; border-radius: 12px;
            display: flex; align-items: center; justify-content: center; font-size: 1.5rem;
        }
        .report-card-title { font-size: 1rem; font-weight: 700; color: var(--text-main); }
        .report-card-desc  { font-size: 0.82rem; color: var(--text-muted); line-height: 1.5; }
        .report-card-btns  { display: flex; gap: 8px; margin-top: 0.5rem; flex-wrap: wrap; }
        .export-btn {
            display: inline-flex; align-items: center; gap: 6px;
            padding: 0.45rem 0.9rem; border-radius: 8px; font-size: 0.82rem; font-weight: 600;
            text-decoration: none; transition: opacity 0.15s;
        }
        .export-btn:hover { opacity: 0.8; }
        .btn-pdf   { background: rgba(239,68,68,0.12);  color: var(--danger); }
        .btn-excel { background: rgba(34,197,94,0.12);  color: var(--success); }
        .divider { border: none; border-top: 1px solid var(--border-soft); margin: 0.5rem 0; }
    </style>
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            <div style="margin-bottom: 2rem;" class="animate-fade-in">
                <h1 style="font-size: 1.6rem; font-weight: 800; color: var(--text-main); margin: 0;">Reports &amp; Exports</h1>
                <p style="color: var(--text-muted); margin-top: 0.3rem;">Generate and download reports in PDF or Excel format</p>
            </div>

            <%-- Quick Export Cards --%>
            <div class="report-grid animate-fade-in">

                <div class="report-action-card">
                    <div class="report-icon" style="background: rgba(99,102,241,0.12); color: var(--primary-light);">
                        <i class='bx bx-user'></i>
                    </div>
                    <div class="report-card-title">Student Roster</div>
                    <div class="report-card-desc">Complete list of all students with class, roll number, and status.</div>
                    <hr class="divider">
                    <div class="report-card-btns">
                        <a class="export-btn btn-pdf" href="${pageContext.request.contextPath}/reports?type=students&format=pdf">
                            <i class='bx bxs-file-pdf'></i> PDF
                        </a>
                        <a class="export-btn btn-excel" href="${pageContext.request.contextPath}/reports?type=students&format=excel">
                            <i class='bx bxs-file-json'></i> Excel
                        </a>
                    </div>
                </div>

                <div class="report-action-card">
                    <div class="report-icon" style="background: rgba(34,197,94,0.12); color: var(--success);">
                        <i class='bx bx-calendar-check'></i>
                    </div>
                    <div class="report-card-title">Attendance Report</div>
                    <div class="report-card-desc">Monthly or full attendance records for all assigned classes.</div>
                    <hr class="divider">
                    <div class="report-card-btns">
                        <a class="export-btn btn-pdf" href="${pageContext.request.contextPath}/attendance/export?format=pdf">
                            <i class='bx bxs-file-pdf'></i> PDF
                        </a>
                        <a class="export-btn btn-excel" href="${pageContext.request.contextPath}/attendance/export?format=excel">
                            <i class='bx bxs-file-json'></i> Excel
                        </a>
                    </div>
                </div>

                <div class="report-action-card">
                    <div class="report-icon" style="background: rgba(245,158,11,0.12); color: #f59e0b;">
                        <i class='bx bx-edit'></i>
                    </div>
                    <div class="report-card-title">Marks / Grades Report</div>
                    <div class="report-card-desc">Academic marks, exam-wise breakdown and class averages.</div>
                    <hr class="divider">
                    <div class="report-card-btns">
                        <a class="export-btn btn-pdf" href="${pageContext.request.contextPath}/marks/export?format=pdf">
                            <i class='bx bxs-file-pdf'></i> PDF
                        </a>
                        <a class="export-btn btn-excel" href="${pageContext.request.contextPath}/marks/export?format=excel">
                            <i class='bx bxs-file-json'></i> Excel
                        </a>
                    </div>
                </div>

                <div class="report-action-card">
                    <div class="report-icon" style="background: rgba(239,68,68,0.12); color: var(--danger);">
                        <i class='bx bx-money'></i>
                    </div>
                    <div class="report-card-title">Fee Collection Report</div>
                    <div class="report-card-desc">Summary of total fees, paid, and outstanding amounts by class.</div>
                    <hr class="divider">
                    <div class="report-card-btns">
                        <a class="export-btn btn-pdf" href="${pageContext.request.contextPath}/fees/export?format=pdf">
                            <i class='bx bxs-file-pdf'></i> PDF
                        </a>
                        <a class="export-btn btn-excel" href="${pageContext.request.contextPath}/fees/export?format=excel">
                            <i class='bx bxs-file-json'></i> Excel
                        </a>
                    </div>
                </div>

            </div>

            <%-- Individual Student Report Card --%>
            <div class="card animate-fade-in">
                <div class="card-header">
                    <div class="card-title"><i class='bx bx-file' style="margin-right: 0.5rem;"></i>Individual Student Report</div>
                </div>
                <div style="padding: 1.5rem;">
                    <form action="${pageContext.request.contextPath}/reports" method="get"
                          style="display: flex; gap: 1rem; align-items: flex-end; flex-wrap: wrap; max-width: 560px;">
                        <div class="form-group" style="margin-bottom: 0; flex: 1; min-width: 180px;">
                            <label for="studentId">Student ID</label>
                            <input type="text" id="studentId" name="studentId" class="form-control"
                                   value="${searchedStudentId}" placeholder="e.g. S1001" />
                        </div>
                        <button type="submit" class="btn btn-primary" style="width: auto; white-space: nowrap;">
                            <i class='bx bx-search'></i> Generate Report
                        </button>
                    </form>
                </div>

                <c:if test="${not empty errorMessage}">
                    <div style="margin: 0 1.5rem 1.5rem; padding: 0.9rem 1rem; border-radius: 10px;
                                color: var(--danger); background: rgba(239,68,68,0.1); border: 1px solid rgba(239,68,68,0.2);
                                display: flex; align-items: center; gap: 8px;">
                        <i class='bx bxs-error-circle'></i> ${errorMessage}
                    </div>
                </c:if>

                <c:if test="${not empty searchedStudentId && empty errorMessage}">
                    <%-- Summary Stats --%>
                    <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: 1rem; margin: 0 1.5rem 1.5rem;">
                        <div class="stat-card" style="margin: 0;">
                            <div class="stat-info">
                                <h3>Average Score</h3>
                                <h2>
                                    <c:choose>
                                        <c:when test="${not empty percentage}">
                                            <fmt:formatNumber value="${percentage}" type="number" maxFractionDigits="1"/>%
                                        </c:when>
                                        <c:otherwise>N/A</c:otherwise>
                                    </c:choose>
                                </h2>
                            </div>
                            <div class="stat-icon" style="background: var(--primary-color); color: #fff;">
                                <i class='bx bx-line-chart' style="font-size: 1.4rem;"></i>
                            </div>
                        </div>
                        <div class="stat-card" style="margin: 0;">
                            <div class="stat-info">
                                <h3>Overall Grade</h3>
                                <h2>${not empty grade ? grade : 'N/A'}</h2>
                            </div>
                            <div class="stat-icon" style="background: #f59e0b; color: #fff;">
                                <i class='bx bxs-trophy' style="font-size: 1.4rem;"></i>
                            </div>
                        </div>
                    </div>

                    <%-- Download report card --%>
                    <div style="margin: 0 1.5rem 1.5rem; display: flex; gap: 10px;">
                        <a class="export-btn btn-pdf" style="font-size: 0.88rem; padding: 0.55rem 1.1rem;"
                           href="${pageContext.request.contextPath}/marks/report-card?studentId=${searchedStudentId}">
                            <i class='bx bxs-file-pdf'></i> Download PDF Report Card
                        </a>
                    </div>

                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1.5rem; margin: 0 1.5rem 1.5rem;">
                        <%-- Marks Table --%>
                        <div>
                            <div style="font-size: 0.82rem; font-weight: 700; color: var(--text-muted); text-transform: uppercase; letter-spacing: 0.06em; margin-bottom: 0.6rem;">
                                Academic Marks
                            </div>
                            <div class="table-responsive" style="border-radius: 10px;">
                                <table>
                                    <thead>
                                        <tr>
                                            <th>Subject</th>
                                            <th>Score</th>
                                            <th>%</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="mark" items="${studentMarks}">
                                            <tr>
                                                <td>${mark.subject}</td>
                                                <td><strong><fmt:formatNumber value="${mark.marks}" maxFractionDigits="1"/>/<fmt:formatNumber value="${mark.maxMarks}" maxFractionDigits="0"/></strong></td>
                                                <td>
                                                    <span class="badge ${mark.percentage >= 40 ? 'badge-success' : 'badge-danger'}">
                                                        <fmt:formatNumber value="${mark.percentage}" maxFractionDigits="1"/>%
                                                    </span>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                        <c:if test="${empty studentMarks}">
                                            <tr><td colspan="3" style="text-align:center; padding: 1.5rem; color: var(--text-muted);">No marks found.</td></tr>
                                        </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>

                        <%-- Attendance Table --%>
                        <div>
                            <div style="font-size: 0.82rem; font-weight: 700; color: var(--text-muted); text-transform: uppercase; letter-spacing: 0.06em; margin-bottom: 0.6rem;">
                                Recent Attendance
                            </div>
                            <div class="table-responsive" style="border-radius: 10px;">
                                <table>
                                    <thead>
                                        <tr>
                                            <th>Date</th>
                                            <th>Subject</th>
                                            <th>Status</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="att" items="${studentAttendance}" end="10">
                                            <tr>
                                                <td style="font-size: 0.82rem;"><fmt:formatDate pattern="dd MMM" value="${att.attendanceDate}" /></td>
                                                <td style="font-size: 0.85rem;">${att.subject}</td>
                                                <td>
                                                    <span class="badge ${att.status == 'Present' ? 'badge-success' : 'badge-danger'}" style="font-size: 0.72rem;">
                                                        ${att.status}
                                                    </span>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                        <c:if test="${empty studentAttendance}">
                                            <tr><td colspan="3" style="text-align:center; padding: 1.5rem; color: var(--text-muted);">No records found.</td></tr>
                                        </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </c:if>
            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>
