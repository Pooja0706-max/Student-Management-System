<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${attendance != null ? 'Edit Attendance' : 'Mark Attendance'}" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${pageTitle} - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <div class="content-wrapper">
            
            <div class="card animate-fade-in form-card" style="max-width: 600px;">
                <div class="card-header">
                    <div class="card-title">${pageTitle}</div>
                </div>
                <div class="card-body" style="padding: 2rem;">
                    <form action="${pageContext.request.contextPath}/attendance/${attendance != null ? 'update' : 'insert'}" method="post">
                        
                        <c:if test="${attendance != null}">
                            <input type="hidden" name="attendanceId" value="${attendance.attendanceId}">
                        </c:if>

                        <div class="form-group">
                            <label for="studentId">Student</label>
                            <select id="studentId" name="studentId" class="form-control" required <c:if test="${attendance != null}">disabled</c:if>>
                                <option value="">Select Student</option>
                                <c:forEach var="student" items="${listStudents}">
                                    <option value="${student.studentId}" <c:if test="${attendance != null && attendance.studentId == student.studentId}">selected</c:if>>
                                        ${student.studentId} - ${student.name}
                                    </option>
                                </c:forEach>
                            </select>
                            <c:if test="${attendance != null}">
                                <input type="hidden" name="studentId" value="${attendance.studentId}">
                            </c:if>
                        </div>
                        
                        <div class="form-group">
                            <label for="attendanceDate">Date</label>
                            <input type="date" id="attendanceDate" name="attendanceDate" class="form-control" value="${attendance != null ? attendance.attendanceDate : ''}" required <c:if test="${attendance != null}">readonly style="background-color: #e9ecef;"</c:if>>
                        </div>
                        
                        <div class="form-group">
                            <label for="subject">Subject</label>
                            <select id="subject" name="subject" class="form-control" required <c:if test="${attendance != null}">disabled</c:if>>
                                <option value="Mathematics" <c:if test="${attendance != null && attendance.subject == 'Mathematics'}">selected</c:if>>Mathematics</option>
                                <option value="Science" <c:if test="${attendance != null && attendance.subject == 'Science'}">selected</c:if>>Science</option>
                                <option value="English" <c:if test="${attendance != null && attendance.subject == 'English'}">selected</c:if>>English</option>
                                <option value="History" <c:if test="${attendance != null && attendance.subject == 'History'}">selected</c:if>>History</option>
                                <option value="Computer Science" <c:if test="${attendance != null && attendance.subject == 'Computer Science'}">selected</c:if>>Computer Science</option>
                                <option value="General" <c:if test="${attendance != null && (attendance.subject == 'General' || empty attendance.subject)}">selected</c:if>>General</option>
                            </select>
                            <c:if test="${attendance != null}">
                                <input type="hidden" name="subject" value="${attendance.subject}">
                            </c:if>
                        </div>
                        <div class="form-group">
                            <label for="status">Status</label>
                            <select id="status" name="status" class="form-control" required>
                                <option value="Present" <c:if test="${attendance != null && attendance.status == 'Present'}">selected</c:if>>Present</option>
                                <option value="Absent" <c:if test="${attendance != null && attendance.status == 'Absent'}">selected</c:if>>Absent</option>
                                <option value="Leave" <c:if test="${attendance != null && attendance.status == 'Leave'}">selected</c:if>>Leave</option>
                            </select>
                        </div>

                        <div class="form-actions">
                            <a href="${pageContext.request.contextPath}/attendance" class="btn btn-secondary" style="padding: 0.75rem 1.5rem; border-radius: 8px;">Cancel</a>
                            <button type="submit" class="btn btn-primary" style="width: auto;">Save Record</button>
                        </div>
                    </form>
                </div>
            </div>

        </div>
    </div>
    <script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>