<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="currentUser" value="${sessionScope.admin != null ? sessionScope.admin.username : (sessionScope.teacher != null ? sessionScope.teacher.name : 'User')}" />
<c:set var="userInitial" value="${sessionScope.admin != null ? sessionScope.admin.username.substring(0,1).toUpperCase() : (sessionScope.teacher != null ? sessionScope.teacher.name.substring(0,1).toUpperCase() : 'U')}" />
<c:set var="userRole" value="${sessionScope.admin != null ? 'Admin' : (sessionScope.teacher != null ? 'Teacher' : '')}" />

<div class="topbar">
    <div class="topbar-right">
        <c:if test="${sessionScope.teacher != null}">
            <span class="badge" style="background: rgba(79, 70, 229, 0.15); color: var(--primary-color); margin-right: 1rem; padding: 0.4rem 1rem; font-size: 0.85rem;">
                <i class='bx bx-chalkboard' style="margin-right: 4px;"></i> Class: ${sessionScope.teacher.assignedClass}
            </span>
        </c:if>
        <div class="user-profile-wrapper" tabindex="0">
            <div class="user-profile">
                <div class="user-avatar">
                    ${userInitial}
                </div>
                ${currentUser}
                <span style="margin-left: 5px; font-size: 0.8rem; opacity: 0.7;">▼</span>
            </div>
            
            <div class="profile-dropdown-menu">
                <div style="padding: 0.5rem 1rem; font-size: 0.8rem; color: var(--text-muted); border-bottom: 1px solid var(--border-soft);">${userRole}</div>
                <a href="${pageContext.request.contextPath}/profile" class="profile-dropdown-item">👤 My Profile</a>
                <div class="profile-dropdown-divider"></div>
                <a href="${pageContext.request.contextPath}/logout" class="profile-dropdown-item" style="color: var(--danger);">🚪 Logout</a>
            </div>
        </div>
    </div>
</div>
