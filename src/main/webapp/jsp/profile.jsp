<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="My Profile" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Profile - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
    <style>
        .profile-hero {
            background: linear-gradient(135deg, var(--primary-dark) 0%, var(--primary-color) 60%, var(--primary-light) 100%);
            border-radius: 16px; padding: 2.5rem 2rem; text-align: center;
            margin-bottom: 1.5rem; position: relative; overflow: hidden;
        }
        .profile-hero::before {
            content: ''; position: absolute; top: -40%; right: -10%;
            width: 250px; height: 250px; border-radius: 50%;
            background: rgba(255,255,255,0.06);
        }
        .profile-avatar-wrap {
            width: 100px; height: 100px; border-radius: 50%; margin: 0 auto 1rem;
            border: 4px solid rgba(255,255,255,0.35);
            background: rgba(255,255,255,0.15);
            display: flex; align-items: center; justify-content: center;
            font-size: 2.6rem; font-weight: 800; color: #fff;
            overflow: hidden; cursor: pointer; position: relative;
            transition: opacity 0.2s;
        }
        .profile-avatar-wrap:hover { opacity: 0.85; }
        .profile-avatar-wrap img { width: 100%; height: 100%; object-fit: cover; }
        .profile-avatar-overlay {
            position: absolute; bottom: 0; left: 0; right: 0;
            background: rgba(0,0,0,0.5); padding: 4px;
            font-size: 0.65rem; color: #fff; text-align: center;
        }
        .profile-name { font-size: 1.5rem; font-weight: 800; color: #fff; margin: 0; }
        .profile-role { color: rgba(255,255,255,0.75); font-size: 0.88rem; margin-top: 0.3rem; }
        .profile-class-pill {
            display: inline-block; background: rgba(255,255,255,0.18);
            border-radius: 20px; padding: 3px 12px; font-size: 0.8rem; color: #fff;
            margin-top: 0.5rem; font-weight: 600;
        }
        .info-row {
            display: flex; align-items: center; gap: 1rem;
            padding: 0.85rem 0; border-bottom: 1px solid var(--border-soft);
        }
        .info-row:last-child { border-bottom: none; }
        .info-icon { width: 36px; height: 36px; border-radius: 8px; display: flex; align-items: center; justify-content: center; font-size: 1.1rem; flex-shrink: 0; }
        .info-label { font-size: 0.78rem; color: var(--text-muted); margin-bottom: 2px; }
        .info-value { font-weight: 600; color: var(--text-main); font-size: 0.95rem; }
        .section-card { background: var(--bg-card); border: 1px solid var(--border-soft); border-radius: 14px; padding: 1.5rem; margin-bottom: 1.25rem; }
        .section-title { font-size: 0.88rem; font-weight: 700; color: var(--text-muted); text-transform: uppercase; letter-spacing: 0.07em; margin-bottom: 1rem; display: flex; align-items: center; gap: 0.5rem; }
    </style>
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            <div style="max-width: 680px; margin: 0 auto;">

                <%-- Hero Section --%>
                <c:choose>
                    <c:when test="${not empty adminProfile}">
                        <div class="profile-hero animate-fade-in">
                            <div class="profile-avatar-wrap" style="cursor: default;">
                                ${adminProfile.username.substring(0,1).toUpperCase()}
                            </div>
                            <h1 class="profile-name">${adminProfile.username}</h1>
                            <p class="profile-role"><i class='bx bxs-crown'></i> System Administrator</p>
                        </div>

                        <div class="section-card animate-fade-in">
                            <div class="section-title"><i class='bx bx-id-card'></i> Account Details</div>
                            <div class="info-row">
                                <div class="info-icon" style="background: rgba(99,102,241,0.1); color: var(--primary-light);">
                                    <i class='bx bx-hash'></i>
                                </div>
                                <div>
                                    <div class="info-label">Admin ID</div>
                                    <div class="info-value">${adminProfile.id}</div>
                                </div>
                            </div>
                            <div class="info-row">
                                <div class="info-icon" style="background: rgba(99,102,241,0.1); color: var(--primary-light);">
                                    <i class='bx bx-user'></i>
                                </div>
                                <div>
                                    <div class="info-label">Username</div>
                                    <div class="info-value">${adminProfile.username}</div>
                                </div>
                            </div>
                            <div class="info-row">
                                <div class="info-icon" style="background: rgba(239,68,68,0.1); color: var(--danger);">
                                    <i class='bx bxs-crown'></i>
                                </div>
                                <div>
                                    <div class="info-label">Role</div>
                                    <div class="info-value">Super Administrator</div>
                                </div>
                            </div>
                        </div>
                    </c:when>

                    <c:when test="${not empty teacherProfile}">
                        <div class="profile-hero animate-fade-in">
                            <%-- Photo Upload Form --%>
                            <form action="${pageContext.request.contextPath}/profile/upload-photo" method="post" enctype="multipart/form-data" id="photoForm" style="display: inline;">
                                <label for="profilePhotoInput">
                                    <div class="profile-avatar-wrap" title="Click to change photo">
                                        <c:choose>
                                            <c:when test="${not empty teacherProfile.profilePhoto}">
                                                <img src="${pageContext.request.contextPath}/uploads/${teacherProfile.profilePhoto}" alt="Profile" />
                                            </c:when>
                                            <c:otherwise>
                                                ${teacherProfile.name.substring(0,1).toUpperCase()}
                                            </c:otherwise>
                                        </c:choose>
                                        <div class="profile-avatar-overlay"><i class='bx bx-camera'></i></div>
                                    </div>
                                </label>
                                <input type="file" id="profilePhotoInput" name="profilePhoto" accept="image/*" style="display:none;"
                                       onchange="document.getElementById('photoForm').submit();" />
                            </form>
                            <h1 class="profile-name">${teacherProfile.name}</h1>
                            <p class="profile-role"><i class='bx bx-chalkboard'></i> Faculty Member</p>
                            <c:forEach var="cls" items="${teacherProfile.effectiveClasses}">
                                <span class="profile-class-pill">${cls}</span>
                            </c:forEach>
                        </div>

                        <div class="section-card animate-fade-in">
                            <div class="section-title"><i class='bx bx-id-card'></i> Personal Information</div>
                            <div class="info-row">
                                <div class="info-icon" style="background: rgba(99,102,241,0.1); color: var(--primary-light);">
                                    <i class='bx bx-hash'></i>
                                </div>
                                <div><div class="info-label">Teacher ID</div><div class="info-value">${teacherProfile.id}</div></div>
                            </div>
                            <div class="info-row">
                                <div class="info-icon" style="background: rgba(99,102,241,0.1); color: var(--primary-light);">
                                    <i class='bx bx-user'></i>
                                </div>
                                <div><div class="info-label">Username</div><div class="info-value">${teacherProfile.username}</div></div>
                            </div>
                            <c:if test="${not empty teacherProfile.email}">
                                <div class="info-row">
                                    <div class="info-icon" style="background: rgba(34,197,94,0.1); color: var(--success);">
                                        <i class='bx bx-envelope'></i>
                                    </div>
                                    <div><div class="info-label">Email</div><div class="info-value">${teacherProfile.email}</div></div>
                                </div>
                            </c:if>
                            <c:if test="${not empty teacherProfile.phone}">
                                <div class="info-row">
                                    <div class="info-icon" style="background: rgba(34,197,94,0.1); color: var(--success);">
                                        <i class='bx bx-phone'></i>
                                    </div>
                                    <div><div class="info-label">Phone</div><div class="info-value">${teacherProfile.phone}</div></div>
                                </div>
                            </c:if>
                            <c:if test="${not empty teacherProfile.subject}">
                                <div class="info-row">
                                    <div class="info-icon" style="background: rgba(245,158,11,0.1); color: #f59e0b;">
                                        <i class='bx bx-book'></i>
                                    </div>
                                    <div><div class="info-label">Subject</div><div class="info-value">${teacherProfile.subject}</div></div>
                                </div>
                            </c:if>
                            <c:if test="${not empty teacherProfile.qualification}">
                                <div class="info-row">
                                    <div class="info-icon" style="background: rgba(245,158,11,0.1); color: #f59e0b;">
                                        <i class='bx bxs-graduation'></i>
                                    </div>
                                    <div><div class="info-label">Qualification</div><div class="info-value">${teacherProfile.qualification}</div></div>
                                </div>
                            </c:if>
                        </div>

                        <%-- Change Password Section --%>
                        <div class="section-card animate-fade-in">
                            <div class="section-title"><i class='bx bx-lock-alt'></i> Change Password</div>
                            <form action="${pageContext.request.contextPath}/profile/change-password" method="post">
                                <div style="display: grid; gap: 1rem;">
                                    <div class="form-group" style="margin-bottom: 0;">
                                        <label for="currentPassword">Current Password</label>
                                        <input type="password" id="currentPassword" name="currentPassword" class="form-control" required placeholder="Your current password" />
                                    </div>
                                    <div class="form-group" style="margin-bottom: 0;">
                                        <label for="newPassword">New Password</label>
                                        <input type="password" id="newPassword" name="newPassword" class="form-control" required minlength="6" placeholder="Minimum 6 characters" />
                                    </div>
                                    <div class="form-group" style="margin-bottom: 0;">
                                        <label for="confirmPassword">Confirm New Password</label>
                                        <input type="password" id="confirmPassword" name="confirmPassword" class="form-control" required placeholder="Repeat new password" />
                                    </div>
                                    <c:if test="${not empty pwdError}">
                                        <div style="color: var(--danger); font-size: 0.85rem; display: flex; align-items: center; gap: 6px;">
                                            <i class='bx bxs-error-circle'></i> ${pwdError}
                                        </div>
                                    </c:if>
                                    <c:if test="${not empty pwdSuccess}">
                                        <div style="color: var(--success); font-size: 0.85rem; display: flex; align-items: center; gap: 6px;">
                                            <i class='bx bx-check-circle'></i> ${pwdSuccess}
                                        </div>
                                    </c:if>
                                    <div style="padding-top: 0.5rem;">
                                        <button type="submit" class="btn btn-primary" style="width: auto;" id="changePwdBtn">
                                            <i class='bx bx-lock-open-alt'></i> Update Password
                                        </button>
                                    </div>
                                </div>
                            </form>
                        </div>
                    </c:when>

                    <c:otherwise>
                        <div class="card animate-fade-in">
                            <div class="empty-state">
                                <div class="empty-icon"><i class='bx bx-error-circle'></i></div>
                                <h3>No profile found</h3>
                                <p>Your session may have expired. Please log in again.</p>
                                <a href="${pageContext.request.contextPath}/login" class="btn btn-primary" style="width: auto; margin-top: 1rem;">Go to Login</a>
                            </div>
                        </div>
                    </c:otherwise>
                </c:choose>

            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/script.js"></script>
    <script>
        // Confirm password validation
        const form = document.querySelector('form[action*="change-password"]');
        if (form) {
            form.addEventListener('submit', e => {
                const np = document.getElementById('newPassword').value;
                const cp = document.getElementById('confirmPassword').value;
                if (np !== cp) {
                    e.preventDefault();
                    alert('New passwords do not match. Please try again.');
                }
            });
        }
    </script>
</body>
</html>
