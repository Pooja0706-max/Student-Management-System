<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Dashboard" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <!-- Boxicons -->
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            
            <c:set var="currentUser" value="${sessionScope.admin != null ? sessionScope.admin.username : (sessionScope.teacher != null ? sessionScope.teacher.name : 'User')}" />
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem;" class="animate-fade-in">
                <div>
                    <h1 style="font-size: 1.8rem; font-weight: 800; color: var(--text-main); letter-spacing: -0.5px;">Welcome back, ${currentUser}!</h1>
                    <c:if test="${sessionScope.teacher != null}">
                        <p style="color: var(--text-muted); margin-top: 0.3rem;">
                            Assigned Classes: 
                            <strong>
                                <c:forEach var="cls" items="${assignedClasses}" varStatus="status">
                                    ${cls}${not status.last ? ', ' : ''}
                                </c:forEach>
                            </strong>
                        </p>
                    </c:if>
                </div>
                <div style="display: flex; gap: 1rem;">
                    <c:if test="${sessionScope.admin != null}">
                        <a href="${pageContext.request.contextPath}/students/add" class="btn btn-primary" style="width: auto;"><i class='bx bx-user-plus'></i> New Student</a>
                    </c:if>
                    <a href="${pageContext.request.contextPath}/attendance" class="btn btn-secondary" style="width: auto;"><i class='bx bx-calendar-check'></i> Mark Attendance</a>
                </div>
            </div>

            <!-- Dashboard Stats Row -->
            <div class="dashboard-cards animate-fade-in" style="animation-delay: 0.1s;">
                <div class="stat-card">
                    <div class="stat-info">
                        <h3>Students</h3>
                        <h2>${totalStudents}</h2>
                    </div>
                    <div class="stat-icon" style="background: var(--primary-light); color: #fff;">
                        <i class='bx bxs-graduation' style="font-size: 1.5rem;"></i>
                    </div>
                </div>
                
                <c:choose>
                    <c:when test="${sessionScope.admin != null}">
                        <div class="stat-card">
                            <div class="stat-info">
                                <h3>Total Classes</h3>
                                <h2>${totalClasses}</h2>
                            </div>
                            <div class="stat-icon" style="background: var(--success); color: #fff;">
                                <i class='bx bx-building' style="font-size: 1.5rem;"></i>
                            </div>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="stat-card">
                            <div class="stat-info">
                                <h3>Assigned Classes</h3>
                                <h2>${assignedClasses.size()}</h2>
                            </div>
                            <div class="stat-icon" style="background: var(--success); color: #fff;">
                                <i class='bx bx-building' style="font-size: 1.5rem;"></i>
                            </div>
                        </div>
                    </c:otherwise>
                </c:choose>
                
                <div class="stat-card">
                    <div class="stat-info">
                        <h3>Avg Marks</h3>
                        <h2>${averageMarks}%</h2>
                    </div>
                    <div class="stat-icon" style="background: var(--warning); color: #fff;">
                        <i class='bx bx-line-chart' style="font-size: 1.5rem;"></i>
                    </div>
                </div>
                
                <div class="stat-card">
                    <div class="stat-info">
                        <h3>Pending Fees</h3>
                        <h2>${pendingFees}</h2>
                    </div>
                    <div class="stat-icon" style="background: var(--danger); color: #fff;">
                        <i class='bx bx-credit-card-front' style="font-size: 1.5rem;"></i>
                    </div>
                </div>
            </div>

            <div class="form-row animate-fade-in" style="animation-delay: 0.2s; display: grid; grid-template-columns: 2fr 1fr; gap: 2rem; margin-top: 2rem;">
                
                <!-- Left Main Section -->
                <div>
                    <!-- Teacher View: Today's Attendance Summaries -->
                    <c:if test="${sessionScope.teacher != null}">
                        <div class="card" style="margin-bottom: 2rem;">
                            <div class="card-header">
                                <div class="card-title">Today's Attendance Summaries</div>
                            </div>
                            <div class="card-body" style="padding: 1.5rem;">
                                <c:forEach var="entry" items="${todaySummaries}">
                                    <div style="margin-bottom: 1.5rem; border-bottom: 1px solid rgba(255,255,255,0.05); padding-bottom: 1rem;">
                                        <h4 style="margin-bottom: 0.8rem; color: var(--text-main); font-size: 1.1rem;">Class: <span style="color: var(--primary-light);">${entry.key}</span></h4>
                                        <div style="display: flex; gap: 1.5rem;">
                                            <div style="background: rgba(34, 197, 94, 0.1); border: 1px solid rgba(34, 197, 94, 0.2); padding: 0.8rem 1.2rem; border-radius: 8px; flex: 1;">
                                                <span style="font-size: 0.85rem; color: var(--success); display: block; font-weight: 500;">Present</span>
                                                <strong style="font-size: 1.4rem; color: var(--success);">${entry.value.present}</strong>
                                            </div>
                                            <div style="background: rgba(239, 68, 68, 0.1); border: 1px solid rgba(239, 68, 68, 0.2); padding: 0.8rem 1.2rem; border-radius: 8px; flex: 1;">
                                                <span style="font-size: 0.85rem; color: var(--danger); display: block; font-weight: 500;">Absent</span>
                                                <strong style="font-size: 1.4rem; color: var(--danger);">${entry.value.absent}</strong>
                                            </div>
                                            <div style="background: rgba(245, 158, 11, 0.1); border: 1px solid rgba(245, 158, 11, 0.2); padding: 0.8rem 1.2rem; border-radius: 8px; flex: 1;">
                                                <span style="font-size: 0.85rem; color: var(--warning); display: block; font-weight: 500;">Leave</span>
                                                <strong style="font-size: 1.4rem; color: var(--warning);">${entry.value.leave}</strong>
                                            </div>
                                        </div>
                                    </div>
                                </c:forEach>
                                <c:if test="${empty todaySummaries}">
                                    <p style="color: var(--text-muted); text-align: center; padding: 1.5rem 0;">No assigned classes to view summaries.</p>
                                </c:if>
                            </div>
                        </div>
                    </c:if>

                    <!-- Admin View: Recent Audit Logs -->
                    <c:if test="${sessionScope.admin != null}">
                        <div class="card" style="margin-bottom: 2rem;">
                            <div class="card-header">
                                <div class="card-title">Recent Audit Logs</div>
                            </div>
                            <div class="table-responsive">
                                <table>
                                    <thead>
                                        <tr>
                                            <th>Timestamp</th>
                                            <th>User</th>
                                            <th>Action</th>
                                            <th>Entity</th>
                                            <th>Details</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="log" items="${recentLogs}">
                                            <tr>
                                                <td style="font-size: 0.85rem;"><fmt:formatDate pattern="yyyy-MM-dd HH:mm:ss" value="${log.logTime}" /></td>
                                                <td><span style="font-weight: 600;">${log.username}</span> <span class="badge" style="background: rgba(255,255,255,0.05); font-size: 0.75rem;">${log.userType}</span></td>
                                                <td><strong style="font-size: 0.85rem; color: var(--primary-light);">${log.action}</strong></td>
                                                <td>${log.entity} <span style="color: var(--text-muted); font-size: 0.8rem;">(#${log.entityId})</span></td>
                                                <td style="font-size: 0.85rem; color: var(--text-muted); max-width: 200px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;">${log.details}</td>
                                            </tr>
                                        </c:forEach>
                                        <c:if test="${empty recentLogs}">
                                            <tr><td colspan="5" style="text-align:center; padding:2rem;">No logs available.</td></tr>
                                        </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </c:if>

                    <!-- Teacher View: Recent Marks -->
                    <c:if test="${sessionScope.teacher != null}">
                        <div class="card">
                            <div class="card-header">
                                <div class="card-title">Recent Marks</div>
                            </div>
                            <div class="table-responsive">
                                <table>
                                    <thead>
                                        <tr>
                                            <th>Student ID</th>
                                            <th>Name</th>
                                            <th>Subject</th>
                                            <th>Exam Type</th>
                                            <th>Marks Obtained</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="m" items="${recentMarks}">
                                            <tr>
                                                <td><strong>${m.studentId}</strong></td>
                                                <td>${m.studentName}</td>
                                                <td>${m.subject}</td>
                                                <td><span class="badge" style="background: rgba(79, 70, 229, 0.1); color: var(--primary-color);">${m.examType}</span></td>
                                                <td><strong style="color: var(--success);">${m.marks}</strong> <span style="color: var(--text-muted); font-size: 0.8rem;">/ ${m.maxMarks}</span></td>
                                            </tr>
                                        </c:forEach>
                                        <c:if test="${empty recentMarks}">
                                            <tr><td colspan="5" style="text-align:center; padding: 2rem;">No marks recorded recently.</td></tr>
                                        </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </c:if>
                </div>

                <!-- Right Sidebar Section -->
                <div>
                    <!-- Active Announcements (Notifications) -->
                    <div class="card" style="margin-bottom: 2rem;">
                        <div class="card-header">
                            <div class="card-title">Announcements</div>
                        </div>
                        <div class="card-body" style="padding: 1.5rem;">
                            <c:forEach var="note" items="${notifications}">
                                <div style="margin-bottom: 1.5rem; background: rgba(255,255,255,0.02); border-left: 3px solid var(--primary-light); padding: 1rem; border-radius: 0 8px 8px 0;">
                                    <h4 style="margin-bottom: 0.3rem; color: var(--text-main); font-size: 0.95rem; font-weight: 700;">${note.title}</h4>
                                    <p style="font-size: 0.85rem; color: var(--text-muted); line-height: 1.4; margin-bottom: 0.5rem;">${note.message}</p>
                                    <span style="font-size: 0.75rem; color: var(--text-muted); display: block; text-align: right;">By: ${note.createdBy} — <fmt:formatDate pattern="MMM dd" value="${note.createdAt}" /></span>
                                </div>
                            </c:forEach>
                            <c:if test="${empty notifications}">
                                <div style="text-align: center; color: var(--text-muted); padding: 2rem 0;">
                                    <i class='bx bx-bell-off' style="font-size: 2rem; color: var(--text-muted); margin-bottom: 0.5rem; display: block;"></i>
                                    No announcements.
                                </div>
                            </c:if>
                        </div>
                    </div>

                    <!-- Quick Links Widget -->
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Quick Actions</div>
                        </div>
                        <div class="card-body" style="padding: 1.5rem;">
                            <div style="display: flex; flex-direction: column; gap: 0.8rem;">
                                <a href="${pageContext.request.contextPath}/students" class="btn btn-secondary" style="justify-content: flex-start; padding: 0.8rem 1rem;"><i class='bx bx-user' style="font-size: 1.2rem;"></i> Students List</a>
                                <a href="${pageContext.request.contextPath}/attendance" class="btn btn-secondary" style="justify-content: flex-start; padding: 0.8rem 1rem;"><i class='bx bx-calendar-check' style="font-size: 1.2rem;"></i> View Attendance</a>
                                <a href="${pageContext.request.contextPath}/marks" class="btn btn-secondary" style="justify-content: flex-start; padding: 0.8rem 1rem;"><i class='bx bx-edit-alt' style="font-size: 1.2rem;"></i> Update Marks</a>
                                <a href="${pageContext.request.contextPath}/exams" class="btn btn-secondary" style="justify-content: flex-start; padding: 0.8rem 1rem;"><i class='bx bx-book-open' style="font-size: 1.2rem;"></i> Class Exams</a>
                                <a href="${pageContext.request.contextPath}/reports" class="btn btn-secondary" style="justify-content: flex-start; padding: 0.8rem 1rem;"><i class='bx bx-line-chart' style="font-size: 1.2rem;"></i> Generate Reports</a>
                                <a href="${pageContext.request.contextPath}/fees" class="btn btn-secondary" style="justify-content: flex-start; padding: 0.8rem 1rem;"><i class='bx bx-money' style="font-size: 1.2rem;"></i> Fees Summary</a>
                                <c:if test="${sessionScope.admin != null}">
                                    <a href="${pageContext.request.contextPath}/teachers" class="btn btn-secondary" style="justify-content: flex-start; padding: 0.8rem 1rem;"><i class='bx bx-chalkboard' style="font-size: 1.2rem;"></i> Manage Teachers</a>
                                    <a href="${pageContext.request.contextPath}/audit-log" class="btn btn-secondary" style="justify-content: flex-start; padding: 0.8rem 1rem;"><i class='bx bx-history' style="font-size: 1.2rem;"></i> View Audit Logs</a>
                                </c:if>
                            </div>
                        </div>
                    </div>
                </div>

            </div>

        </div>
    </div>
    
    <script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>
