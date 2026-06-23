<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${student != null ? 'Edit Student' : 'Add New Student'}" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${pageTitle} - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            <div style="margin-bottom: 2rem;">
                <a href="${pageContext.request.contextPath}/students" class="btn btn-secondary" style="width: auto;"><i class='bx bx-left-arrow-alt'></i> Back to Directory</a>
            </div>

            <div class="card animate-fade-in form-card" style="max-width: 800px; margin: 0 auto;">
                <div class="card-header">
                    <div class="card-title">${pageTitle}</div>
                </div>
                <div class="card-body" style="padding: 2rem;">
                    <form action="${pageContext.request.contextPath}/students/${student != null ? 'update' : 'insert'}" method="post" enctype="multipart/form-data">
                        
                        <div style="display: flex; gap: 2rem; align-items: flex-start; margin-bottom: 2rem; flex-wrap: wrap;">
                            <!-- Photo Preview Container -->
                            <div style="display: flex; flex-direction: column; align-items: center; gap: 10px;">
                                <div style="width: 120px; height: 120px; border-radius: 12px; overflow: hidden; background: rgba(255,255,255,0.05); border: 2px solid var(--border-dark); display: flex; align-items: center; justify-content: center;">
                                    <c:choose>
                                        <c:when test="${not empty student.profilePhoto}">
                                            <img src="${pageContext.request.contextPath}/${student.profilePhoto}" alt="Preview" id="photoPreview" style="width:100%; height:100%; object-fit:cover;">
                                        </c:when>
                                        <c:otherwise>
                                            <i class='bx bx-user-circle' id="photoPlaceholder" style="font-size: 5rem; color: var(--text-muted);"></i>
                                            <img src="" alt="Preview" id="photoPreview" style="width:100%; height:100%; object-fit:cover; display:none;">
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <label class="btn btn-secondary" style="width: auto; padding: 0.4rem 0.8rem; font-size: 0.85rem; cursor: pointer;">
                                    <i class='bx bx-upload'></i> Upload Photo
                                    <input type="file" name="profilePhoto" accept="image/*" style="display: none;" onchange="previewImage(this)">
                                </label>
                            </div>

                            <div style="flex: 1; min-width: 250px;">
                                <div class="form-row">
                                    <div class="form-group">
                                        <label for="studentId">Student ID</label>
                                        <input type="text" id="studentId" name="studentId" class="form-control" value="<c:out value='${student.studentId}' />" required <c:if test="${student != null}">readonly style="background-color: var(--border-dark); cursor: not-allowed;"</c:if> placeholder="e.g. S1001">
                                    </div>
                                    <div class="form-group">
                                        <label for="name">Full Name</label>
                                        <input type="text" id="name" name="name" class="form-control" value="<c:out value='${student.name}' />" required placeholder="John Doe">
                                    </div>
                                </div>
                                
                                <div class="form-row">
                                    <div class="form-group">
                                        <label for="rollNumber">Roll Number</label>
                                        <input type="text" id="rollNumber" name="rollNumber" class="form-control" value="<c:out value='${student.rollNumber}' />" placeholder="e.g. 15">
                                    </div>
                                    <div class="form-group">
                                        <label for="course">Class / Course</label>
                                        <select id="course" name="course" class="form-control" required>
                                            <option value="">Select Class</option>
                                            <c:forEach var="c" items="${allClasses}">
                                                <option value="${c}" <c:if test="${student.course == c}">selected</c:if>>${c}</option>
                                            </c:forEach>
                                            <c:if test="${empty allClasses}">
                                                <!-- Fallback classes -->
                                                <c:forEach var="i" begin="1" end="12">
                                                    <option value="${i}th Class" <c:if test="${student.course == (i += 'th Class')}">selected</c:if>>${i}th Class</option>
                                                </c:forEach>
                                            </c:if>
                                        </select>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div class="form-row">
                            <div class="form-group">
                                <label for="email">Email Address</label>
                                <input type="email" id="email" name="email" class="form-control" value="<c:out value='${student.email}' />" required placeholder="john.doe@example.com">
                            </div>
                            <div class="form-group">
                                <label for="phone">Phone Number</label>
                                <input type="text" id="phone" name="phone" class="form-control" value="<c:out value='${student.phone}' />" required placeholder="9876543210">
                            </div>
                        </div>

                        <div class="form-row">
                            <div class="form-group">
                                <label for="dob">Date of Birth</label>
                                <input type="date" id="dob" name="dob" class="form-control" value="<c:out value='${student.dob}' />" required>
                            </div>
                            <div class="form-group">
                                <label for="gender">Gender</label>
                                <select id="gender" name="gender" class="form-control" required>
                                    <option value="">Select Gender</option>
                                    <option value="Male" <c:if test="${student.gender == 'Male'}">selected</c:if>>Male</option>
                                    <option value="Female" <c:if test="${student.gender == 'Female'}">selected</c:if>>Female</option>
                                    <option value="Other" <c:if test="${student.gender == 'Other'}">selected</c:if>>Other</option>
                                </select>
                            </div>
                        </div>

                        <div class="form-row">
                            <div class="form-group">
                                <label for="parentName">Parent/Guardian Name</label>
                                <input type="text" id="parentName" name="parentName" class="form-control" value="<c:out value='${student.parentName}' />" placeholder="Robert Doe">
                            </div>
                            <div class="form-group">
                                <label for="contactNumber">Parent Contact Number</label>
                                <input type="text" id="contactNumber" name="contactNumber" class="form-control" value="<c:out value='${student.contactNumber}' />" placeholder="9876543211">
                            </div>
                        </div>

                        <div class="form-row">
                            <div class="form-group">
                                <label for="admissionDate">Admission Date</label>
                                <input type="date" id="admissionDate" name="admissionDate" class="form-control" value="<c:out value='${student.admissionDate}' />">
                            </div>
                            <div class="form-group">
                                <label for="academicStatus">Academic Status</label>
                                <select id="academicStatus" name="academicStatus" class="form-control" required>
                                    <option value="Active" <c:if test="${student.academicStatus == 'Active'}">selected</c:if>>Active</option>
                                    <option value="Inactive" <c:if test="${student.academicStatus == 'Inactive'}">selected</c:if>>Inactive</option>
                                </select>
                            </div>
                        </div>

                        <div class="form-group">
                            <label for="address">Residential Address</label>
                            <textarea id="address" name="address" class="form-control" rows="3" required placeholder="Street address, city, state, zip code"><c:out value='${student.address}' /></textarea>
                        </div>

                        <div class="form-actions" style="margin-top: 2rem; padding-top: 1.5rem; border-top: 1px solid var(--border-dark);">
                            <a href="${pageContext.request.contextPath}/students" class="btn btn-secondary" style="padding: 0.75rem 1.5rem; border-radius: 8px;">Cancel</a>
                            <button type="submit" class="btn btn-primary" style="width: auto;">Save Student Details</button>
                        </div>
                    </form>
                </div>
            </div>

        </div>
    </div>
    
    <script>
        function previewImage(input) {
            const preview = document.getElementById('photoPreview');
            const placeholder = document.getElementById('photoPlaceholder');
            if (input.files && input.files[0]) {
                const reader = new FileReader();
                reader.onload = function(e) {
                    preview.src = e.target.result;
                    preview.style.display = 'block';
                    if (placeholder) placeholder.style.display = 'none';
                }
                reader.readAsDataURL(input.files[0]);
            }
        }
    </script>
    <script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>
