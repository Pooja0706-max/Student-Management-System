<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<div class="sidebar" id="sidebar">
    <div class="sidebar-brand">
        <div class="logo-icon"><i class='bx bxs-graduation'></i></div>
        <span class="brand-name">SMS Portal</span>
        <button id="sidebarToggle" class="sidebar-toggle-btn" onclick="toggleSidebar()" style="margin-left: auto;"><i class='bx bx-menu'></i></button>
    </div>
    <ul class="sidebar-nav">
        <li class="nav-item">
            <a href="${pageContext.request.contextPath}/dashboard" class="nav-link ${pageContext.request.servletPath == '/jsp/dashboard.jsp' || pageContext.request.servletPath == '/dashboard' ? 'active' : ''}">
                <i class='bx bx-grid-alt'></i> <span class="nav-text">Dashboard</span>
            </a>
        </li>
        <li class="nav-item">
            <a href="${pageContext.request.contextPath}/students" class="nav-link ${pageContext.request.servletPath.contains('/students') ? 'active' : ''}">
                <i class='bx bx-user'></i> <span class="nav-text">Students</span>
            </a>
        </li>
        <li class="nav-item">
            <a href="${pageContext.request.contextPath}/attendance" class="nav-link ${pageContext.request.servletPath.contains('/attendance') ? 'active' : ''}">
                <i class='bx bx-calendar-check'></i> <span class="nav-text">Attendance</span>
            </a>
        </li>
        <li class="nav-item">
            <a href="${pageContext.request.contextPath}/marks" class="nav-link ${pageContext.request.servletPath.contains('/marks') ? 'active' : ''}">
                <i class='bx bx-edit'></i> <span class="nav-text">Marks</span>
            </a>
        </li>
        <li class="nav-item">
            <a href="${pageContext.request.contextPath}/exams" class="nav-link ${pageContext.request.servletPath.contains('/exams') ? 'active' : ''}">
                <i class='bx bx-book-open'></i> <span class="nav-text">Exams</span>
            </a>
        </li>
        <li class="nav-item">
            <a href="${pageContext.request.contextPath}/fees" class="nav-link ${pageContext.request.servletPath.contains('/fees') ? 'active' : ''}">
                <i class='bx bx-money'></i> <span class="nav-text">Fees</span>
            </a>
        </li>
        <li class="nav-item">
            <a href="${pageContext.request.contextPath}/reports" class="nav-link ${pageContext.request.servletPath.contains('/reports') ? 'active' : ''}">
                <i class='bx bx-line-chart'></i> <span class="nav-text">Reports</span>
            </a>
        </li>
        <li class="nav-item">
            <a href="${pageContext.request.contextPath}/notifications" class="nav-link ${pageContext.request.servletPath.contains('/notifications') ? 'active' : ''}">
                <i class='bx bx-bell'></i> <span class="nav-text">Announcements</span>
            </a>
        </li>
        <c:if test="${sessionScope.admin != null}">
            <li class="nav-item" style="margin-top: 0.5rem; padding-top: 0.5rem; border-top: 1px solid rgba(255,255,255,0.1);">
                <a href="${pageContext.request.contextPath}/teachers" class="nav-link ${pageContext.request.servletPath.contains('/teachers') ? 'active' : ''}">
                    <i class='bx bx-chalkboard'></i> <span class="nav-text">Teachers</span>
                </a>
            </li>
            <li class="nav-item">
                <a href="${pageContext.request.contextPath}/audit-log" class="nav-link ${pageContext.request.servletPath.contains('/audit-log') ? 'active' : ''}">
                    <i class='bx bx-history'></i> <span class="nav-text">Audit Log</span>
                </a>
            </li>
        </c:if>
    </ul>
</div>
