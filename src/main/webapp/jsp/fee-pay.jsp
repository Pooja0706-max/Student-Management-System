<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Record Fee Payment" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pay Fees - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            <div class="card animate-fade-in form-card" style="max-width: 600px; margin: 2rem auto;">
                <div class="card-header">
                    <div class="card-title">Record Fee Payment</div>
                </div>
                <div class="card-body" style="padding: 2rem;">
                    <!-- Select Student -->
                    <div class="form-group">
                        <label for="studentSelect">Select Student</label>
                        <select id="studentSelect" class="form-control" onchange="loadStudentFee(this.value)">
                            <option value="">Choose a student...</option>
                            <c:forEach var="student" items="${listStudents}">
                                <option value="${student.studentId}" <c:if test="${feeSummary.studentId == student.studentId}">selected</c:if>>
                                    ${student.name} (${student.studentId})
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <c:if test="${not empty feeSummary}">
                        <div style="background: var(--bg-main); border: 1px solid var(--border-soft); border-radius: 8px; padding: 1.5rem; margin-bottom: 2rem;" class="animate-fade-in">
                            <h4 style="margin-top: 0; margin-bottom: 1rem; color: var(--text-main);">Current Fee Status</h4>
                            <div style="display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 1rem; text-align: center;">
                                <div>
                                    <div style="font-size: 0.85rem; color: var(--text-muted);">Total Fee</div>
                                    <div style="font-size: 1.25rem; font-weight: 700; color: var(--text-main);">
                                        <fmt:formatNumber value="${feeSummary.totalFee}" type="currency" currencySymbol="$"/>
                                    </div>
                                </div>
                                <div>
                                    <div style="font-size: 0.85rem; color: var(--text-muted);">Paid Fee</div>
                                    <div style="font-size: 1.25rem; font-weight: 700; color: var(--success);">
                                        <fmt:formatNumber value="${feeSummary.paidFee}" type="currency" currencySymbol="$"/>
                                    </div>
                                </div>
                                <div>
                                    <div style="font-size: 0.85rem; color: var(--text-muted);">Pending Balance</div>
                                    <div style="font-size: 1.25rem; font-weight: 700; color: var(--danger);">
                                        <fmt:formatNumber value="${feeSummary.pendingFee}" type="currency" currencySymbol="$"/>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <form action="${pageContext.request.contextPath}/fees/record" method="post">
                            <input type="hidden" name="studentId" value="${feeSummary.studentId}">

                            <div class="form-row">
                                <div class="form-group">
                                    <label for="amountPaid">Amount Paid ($)</label>
                                    <input type="number" step="0.01" min="0.01" max="${feeSummary.pendingFee}" id="amountPaid" name="amountPaid" class="form-control" required placeholder="Enter amount">
                                </div>
                                <div class="form-group">
                                    <label for="paymentDate">Payment Date</label>
                                    <input type="date" id="paymentDate" name="paymentDate" class="form-control" required>
                                </div>
                            </div>

                            <div class="form-row">
                                <div class="form-group">
                                    <label for="paymentMethod">Payment Method</label>
                                    <select id="paymentMethod" name="paymentMethod" class="form-control" required>
                                        <option value="Cash">Cash</option>
                                        <option value="Bank Transfer">Bank Transfer</option>
                                        <option value="Credit Card">Credit Card</option>
                                        <option value="Online Payment">Online Payment</option>
                                    </select>
                                </div>
                                <div class="form-group">
                                    <label for="remarks">Remarks</label>
                                    <input type="text" id="remarks" name="remarks" class="form-control" placeholder="E.g., Term 1 Fee">
                                </div>
                            </div>

                            <div class="form-actions" style="margin-top: 2rem; padding-top: 1.5rem; border-top: 1px solid var(--border-soft);">
                                <a href="${pageContext.request.contextPath}/fees" class="btn btn-secondary" style="padding: 0.75rem 1.5rem; border-radius: 8px;">Cancel</a>
                                <button type="submit" class="btn btn-primary" style="width: auto;" <c:if test="${feeSummary.pendingFee <= 0}">disabled</c:if>>Record Payment</button>
                            </div>
                        </form>
                    </c:if>
                </div>
            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/script.js"></script>
    <script>
        function loadStudentFee(studentId) {
            if (studentId) {
                window.location.href = "${pageContext.request.contextPath}/fees/pay?studentId=" + studentId;
            } else {
                window.location.href = "${pageContext.request.contextPath}/fees/pay";
            }
        }

        document.addEventListener('DOMContentLoaded', () => {
            const dateInput = document.getElementById('paymentDate');
            if (dateInput && !dateInput.value) {
                const today = new Date().toISOString().split('T')[0];
                dateInput.value = today;
            }
        });
    </script>
</body>
</html>
