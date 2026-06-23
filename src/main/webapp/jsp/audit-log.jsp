<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Audit Log" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Audit Log - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
    <style>
        .filter-bar {
            display: flex;
            gap: 0.75rem;
            flex-wrap: wrap;
            margin-bottom: 1.5rem;
            align-items: center;
        }
        .filter-bar input, .filter-bar select {
            flex: 1;
            min-width: 160px;
            max-width: 240px;
            background: var(--bg-card);
            border: 1px solid var(--border-soft);
            border-radius: 8px;
            color: var(--text-main);
            padding: 0.5rem 0.9rem;
            font-size: 0.88rem;
        }
        .action-pill {
            display: inline-flex;
            align-items: center;
            gap: 4px;
            padding: 3px 10px;
            border-radius: 20px;
            font-size: 0.78rem;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 0.03em;
        }
        .action-ADD    { background: rgba(34,197,94,0.15);  color: var(--success); }
        .action-UPDATE { background: rgba(245,158,11,0.15); color: #f59e0b; }
        .action-DELETE { background: rgba(239,68,68,0.15);  color: var(--danger); }
        .action-LOGIN  { background: rgba(99,102,241,0.15); color: var(--primary-light); }
        .action-LOGOUT { background: rgba(148,163,184,0.15);color: var(--text-muted); }
        .action-DEACTIVATE { background: rgba(239,68,68,0.1); color: #fb923c; }
        .log-count {
            font-size: 0.82rem;
            color: var(--text-muted);
            margin-left: auto;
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
                    <h1 style="font-size: 1.6rem; font-weight: 800; color: var(--text-main); margin: 0;">Audit Log</h1>
                    <p style="color: var(--text-muted); margin-top: 0.3rem;">Track all system activity and changes</p>
                </div>
                <div style="display: flex; align-items: center; gap: 0.5rem; background: rgba(239,68,68,0.1); border-radius: 8px; padding: 0.4rem 0.9rem;">
                    <i class='bx bx-lock-alt' style="color: var(--danger);"></i>
                    <span style="font-size: 0.82rem; color: var(--danger); font-weight: 600;">Admin Only</span>
                </div>
            </div>

            <div class="card animate-fade-in">
                <div class="card-header">
                    <div class="card-title"><i class='bx bx-history' style="margin-right: 0.5rem;"></i>Activity History</div>
                    <span class="log-count" id="logCount">${listLogs.size()} records</span>
                </div>

                <div style="padding: 1rem 1.5rem 0.5rem;">
                    <div class="filter-bar">
                        <input type="text" id="searchInput" placeholder="&#128269; Search by user, entity, details..." oninput="filterLogs()" />
                        <select id="actionFilter" onchange="filterLogs()">
                            <option value="">All Actions</option>
                            <option value="ADD">ADD</option>
                            <option value="UPDATE">UPDATE</option>
                            <option value="DELETE">DELETE</option>
                            <option value="LOGIN">LOGIN</option>
                            <option value="LOGOUT">LOGOUT</option>
                            <option value="DEACTIVATE">DEACTIVATE</option>
                        </select>
                        <select id="userTypeFilter" onchange="filterLogs()">
                            <option value="">All User Types</option>
                            <option value="Admin">Admin</option>
                            <option value="Teacher">Teacher</option>
                        </select>
                        <button class="btn btn-secondary" style="width: auto; padding: 0.5rem 1rem;" onclick="clearFilters()">
                            <i class='bx bx-x'></i> Clear
                        </button>
                    </div>
                </div>

                <c:if test="${empty listLogs}">
                    <div class="empty-state">
                        <div class="empty-icon"><i class='bx bx-history'></i></div>
                        <h3>No audit records</h3>
                        <p>No activity has been recorded yet. Logs will appear here as users interact with the system.</p>
                    </div>
                </c:if>

                <c:if test="${not empty listLogs}">
                    <div class="table-responsive">
                        <table id="auditTable">
                            <thead>
                                <tr>
                                    <th>#</th>
                                    <th>Time</th>
                                    <th>User Type</th>
                                    <th>Username</th>
                                    <th>Action</th>
                                    <th>Entity</th>
                                    <th>Entity ID</th>
                                    <th>Details</th>
                                </tr>
                            </thead>
                            <tbody id="auditTableBody">
                                <c:forEach var="log" items="${listLogs}" varStatus="s">
                                    <tr class="log-row"
                                        data-action="${log.action}"
                                        data-usertype="${log.userType}"
                                        data-search="${log.username} ${log.entity} ${log.details} ${log.entityId}">
                                        <td style="color: var(--text-muted); font-size: 0.82rem;">${s.count}</td>
                                        <td style="font-size: 0.82rem; white-space: nowrap; color: var(--text-muted);">
                                            <fmt:formatDate pattern="dd MMM yy" value="${log.logTime}" /><br>
                                            <strong style="color: var(--text-main);"><fmt:formatDate pattern="HH:mm:ss" value="${log.logTime}" /></strong>
                                        </td>
                                        <td>
                                            <span class="badge" style="
                                                background: ${log.userType == 'Admin' ? 'rgba(239,68,68,0.1)' : 'rgba(99,102,241,0.1)'};
                                                color: ${log.userType == 'Admin' ? 'var(--danger)' : 'var(--primary-light)'};
                                                font-size: 0.75rem;">
                                                ${log.userType}
                                            </span>
                                        </td>
                                        <td><strong style="font-size: 0.9rem;">${log.username}</strong></td>
                                        <td>
                                            <span class="action-pill action-${log.action}">
                                                <c:choose>
                                                    <c:when test="${log.action == 'ADD'}"><i class='bx bx-plus-circle'></i></c:when>
                                                    <c:when test="${log.action == 'UPDATE'}"><i class='bx bx-edit'></i></c:when>
                                                    <c:when test="${log.action == 'DELETE'}"><i class='bx bx-trash'></i></c:when>
                                                    <c:when test="${log.action == 'LOGIN'}"><i class='bx bx-log-in'></i></c:when>
                                                    <c:when test="${log.action == 'LOGOUT'}"><i class='bx bx-log-out'></i></c:when>
                                                    <c:otherwise><i class='bx bx-info-circle'></i></c:otherwise>
                                                </c:choose>
                                                ${log.action}
                                            </span>
                                        </td>
                                        <td style="font-weight: 600; font-size: 0.88rem;">${log.entity}</td>
                                        <td style="font-size: 0.82rem; color: var(--text-muted);">${log.entityId}</td>
                                        <td style="font-size: 0.82rem; color: var(--text-muted); max-width: 220px; word-break: break-word;">${log.details}</td>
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
        function filterLogs() {
            const search = document.getElementById('searchInput').value.toLowerCase();
            const action = document.getElementById('actionFilter').value.toUpperCase();
            const userType = document.getElementById('userTypeFilter').value;
            const rows = document.querySelectorAll('.log-row');
            let visible = 0;

            rows.forEach(row => {
                const rowAction   = row.dataset.action   || '';
                const rowUserType = row.dataset.usertype || '';
                const rowSearch   = (row.dataset.search  || '').toLowerCase();

                const matchSearch   = !search   || rowSearch.includes(search);
                const matchAction   = !action   || rowAction === action;
                const matchUserType = !userType || rowUserType === userType;

                const show = matchSearch && matchAction && matchUserType;
                row.style.display = show ? '' : 'none';
                if (show) visible++;
            });

            document.getElementById('logCount').textContent = visible + ' records';
        }

        function clearFilters() {
            document.getElementById('searchInput').value = '';
            document.getElementById('actionFilter').value = '';
            document.getElementById('userTypeFilter').value = '';
            filterLogs();
        }
    </script>
</body>
</html>
