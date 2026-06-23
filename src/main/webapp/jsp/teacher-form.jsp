<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${teacher != null ? 'Edit Teacher' : 'Add New Teacher'}" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${teacher != null ? 'Edit Teacher' : 'Add Teacher'} - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
    <style>
        .photo-preview-wrap {
            display: flex; flex-direction: column; align-items: center; gap: 0.8rem; margin-bottom: 1.5rem;
        }
        .photo-preview {
            width: 90px; height: 90px; border-radius: 50%;
            background: var(--primary-color); color: #fff;
            display: flex; align-items: center; justify-content: center;
            font-size: 2.2rem; font-weight: 700; overflow: hidden;
            border: 3px solid var(--border-soft);
        }
        .photo-preview img { width: 100%; height: 100%; object-fit: cover; }
        .class-checkbox-grid {
            display: grid; grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
            gap: 0.5rem; padding: 0.75rem; background: var(--bg-main);
            border-radius: 8px; border: 1px solid var(--border-soft);
        }
        .class-checkbox-label {
            display: flex; align-items: center; gap: 6px;
            padding: 0.4rem 0.6rem; border-radius: 6px; cursor: pointer;
            font-size: 0.88rem; color: var(--text-muted);
            transition: background 0.15s;
        }
        .class-checkbox-label:hover { background: rgba(99,102,241,0.08); }
        .class-checkbox-label input[type="checkbox"]:checked + span {
            color: var(--primary-light); font-weight: 600;
        }
    </style>
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            <div style="display: flex; align-items: center; gap: 1rem; margin-bottom: 2rem;" class="animate-fade-in">
                <a href="${pageContext.request.contextPath}/teachers" class="btn-icon" title="Back"
                   style="background: var(--bg-card); color: var(--text-muted);">
                    <i class='bx bx-arrow-back'></i>
                </a>
                <div>
                    <h1 style="font-size: 1.6rem; font-weight: 800; color: var(--text-main); margin: 0;">
                        ${teacher != null ? 'Edit Teacher' : 'Add New Teacher'}
                    </h1>
                    <p style="color: var(--text-muted); margin-top: 0.3rem;">
                        ${teacher != null ? 'Update teacher profile and class assignments' : 'Create a new teacher account'}
                    </p>
                </div>
            </div>

            <div class="card animate-fade-in" style="max-width: 720px;">
                <div class="card-header">
                    <div class="card-title">
                        <i class='bx ${teacher != null ? "bx-edit" : "bx-user-plus"}' style="margin-right: 0.5rem;"></i>
                        Teacher Details
                    </div>
                </div>

                <form action="${pageContext.request.contextPath}/teachers/${teacher != null ? 'update' : 'insert'}"
                      method="post" enctype="multipart/form-data" id="teacherForm">
                    <c:if test="${teacher != null}">
                        <input type="hidden" name="id" value="${teacher.id}">
                    </c:if>

                    <div style="padding: 1.5rem;">

                        <%-- Photo Upload --%>
                        <div class="photo-preview-wrap">
                            <div class="photo-preview" id="photoPreview">
                                <c:choose>
                                    <c:when test="${not empty teacher.profilePhoto}">
                                        <img id="photoImg" src="${pageContext.request.contextPath}/uploads/${teacher.profilePhoto}" alt="Photo" />
                                    </c:when>
                                    <c:otherwise>
                                        <span id="photoInitial"><i class='bx bx-user'></i></span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                            <label for="profilePhoto" class="btn btn-secondary" style="width: auto; cursor: pointer; font-size: 0.85rem;">
                                <i class='bx bx-camera'></i> ${teacher != null ? 'Change Photo' : 'Upload Photo'}
                            </label>
                            <input type="file" id="profilePhoto" name="profilePhoto" accept="image/*" style="display: none;" onchange="previewPhoto(this)">
                            <p style="font-size: 0.75rem; color: var(--text-muted); margin: 0;">JPG, PNG or GIF · Max 5 MB</p>
                        </div>

                        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1.25rem;">

                            <div class="form-group" style="grid-column: 1 / -1;">
                                <label for="name">Full Name <span style="color: var(--danger);">*</span></label>
                                <input type="text" id="name" name="name" class="form-control"
                                       value="<c:out value='${teacher.name}' />" required placeholder="Teacher's full name" />
                            </div>

                            <div class="form-group">
                                <label for="username">Username <span style="color: var(--danger);">*</span></label>
                                <input type="text" id="username" name="username" class="form-control"
                                       value="<c:out value='${teacher.username}' />" required placeholder="Login username" />
                            </div>

                            <div class="form-group">
                                <label for="password">Password ${teacher != null ? '(blank = keep existing)' : ''} ${teacher == null ? '*' : ''}</label>
                                <input type="password" id="password" name="password" class="form-control"
                                       ${teacher == null ? 'required' : ''} placeholder="${teacher != null ? 'Leave blank to keep current' : 'Set password'}" />
                            </div>

                            <div class="form-group">
                                <label for="email">Email Address</label>
                                <input type="email" id="email" name="email" class="form-control"
                                       value="<c:out value='${teacher.email}' />" placeholder="teacher@school.edu" />
                            </div>

                            <div class="form-group">
                                <label for="phone">Phone Number</label>
                                <input type="tel" id="phone" name="phone" class="form-control"
                                       value="<c:out value='${teacher.phone}' />" placeholder="+1 (555) 000-0000" />
                            </div>

                            <div class="form-group">
                                <label for="subject">Subject Specialisation</label>
                                <input type="text" id="subject" name="subject" class="form-control"
                                       value="<c:out value='${teacher.subject}' />" placeholder="e.g. Mathematics" />
                            </div>

                            <div class="form-group">
                                <label for="qualification">Qualification</label>
                                <input type="text" id="qualification" name="qualification" class="form-control"
                                       value="<c:out value='${teacher.qualification}' />" placeholder="e.g. B.Ed, M.Sc" />
                            </div>

                            <%-- Primary single class (backward compat) --%>
                            <div class="form-group" style="grid-column: 1 / -1;">
                                <label for="assignedClass">Primary Class <span style="color: var(--danger);">*</span></label>
                                <select id="assignedClass" name="assignedClass" class="form-control" required>
                                    <option value="">Select Primary Class</option>
                                    <c:forEach var="cls" items="${allClasses}">
                                        <option value="${cls}" ${teacher.assignedClass == cls ? 'selected' : ''}>${cls}</option>
                                    </c:forEach>
                                </select>
                                <p style="font-size: 0.75rem; color: var(--text-muted); margin-top: 0.3rem;">
                                    This is the teacher's main class. You can also add additional classes below.
                                </p>
                            </div>

                            <%-- Multi-class checkboxes --%>
                            <div class="form-group" style="grid-column: 1 / -1;">
                                <label>Additional Class Assignments</label>
                                <div class="class-checkbox-grid">
                                    <c:forEach var="cls" items="${allClasses}">
                                        <label class="class-checkbox-label">
                                            <input type="checkbox" name="assignedClasses" value="${cls}"
                                                   ${teacher.assignedClasses.contains(cls) ? 'checked' : ''} />
                                            <span>${cls}</span>
                                        </label>
                                    </c:forEach>
                                    <c:if test="${empty allClasses}">
                                        <p style="color: var(--text-muted); font-size: 0.85rem; padding: 0.5rem;">
                                            No classes available yet. Add students first.
                                        </p>
                                    </c:if>
                                </div>
                                <p style="font-size: 0.75rem; color: var(--text-muted); margin-top: 0.4rem;">
                                    Check all classes this teacher can access and manage.
                                </p>
                            </div>

                        </div>
                    </div>

                    <div class="form-actions" style="padding: 1.25rem 1.5rem; border-top: 1px solid var(--border-soft);">
                        <a href="${pageContext.request.contextPath}/teachers" class="btn btn-secondary">Cancel</a>
                        <button type="submit" class="btn btn-primary" style="width: auto;">
                            <i class='bx ${teacher != null ? "bx-save" : "bx-user-plus"}'></i>
                            ${teacher != null ? 'Save Changes' : 'Add Teacher'}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/script.js"></script>
    <script>
        function previewPhoto(input) {
            if (input.files && input.files[0]) {
                const reader = new FileReader();
                reader.onload = e => {
                    const preview = document.getElementById('photoPreview');
                    preview.innerHTML = '<img src="' + e.target.result + '" alt="Preview" style="width:100%;height:100%;object-fit:cover;">';
                };
                reader.readAsDataURL(input.files[0]);
            }
        }
    </script>
</body>
</html>
