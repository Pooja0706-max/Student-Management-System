<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Teacher Management" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Teachers - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
    <style>
        .teacher-avatar {
            width: 38px; height: 38px; border-radius: 50%;
            background: var(--primary-color); color: #fff;
            display: flex; align-items: center; justify-content: center;
            font-weight: 700; font-size: 1rem; flex-shrink: 0;
            overflow: hidden;
        }
        .teacher-avatar img { width: 100%; height: 100%; object-fit: cover; }
        .teacher-info { display: flex; align-items: center; gap: 0.75rem; }
        .class-pills { display: flex; gap: 4px; flex-wrap: wrap; }
        .class-pill {
            background: rgba(79,70,229,0.1); color: var(--primary-light);
            padding: 2px 8px; border-radius: 12px; font-size: 0.75rem; font-weight: 600;
        }
    </style>
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem; flex-wrap: wrap; gap: 1rem;" class="animate-fade-in">
                <div>
                    <h1 style="font-size: 1.6rem; font-weight: 800; color: var(--text-main); margin: 0;">Teacher Directory</h1>
                    <p style="color: var(--text-muted); margin-top: 0.3rem;">Manage teacher accounts and class assignments</p>
                </div>
                <a href="${pageContext.request.contextPath}/teachers/add" class="btn btn-primary" style="width: auto;">
                    <i class='bx bx-plus'></i> Add Teacher
                </a>
            </div>

            <div class="card animate-fade-in">
                <div class="card-header">
                    <div class="card-title"><i class='bx bx-chalkboard' style="margin-right: 0.5rem;"></i>All Teachers</div>
                    <span style="font-size: 0.82rem; color: var(--text-muted);">${listTeachers.size()} teachers</span>
                </div>

                <c:if test="${empty listTeachers}">
                    <div class="empty-state">
                        <div class="empty-icon"><i class='bx bx-chalkboard'></i></div>
                        <h3>No teachers found</h3>
                        <p>Get started by adding a teacher profile to manage student access.</p>
                        <a href="${pageContext.request.contextPath}/teachers/add" class="btn btn-primary" style="width: auto; margin-top: 1rem;">
                            <i class='bx bx-plus'></i> Add First Teacher
                        </a>
                    </div>
                </c:if>

                <c:if test="${not empty listTeachers}">
                    <div class="table-responsive">
                        <table>
                            <thead>
                                <tr>
                                    <th>Teacher</th>
                                    <th>Username</th>
                                    <th>Contact</th>
                                    <th>Subject</th>
                                    <th>Assigned Classes</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="teacher" items="${listTeachers}">
                                    <tr>
                                        <td>
                                            <div class="teacher-info">
                                                <div class="teacher-avatar">
                                                    <c:choose>
                                                        <c:when test="${not empty teacher.profilePhoto}">
                                                            <img src="${pageContext.request.contextPath}/uploads/${teacher.profilePhoto}" alt="${teacher.name}" />
                                                        </c:when>
                                                        <c:otherwise>
                                                            ${teacher.name.substring(0,1).toUpperCase()}
                                                        </c:otherwise>
                                                    </c:choose>
                                                </div>
                                                <div>
                                                    <div style="font-weight: 700; color: var(--text-main);">${teacher.name}</div>
                                                    <c:if test="${not empty teacher.qualification}">
                                                        <div style="font-size: 0.78rem; color: var(--text-muted);">${teacher.qualification}</div>
                                                    </c:if>
                                                </div>
                                            </div>
                                        </td>
                                        <td>
                                            <span style="font-family: monospace; font-size: 0.88rem; background: var(--bg-main); padding: 2px 8px; border-radius: 6px;">
                                                ${teacher.username}
                                            </span>
                                        </td>
                                        <td>
                                            <c:if test="${not empty teacher.email}">
                                                <div style="font-size: 0.85rem;">${teacher.email}</div>
                                            </c:if>
                                            <c:if test="${not empty teacher.phone}">
                                                <div style="font-size: 0.78rem; color: var(--text-muted);">${teacher.phone}</div>
                                            </c:if>
                                        </td>
                                        <td>${teacher.subject}</td>
                                        <td>
                                            <div class="class-pills">
                                                <c:forEach var="cls" items="${teacher.effectiveClasses}">
                                                    <span class="class-pill">${cls}</span>
                                                </c:forEach>
                                                <c:if test="${empty teacher.effectiveClasses}">
                                                    <span style="color: var(--text-muted); font-size: 0.82rem;">—</span>
                                                </c:if>
                                            </div>
                                        </td>
                                        <td>
                                            <div class="action-btns">
                                                <a href="${pageContext.request.contextPath}/teachers/edit?id=${teacher.id}" class="btn-icon btn-edit" title="Edit Teacher"><i class='bx bx-edit-alt'></i></a>
                                                <a href="${pageContext.request.contextPath}/teachers/delete?id=${teacher.id}" class="btn-icon btn-delete" title="Delete Teacher"
                                                   onclick="return confirm('Delete teacher ${teacher.name}? This cannot be undone.')"><i class='bx bx-trash'></i></a>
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
