<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Student Profile" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Profile - ${student.name}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet">
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            <div style="margin-bottom: 2rem; display: flex; justify-content: space-between; align-items: center;" class="animate-fade-in">
                <a href="${pageContext.request.contextPath}/students" class="btn btn-secondary" style="width: auto;"><i class='bx bx-left-arrow-alt'></i> Back to Directory</a>
                <div style="display: flex; gap: 10px;">
                    <a href="${pageContext.request.contextPath}/reports?studentId=${student.studentId}&export=pdf" class="btn btn-primary" style="width: auto;"><i class='bx bxs-file-pdf'></i> Export Report Card</a>
                    <a href="${pageContext.request.contextPath}/students/edit?id=${student.studentId}" class="btn btn-secondary" style="width: auto;"><i class='bx bx-edit-alt'></i> Edit Student</a>
                </div>
            </div>

            <!-- Profile Overview Header -->
            <div class="card animate-fade-in" style="margin-bottom: 2rem;">
                <div class="card-body" style="padding: 2rem; display: flex; gap: 2rem; flex-wrap: wrap; align-items: center;">
                    <div style="width: 140px; height: 140px; border-radius: 16px; overflow: hidden; background: rgba(255,255,255,0.05); border: 3px solid var(--border-dark); display: flex; align-items: center; justify-content: center;">
                        <c:choose>
                            <c:when test="${not empty student.profilePhoto}">
                                <img src="${pageContext.request.contextPath}/${student.profilePhoto}" alt="Profile" style="width: 100%; height: 100%; object-fit: cover;">
                            </c:when>
                            <c:otherwise>
                                <i class='bx bx-user' style="font-size: 6rem; color: var(--text-muted);"></i>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div style="flex: 1; min-width: 250px;">
                        <div style="display: flex; align-items: center; gap: 10px; margin-bottom: 0.5rem; flex-wrap: wrap;">
                            <h2 style="font-size: 1.8rem; font-weight: 800; color: var(--text-main); margin: 0;">${student.name}</h2>
                            <c:choose>
                                <c:when test="${student.academicStatus == 'Active'}">
                                    <span class="badge badge-success" style="background: rgba(34, 197, 94, 0.15); color: var(--success); font-size: 0.8rem;">Active</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-danger" style="background: rgba(239, 68, 68, 0.15); color: var(--danger); font-size: 0.8rem;">Inactive</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <p style="color: var(--text-muted); margin-bottom: 1rem; font-size: 0.95rem;">Student ID: <strong>${student.studentId}</strong> | Roll Number: <strong>${not empty student.rollNumber ? student.rollNumber : '-'}</strong></p>
                        <div style="display: flex; gap: 2rem; flex-wrap: wrap;">
                            <div>
                                <span style="font-size: 0.8rem; color: var(--text-muted); display: block;">CLASS / COURSE</span>
                                <span style="font-size: 1.1rem; font-weight: 700; color: var(--primary-light);">${student.course}</span>
                            </div>
                            <div>
                                <span style="font-size: 0.8rem; color: var(--text-muted); display: block;">ATTENDANCE</span>
                                <span style="font-size: 1.1rem; font-weight: 700; color: var(--success);"><fmt:formatNumber value="${attendancePct}" type="number" maxFractionDigits="1"/>%</span>
                            </div>
                            <div>
                                <span style="font-size: 0.8rem; color: var(--text-muted); display: block;">FEE STATUS</span>
                                <span style="font-size: 1.1rem; font-weight: 700; color: ${feeSummary.pendingFee > 0 ? 'var(--warning)' : 'var(--success)'};">${feeSummary.paymentStatus}</span>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Profile Grid -->
            <div style="display: grid; grid-template-columns: 1fr 2fr; gap: 2rem; align-items: flex-start;" class="animate-fade-in">
                <!-- Left Sidebar Details -->
                <div style="display: flex; flex-direction: column; gap: 2rem;">
                    <!-- Personal Info Card -->
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Student Details</div>
                        </div>
                        <div class="card-body" style="padding: 1.5rem; display: flex; flex-direction: column; gap: 1rem;">
                            <div>
                                <label style="font-size: 0.75rem; color: var(--text-muted); text-transform: uppercase; font-weight: 600; display: block;">Email</label>
                                <span style="color: var(--text-main); font-weight: 500;">${student.email}</span>
                            </div>
                            <div>
                                <label style="font-size: 0.75rem; color: var(--text-muted); text-transform: uppercase; font-weight: 600; display: block;">Phone</label>
                                <span style="color: var(--text-main); font-weight: 500;">${student.phone}</span>
                            </div>
                            <div>
                                <label style="font-size: 0.75rem; color: var(--text-muted); text-transform: uppercase; font-weight: 600; display: block;">Date of Birth</label>
                                <span style="color: var(--text-main); font-weight: 500;"><fmt:formatDate pattern="MMM dd, yyyy" value="${student.dob}" /></span>
                            </div>
                            <div>
                                <label style="font-size: 0.75rem; color: var(--text-muted); text-transform: uppercase; font-weight: 600; display: block;">Gender</label>
                                <span style="color: var(--text-main); font-weight: 500;">${student.gender}</span>
                            </div>
                            <div>
                                <label style="font-size: 0.75rem; color: var(--text-muted); text-transform: uppercase; font-weight: 600; display: block;">Admission Date</label>
                                <span style="color: var(--text-main); font-weight: 500;"><fmt:formatDate pattern="MMM dd, yyyy" value="${student.admissionDate}" /></span>
                            </div>
                            <div>
                                <label style="font-size: 0.75rem; color: var(--text-muted); text-transform: uppercase; font-weight: 600; display: block;">Address</label>
                                <span style="color: var(--text-main); font-size: 0.9rem; line-height: 1.4;">${student.address}</span>
                            </div>
                        </div>
                    </div>

                    <!-- Guardian Info Card -->
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Guardian Information</div>
                        </div>
                        <div class="card-body" style="padding: 1.5rem; display: flex; flex-direction: column; gap: 1rem;">
                            <div>
                                <label style="font-size: 0.75rem; color: var(--text-muted); text-transform: uppercase; font-weight: 600; display: block;">Guardian Name</label>
                                <span style="color: var(--text-main); font-weight: 500;">${student.parentName != null ? student.parentName : '-'}</span>
                            </div>
                            <div>
                                <label style="font-size: 0.75rem; color: var(--text-muted); text-transform: uppercase; font-weight: 600; display: block;">Contact Number</label>
                                <span style="color: var(--text-main); font-weight: 500;">${student.contactNumber != null ? student.contactNumber : '-'}</span>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Right Contents Details -->
                <div style="display: flex; flex-direction: column; gap: 2rem;">
                    
                    <!-- Fee Details Card -->
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Fee Summary</div>
                            <c:if test="${sessionScope.admin != null}">
                                <a href="${pageContext.request.contextPath}/fees/pay?studentId=${student.studentId}" class="btn btn-secondary" style="width: auto; padding: 0.4rem 0.8rem; font-size: 0.8rem;"><i class='bx bx-plus'></i> Record Payment</a>
                            </c:if>
                        </div>
                        <div class="card-body" style="padding: 1.5rem;">
                            <div style="display: flex; gap: 1.5rem; margin-bottom: 1.5rem; flex-wrap: wrap;">
                                <div style="background: rgba(255,255,255,0.02); border: 1px solid var(--border-dark); padding: 1rem; border-radius: 8px; flex: 1; min-width: 120px;">
                                    <span style="font-size: 0.8rem; color: var(--text-muted); display: block;">Total Tuition Fee</span>
                                    <strong style="font-size: 1.3rem; color: var(--text-main);">₹<fmt:formatNumber value="${feeSummary.totalFee}" type="number" minFractionDigits="2"/></strong>
                                </div>
                                <div style="background: rgba(34, 197, 94, 0.05); border: 1px solid rgba(34, 197, 94, 0.1); padding: 1rem; border-radius: 8px; flex: 1; min-width: 120px;">
                                    <span style="font-size: 0.8rem; color: var(--success); display: block;">Total Paid</span>
                                    <strong style="font-size: 1.3rem; color: var(--success);">₹<fmt:formatNumber value="${feeSummary.paidFee}" type="number" minFractionDigits="2"/></strong>
                                </div>
                                <div style="background: ${feeSummary.pendingFee > 0 ? 'rgba(245, 158, 11, 0.05)' : 'rgba(255,255,255,0.02)'}; border: 1px solid ${feeSummary.pendingFee > 0 ? 'rgba(245, 158, 11, 0.1)' : 'var(--border-dark)'}; padding: 1rem; border-radius: 8px; flex: 1; min-width: 120px;">
                                    <span style="font-size: 0.8rem; color: ${feeSummary.pendingFee > 0 ? 'var(--warning)' : 'var(--text-muted)'}; display: block;">Pending Balance</span>
                                    <strong style="font-size: 1.3rem; color: ${feeSummary.pendingFee > 0 ? 'var(--warning)' : 'var(--text-main)'};">₹<fmt:formatNumber value="${feeSummary.pendingFee}" type="number" minFractionDigits="2"/></strong>
                                </div>
                            </div>
                            <div style="display: flex; justify-content: space-between; font-size: 0.9rem; border-top: 1px solid var(--border-dark); padding-top: 1rem;">
                                <span>Academic Year: <strong>${feeSummary.academicYear != null ? feeSummary.academicYear : '-'}</strong></span>
                                <span>Due Date: <strong style="color: var(--danger);"><fmt:formatDate pattern="MMM dd, yyyy" value="${feeSummary.dueDate}" /></strong></span>
                            </div>
                        </div>
                    </div>

                    <!-- Academic Marks Summary Card -->
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Academic Results</div>
                        </div>
                        <div class="table-responsive">
                            <table>
                                <thead>
                                    <tr>
                                        <th>Subject</th>
                                        <th>Exam Type</th>
                                        <th>Max Marks</th>
                                        <th>Marks Obtained</th>
                                        <th>Percentage</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="mark" items="${listMarks}">
                                        <tr>
                                            <td><strong>${mark.subject}</strong></td>
                                            <td><span class="badge" style="background: rgba(99,102,241,0.08); color: var(--primary-light);">${mark.examType}</span></td>
                                            <td>${mark.maxMarks}</td>
                                            <td><strong style="color: var(--success);">${mark.marks}</strong></td>
                                            <td><strong><fmt:formatNumber value="${mark.percentage}" type="number" maxFractionDigits="1"/>%</strong></td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty listMarks}">
                                        <tr>
                                            <td colspan="5" style="text-align:center; padding:3rem; color: var(--text-muted);">
                                                <i class='bx bx-receipt' style="font-size: 2.5rem; display: block; margin-bottom: 0.5rem;"></i>
                                                No exam results uploaded for this student.
                                            </td>
                                        </tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>
