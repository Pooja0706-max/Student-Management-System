<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Announcements" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Announcements - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
    <style>
        .announcement-card {
            background: var(--bg-card);
            border: 1px solid var(--border-soft);
            border-radius: 12px;
            padding: 1.4rem 1.6rem;
            margin-bottom: 1rem;
            transition: transform 0.2s, box-shadow 0.2s;
            position: relative;
        }
        .announcement-card:hover { transform: translateY(-2px); box-shadow: 0 6px 24px rgba(0,0,0,0.25); }
        .announcement-card.inactive { opacity: 0.55; border-left: 3px solid var(--danger); }
        .announcement-card.active { border-left: 3px solid var(--success); }
        .announcement-meta { display: flex; gap: 0.5rem; align-items: center; flex-wrap: wrap; margin-bottom: 0.7rem; }
        .announcement-body { color: var(--text-muted); line-height: 1.6; font-size: 0.93rem; }
        .announcement-footer { display: flex; justify-content: space-between; align-items: center; margin-top: 1rem; padding-top: 0.8rem; border-top: 1px solid var(--border-soft); }
        .add-panel { background: var(--bg-card); border: 1px solid var(--border-soft); border-radius: 14px; padding: 1.5rem; margin-bottom: 2rem; }
        .add-panel .panel-title { font-size: 1rem; font-weight: 700; color: var(--text-main); margin-bottom: 1.2rem; display: flex; align-items: center; gap: 0.5rem; }
    </style>
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem; flex-wrap: wrap; gap: 1rem;" class="animate-fade-in">
                <div>
                    <h1 style="font-size: 1.6rem; font-weight: 800; color: var(--text-main); margin: 0;">Announcements</h1>
                    <p style="color: var(--text-muted); margin-top: 0.3rem;">School-wide notices and information</p>
                </div>
                <c:if test="${sessionScope.admin != null}">
                    <a href="${pageContext.request.contextPath}/notifications/add" class="btn btn-primary" style="width: auto;">
                        <i class='bx bx-plus'></i> New Announcement
                    </a>
                </c:if>
            </div>

            <%-- New Announcement Form (Admin only, shown when showForm=true) --%>
            <c:if test="${sessionScope.admin != null && showForm}">
                <div class="add-panel animate-fade-in">
                    <div class="panel-title"><i class='bx bx-bell-plus'></i> Post New Announcement</div>
                    <form action="${pageContext.request.contextPath}/notifications/insert" method="post">
                        <div class="form-group">
                            <label for="title">Title <span style="color: var(--danger);">*</span></label>
                            <input type="text" id="title" name="title" class="form-control" required maxlength="150"
                                   placeholder="Announcement headline..." />
                        </div>
                        <div class="form-group">
                            <label for="message">Message <span style="color: var(--danger);">*</span></label>
                            <textarea id="message" name="message" class="form-control" rows="4" required maxlength="2000"
                                      placeholder="Write the announcement content here..." style="resize: vertical;"></textarea>
                        </div>
                        <div class="form-actions" style="margin-top: 1rem; padding-top: 1rem; border-top: 1px solid var(--border-soft);">
                            <a href="${pageContext.request.contextPath}/notifications" class="btn btn-secondary">Cancel</a>
                            <button type="submit" class="btn btn-primary" style="width: auto;">
                                <i class='bx bx-send'></i> Post Announcement
                            </button>
                        </div>
                    </form>
                </div>
            </c:if>

            <%-- Announcements List --%>
            <c:if test="${empty listNotifications}">
                <div class="card animate-fade-in">
                    <div class="empty-state">
                        <div class="empty-icon"><i class='bx bx-bell-off'></i></div>
                        <h3>No announcements yet</h3>
                        <p>There are currently no active announcements.</p>
                        <c:if test="${sessionScope.admin != null}">
                            <a href="${pageContext.request.contextPath}/notifications/add" class="btn btn-primary" style="width: auto; margin-top: 1rem;">
                                Post First Announcement
                            </a>
                        </c:if>
                    </div>
                </div>
            </c:if>

            <c:forEach var="n" items="${listNotifications}" varStatus="status">
                <div class="announcement-card ${n.active ? 'active' : 'inactive'} animate-fade-in">
                    <div class="announcement-meta">
                        <span class="badge" style="background: rgba(99,102,241,0.12); color: var(--primary-light); font-size: 0.75rem;">
                            <i class='bx bx-bell'></i> Announcement
                        </span>
                        <c:if test="${n.active}">
                            <span class="badge badge-success" style="font-size: 0.75rem;">Active</span>
                        </c:if>
                        <c:if test="${!n.active}">
                            <span class="badge badge-danger" style="font-size: 0.75rem;">Inactive</span>
                        </c:if>
                    </div>
                    <h3 style="font-size: 1.05rem; font-weight: 700; color: var(--text-main); margin: 0 0 0.5rem;">${n.title}</h3>
                    <div class="announcement-body">${n.message}</div>
                    <div class="announcement-footer">
                        <div style="font-size: 0.8rem; color: var(--text-muted);">
                            <i class='bx bx-user' style="vertical-align: middle;"></i> ${n.createdBy} &nbsp;·&nbsp;
                            <i class='bx bx-time' style="vertical-align: middle;"></i>
                            <fmt:formatDate pattern="dd MMM yyyy, HH:mm" value="${n.createdAt}" />
                        </div>
                        <c:if test="${sessionScope.admin != null}">
                            <div class="action-btns">
                                <c:if test="${n.active}">
                                    <a href="${pageContext.request.contextPath}/notifications/deactivate?id=${n.id}"
                                       class="btn btn-secondary" style="font-size: 0.8rem; padding: 0.35rem 0.8rem; width: auto;"
                                       onclick="return confirm('Deactivate this announcement?')">
                                        <i class='bx bx-hide'></i> Deactivate
                                    </a>
                                </c:if>
                                <a href="${pageContext.request.contextPath}/notifications/delete?id=${n.id}"
                                   class="btn-icon btn-delete" title="Delete"
                                   onclick="return confirm('Permanently delete this announcement?')">
                                    <i class='bx bx-trash'></i>
                                </a>
                            </div>
                        </c:if>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>
