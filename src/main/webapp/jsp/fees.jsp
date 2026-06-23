<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Fee Management" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Fee Management - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            <div class="card animate-fade-in" style="margin-bottom: 2rem;">
                <div class="card-header" style="display: flex; justify-content: space-between; align-items: center;">
                    <div class="card-title">Fee Summaries</div>
                    <div style="display: flex; gap: 10px;">
                        <a href="${pageContext.request.contextPath}/fees/pay" class="btn btn-primary" style="width: auto;"><i class='bx bx-plus-circle'></i> Record Fee Payment</a>
                    </div>
                </div>

                <c:if test="${empty allFees}">
                    <div class="empty-state">
                        <div class="empty-icon"><i class='bx bx-money'></i></div>
                        <h3>No fee records found</h3>
                        <p>Fees are automatically initialized when students are created.</p>
                    </div>
                </c:if>

                <c:if test="${not empty allFees}">
                    <div class="table-responsive">
                        <table>
                            <thead>
                                <tr>
                                    <th>Student ID</th>
                                    <th>Name</th>
                                    <th>Class</th>
                                    <th>Total Fee</th>
                                    <th>Paid Fee</th>
                                    <th>Pending Fee</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="fee" items="${allFees}">
                                    <tr>
                                        <td><strong>${fee.studentId}</strong></td>
                                        <td>${fee.studentName}</td>
                                        <td><span class="badge" style="background: rgba(79, 70, 229, 0.1); color: var(--primary-color);">${fee.className}</span></td>
                                        <td><fmt:formatNumber value="${fee.totalFee}" type="currency" currencySymbol="$"/></td>
                                        <td><span class="badge badge-success"><fmt:formatNumber value="${fee.paidFee}" type="currency" currencySymbol="$"/></span></td>
                                        <td>
                                            <span class="badge ${fee.pendingFee > 0 ? 'badge-danger' : 'badge-success'}">
                                                <fmt:formatNumber value="${fee.pendingFee}" type="currency" currencySymbol="$"/>
                                            </span>
                                        </td>
                                        <td>
                                            <div class="action-btns">
                                                <a href="${pageContext.request.contextPath}/fees/pay?studentId=${fee.studentId}" class="btn btn-primary btn-sm" style="font-size: 0.8rem; padding: 0.4rem 0.8rem; width: auto;" title="Record Payment">Pay</a>
                                                <a href="${pageContext.request.contextPath}/fees/history?studentId=${fee.studentId}" class="btn btn-secondary btn-sm" style="font-size: 0.8rem; padding: 0.4rem 0.8rem; width: auto;" title="View History">History</a>
                                                <button class="btn btn-secondary btn-sm" style="font-size: 0.8rem; padding: 0.4rem 0.8rem; width: auto;" 
                                                        onclick="openUpdateTotalModal('${fee.studentId}', '${fee.studentName}', ${fee.totalFee})">Edit Total</button>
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

    <!-- Update Total Fee Modal -->
    <div class="modal-overlay" id="updateTotalModal">
        <div class="modal-content">
            <div class="modal-header">
                <div class="modal-title">Update Total Fee</div>
                <button class="modal-close" onclick="closeModal('updateTotalModal')">×</button>
            </div>
            <div class="modal-body">
                <form action="${pageContext.request.contextPath}/fees/update-total" method="post">
                    <input type="hidden" id="modalStudentId" name="studentId">
                    <div class="form-group">
                        <label>Student Name</label>
                        <input type="text" id="modalStudentName" class="form-control" readonly style="background: var(--bg-main); opacity: 0.8;">
                    </div>
                    <div class="form-group">
                        <label for="modalTotalFee">Total Fee ($)</label>
                        <input type="number" step="0.01" min="0" id="modalTotalFee" name="totalFee" class="form-control" required>
                    </div>
                    <div class="form-actions" style="margin-top: 1.5rem; padding-top: 1.5rem; border-top: 1px solid var(--border-soft);">
                        <button type="button" class="btn btn-secondary" onclick="closeModal('updateTotalModal')">Cancel</button>
                        <button type="submit" class="btn btn-primary" style="width: auto;">Update Fee</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/script.js"></script>
    <script>
        function openUpdateTotalModal(studentId, name, currentTotal) {
            document.getElementById('modalStudentId').value = studentId;
            document.getElementById('modalStudentName').value = name;
            document.getElementById('modalTotalFee').value = currentTotal;
            document.getElementById('updateTotalModal').classList.add('active');
        }
    </script>
</body>
</html>
