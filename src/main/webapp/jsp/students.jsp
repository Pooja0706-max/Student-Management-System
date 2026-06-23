<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Student Management" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Students - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            <div class="card animate-fade-in">
                <div class="card-header" style="flex-wrap: wrap; gap: 1rem;">
                    <div class="card-title">Student Directory
                        <c:if test="${not empty assignedClass}">
                            <span class="badge" style="background: rgba(79, 70, 229, 0.15); color: var(--primary-color); margin-left: 0.5rem; font-size: 0.8rem;">${assignedClass}</span>
                        </c:if>
                    </div>
                    <div style="display: flex; gap: 10px; flex-wrap: wrap; align-items: center; width: 100%; justify-content: space-between;">
                        <form action="${pageContext.request.contextPath}/students" method="get" style="display: flex; gap: 10px; flex-wrap: wrap; align-items: center;">
                            <!-- Search -->
                            <input type="text" name="search" class="form-control" placeholder="Search student by name/ID..." value="${param.search}" style="width: 220px; padding: 0.5rem 1rem;">
                            
                            <!-- Class Filter (only for admin or if allClasses exists) -->
                            <c:if test="${sessionScope.admin != null}">
                                <select name="classFilter" class="form-control" style="width: auto; padding: 0.5rem 1rem;">
                                    <option value="">All Classes</option>
                                    <c:forEach var="cls" items="${allClasses}">
                                        <option value="${cls}" <c:if test="${param.classFilter == cls}">selected</c:if>>${cls}</option>
                                    </c:forEach>
                                </select>
                            </c:if>
                            
                            <!-- Status Filter -->
                            <select name="statusFilter" class="form-control" style="width: auto; padding: 0.5rem 1rem;">
                                <option value="">All Statuses</option>
                                <option value="Active" <c:if test="${param.statusFilter == 'Active'}">selected</c:if>>Active</option>
                                <option value="Inactive" <c:if test="${param.statusFilter == 'Inactive'}">selected</c:if>>Inactive</option>
                            </select>
                            
                            <button type="submit" class="btn btn-secondary" style="width: auto;"><i class='bx bx-filter-alt'></i> Filter</button>
                            <a href="${pageContext.request.contextPath}/students" class="btn btn-secondary" style="width: auto; padding: 0.6rem 1rem;">Clear</a>
                        </form>
                        <a href="${pageContext.request.contextPath}/students/add" class="btn btn-primary" style="width: auto;"><i class='bx bx-user-plus'></i> Add New Student</a>
                    </div>
                </div>
                
                <c:if test="${empty listStudents}">
                    <div class="empty-state">
                        <div class="empty-icon"><i class='bx bx-user-x'></i></div>
                        <h3>No students found</h3>
                        <p>No student matches your search or filter selection.</p>
                        <a href="${pageContext.request.contextPath}/students/add" class="btn btn-primary" style="width: auto; margin-top: 1rem;">Add New Student</a>
                    </div>
                </c:if>

                <c:if test="${not empty listStudents}">
                    <div class="table-responsive">
                        <table>
                            <thead>
                                <tr>
                                    <th>Photo</th>
                                    <th>Roll No</th>
                                    <th>Student ID</th>
                                    <th>Name</th>
                                    <th>Email</th>
                                    <th>Class</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="student" items="${listStudents}">
                                    <tr>
                                        <td>
                                            <div style="width: 42px; height: 42px; border-radius: 50%; overflow: hidden; background: rgba(255,255,255,0.05); display: flex; align-items: center; justify-content: center; border: 1px solid var(--border-dark);">
                                                <c:choose>
                                                    <c:when test="${not empty student.profilePhoto}">
                                                        <img src="${pageContext.request.contextPath}/${student.profilePhoto}" alt="Avatar" style="width: 100%; height: 100%; object-fit: cover;">
                                                    </c:when>
                                                    <c:otherwise>
                                                        <i class='bx bx-user' style="font-size: 1.5rem; color: var(--text-muted);"></i>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </td>
                                        <td><strong>${not empty student.rollNumber ? student.rollNumber : '-'}</strong></td>
                                        <td><span class="badge" style="background: rgba(255,255,255,0.05);">${student.studentId}</span></td>
                                        <td><span style="font-weight: 600; color: var(--text-main);">${student.name}</span></td>
                                        <td>${student.email}</td>
                                        <td><span class="badge" style="background: rgba(99, 102, 241, 0.1); color: var(--primary-light);">${student.course}</span></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${student.academicStatus == 'Active'}">
                                                    <span class="badge badge-success" style="background: rgba(34, 197, 94, 0.15); color: var(--success);">Active</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-danger" style="background: rgba(239, 68, 68, 0.15); color: var(--danger);">Inactive</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <div class="action-btns">
                                                <a href="${pageContext.request.contextPath}/students/profile?id=${student.studentId}" class="btn-icon btn-edit" title="View Profile" style="background: rgba(99, 102, 241, 0.1); color: var(--primary-light);"><i class='bx bx-show-alt'></i></a>
                                                <a href="${pageContext.request.contextPath}/students/edit?id=${student.studentId}" class="btn-icon btn-edit" title="Edit"><i class='bx bx-edit-alt'></i></a>
                                                <a href="${pageContext.request.contextPath}/students/delete?id=${student.studentId}" class="btn-icon btn-delete" title="Delete" onclick="return confirm('Are you sure you want to delete this student?')"><i class='bx bx-trash'></i></a>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>

                    <!-- Pagination Controls -->
                    <c:if test="${totalPages > 1}">
                        <div style="display: flex; justify-content: space-between; align-items: center; padding: 1.5rem; background: var(--bg-card); border-top: 1px solid var(--border-dark); border-radius: 0 0 12px 12px; flex-wrap: wrap; gap: 1rem;">
                            <span style="font-size: 0.9rem; color: var(--text-muted);">Showing page <strong>${currentPage}</strong> of <strong>${totalPages}</strong> (${totalRecords} total students)</span>
                            <div style="display: flex; gap: 5px;">
                                <c:if test="${currentPage > 1}">
                                    <a href="${pageContext.request.contextPath}/students?page=${currentPage - 1}&search=${param.search}&classFilter=${param.classFilter}&statusFilter=${param.statusFilter}" class="btn btn-secondary" style="width: auto; padding: 0.4rem 0.8rem; font-size: 0.85rem;"><i class='bx bx-chevron-left'></i> Prev</a>
                                </c:if>
                                <c:forEach var="p" begin="1" end="${totalPages}">
                                    <a href="${pageContext.request.contextPath}/students?page=${p}&search=${param.search}&classFilter=${param.classFilter}&statusFilter=${param.statusFilter}" class="btn ${p == currentPage ? 'btn-primary' : 'btn-secondary'}" style="width: auto; padding: 0.4rem 0.8rem; font-size: 0.85rem;">${p}</a>
                                </c:forEach>
                                <c:if test="${currentPage < totalPages}">
                                    <a href="${pageContext.request.contextPath}/students?page=${currentPage + 1}&search=${param.search}&classFilter=${param.classFilter}&statusFilter=${param.statusFilter}" class="btn btn-secondary" style="width: auto; padding: 0.4rem 0.8rem; font-size: 0.85rem;">Next <i class='bx bx-chevron-right'></i></a>
                                </c:if>
                            </div>
                        </div>
                    </c:if>
                </c:if>
            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/script.js"></script>
    <c:if test="${not empty message}">
        <script>
            document.addEventListener('DOMContentLoaded', () => {
                showToast("${message}");
            });
        </script>
    </c:if>
</body>
</html>
