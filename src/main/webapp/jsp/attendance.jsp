<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Attendance Logs" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Attendance - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            <c:if test="${not empty sessionScope.message}">
                <div class="alert alert-success animate-fade-in" style="margin-bottom: 2rem; border-radius: 12px; display: flex; align-items: center; gap: 10px;">
                    <i class='bx bxs-check-circle' style="font-size: 1.2rem;"></i> ${sessionScope.message}
                </div>
                <c:remove var="message" scope="session" />
            </c:if>

            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem;" class="animate-fade-in">
                <h1 style="font-size: 1.6rem; font-weight: 800; color: var(--text-main); margin: 0;">Attendance Registry</h1>
                <div style="display: flex; gap: 10px;">
                    <a href="${pageContext.request.contextPath}/attendance/monthly-report" class="btn btn-secondary" style="width: auto;"><i class='bx bx-bar-chart-alt-2'></i> View Monthly Reports & Exports</a>
                </div>
            </div>

            <form action="${pageContext.request.contextPath}/attendance/bulk-insert" method="post" id="bulkAttendanceForm">
                
                <div class="card animate-fade-in" style="margin-bottom: 2rem;">
                    <div class="card-body" style="padding: 1.5rem; display: flex; justify-content: space-between; align-items: center; background: var(--bg-card); flex-wrap: wrap; gap: 1rem;">
                        <div style="display: flex; align-items: center; gap: 1.5rem; flex-wrap: wrap;">
                            <div style="display: flex; align-items: center; gap: 0.5rem;">
                                <label for="attendanceDate" style="font-weight: 600; margin-bottom: 0;">Date:</label>
                                <input type="date" id="attendanceDate" name="attendanceDate" class="form-control" style="width: auto; padding: 0.5rem 1rem;" required>
                            </div>
                            <div style="display: flex; align-items: center; gap: 0.5rem;">
                                <label for="subject" style="font-weight: 600; margin-bottom: 0;">Subject:</label>
                                <select id="subject" name="subject" class="form-control" style="width: auto; padding: 0.5rem 1rem;" required>
                                    <option value="Mathematics">Mathematics</option>
                                    <option value="Science">Science</option>
                                    <option value="English">English</option>
                                    <option value="History">History</option>
                                    <option value="Computer Science">Computer Science</option>
                                    <option value="General" selected>General</option>
                                </select>
                            </div>
                        </div>
                        <button type="submit" class="btn btn-primary" style="width: auto;"><i class='bx bx-save'></i> Save Attendance Log</button>
                    </div>
                </div>

                <div class="card animate-fade-in">
                    <div class="card-header">
                        <div class="card-title">Mark Attendance
                            <c:if test="${not empty assignedClass}">
                                <span class="badge" style="background: rgba(79, 70, 229, 0.15); color: var(--primary-color); margin-left: 0.5rem; font-size: 0.8rem;">${assignedClass}</span>
                            </c:if>
                        </div>
                    </div>
                    
                    <div class="table-responsive">
                        <table>
                            <thead>
                                <tr>
                                    <th>Student ID</th>
                                    <th>Name</th>
                                    <th>Class / Course</th>
                                    <th>Status</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="student" items="${listStudents}">
                                    <tr>
                                        <td><strong>${student.studentId}</strong></td>
                                        <td>${student.name}</td>
                                        <td><span class="badge" style="background: rgba(99, 102, 241, 0.1); color: var(--primary-light);">${student.course}</span></td>
                                        <td>
                                            <input type="hidden" name="studentId" value="${student.studentId}">
                                            <div style="display: flex; gap: 1.5rem;">
                                                <label style="cursor: pointer; display: flex; align-items: center; gap: 0.5rem;">
                                                    <input type="radio" name="status_${student.studentId}" value="Present" checked> 
                                                    <span style="font-weight: 500; color: var(--success);">Present</span>
                                                </label>
                                                <label style="cursor: pointer; display: flex; align-items: center; gap: 0.5rem;">
                                                    <input type="radio" name="status_${student.studentId}" value="Absent"> 
                                                    <span style="font-weight: 500; color: var(--danger);">Absent</span>
                                                </label>
                                                <label style="cursor: pointer; display: flex; align-items: center; gap: 0.5rem;">
                                                    <input type="radio" name="status_${student.studentId}" value="Leave"> 
                                                    <span style="font-weight: 500; color: var(--warning);">Leave</span>
                                                </label>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty listStudents}">
                                    <tr>
                                        <td colspan="4" style="text-align:center; padding: 3rem;">
                                            <div class="empty-state">
                                                <div class="empty-icon"><i class='bx bx-user-x'></i></div>
                                                <h3>No students found</h3>
                                                <p>You need to add students before marking attendance.</p>
                                                <a href="${pageContext.request.contextPath}/students" class="btn btn-primary" style="width: auto; margin-top: 1rem;">Manage Students</a>
                                            </div>
                                        </td>
                                    </tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </form>
        </div>
    </div>
    
    <script src="${pageContext.request.contextPath}/js/script.js"></script>
    <script>
        document.addEventListener('DOMContentLoaded', () => {
            const dateInput = document.getElementById('attendanceDate');
            if (dateInput && !dateInput.value) {
                const today = new Date().toISOString().split('T')[0];
                dateInput.value = today;
            }
        });
    </script>
</body>
</html>
