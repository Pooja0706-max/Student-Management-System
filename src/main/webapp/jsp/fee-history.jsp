<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Payment History" scope="request" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Payment History - Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <jsp:include page="sidebar.jsp" />

    <div class="main-content">
        <jsp:include page="topbar.jsp" />

        <div class="content-wrapper">
            <div class="card animate-fade-in" style="margin-bottom: 2rem;">
                <div class="card-header">
                    <div class="card-title">Search Payment History</div>
                </div>
                <div class="card-body" style="padding: 2rem;">
                    <form action="${pageContext.request.contextPath}/fees/history" method="get" style="display: flex; gap: 1rem; align-items: flex-end; max-width: 500px;">
                        <div class="form-group" style="margin-bottom: 0; flex-grow: 1;">
                            <label for="studentId">Student ID</label>
                            <input type="text" id="studentId" name="studentId" class="form-control" value="${searchedStudentId}" required placeholder="E.g., S101">
                        </div>
                        <button type="submit" class="btn btn-primary" style="width: auto;">View History</button>
                    </form>
                </div>
            </div>

            <c:if test="${not empty searchedStudentId}">
                <c:choose>
                    <c:when test="${empty feeSummary}">
                        <div class="alert alert-danger animate-fade-in" style="border-radius: 12px; margin-bottom: 2rem;">
                            No student or fee summary found for ID: <strong>${searchedStudentId}</strong>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <!-- Student Fee Summary Card -->
                        <div class="card animate-fade-in" style="margin-bottom: 2rem;">
                            <div class="card-header">
                                <div class="card-title">Fee Account Summary: ${feeSummary.studentName}</div>
                            </div>
                            <div class="card-body" style="padding: 2rem;">
                                <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 1.5rem; text-align: center;">
                                    <div style="background: var(--bg-main); border: 1px solid var(--border-soft); border-radius: 8px; padding: 1.5rem;">
                                        <div style="font-size: 0.85rem; color: var(--text-muted); margin-bottom: 0.5rem;">Total Fee</div>
                                        <div style="font-size: 1.5rem; font-weight: 700; color: var(--text-main);">
                                            <fmt:formatNumber value="${feeSummary.totalFee}" type="currency" currencySymbol="$"/>
                                        </div>
                                    </div>
                                    <div style="background: var(--bg-main); border: 1px solid var(--border-soft); border-radius: 8px; padding: 1.5rem;">
                                        <div style="font-size: 0.85rem; color: var(--text-muted); margin-bottom: 0.5rem;">Paid Amount</div>
                                        <div style="font-size: 1.5rem; font-weight: 700; color: var(--success);">
                                            <fmt:formatNumber value="${feeSummary.paidFee}" type="currency" currencySymbol="$"/>
                                        </div>
                                    </div>
                                    <div style="background: var(--bg-main); border: 1px solid var(--border-soft); border-radius: 8px; padding: 1.5rem;">
                                        <div style="font-size: 0.85rem; color: var(--text-muted); margin-bottom: 0.5rem;">Outstanding Balance</div>
                                        <div style="font-size: 1.5rem; font-weight: 700; color: var(--danger);">
                                            <fmt:formatNumber value="${feeSummary.pendingFee}" type="currency" currencySymbol="$"/>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- Payment History Table -->
                        <div class="card animate-fade-in">
                            <div class="card-header">
                                <div class="card-title">Transactions Ledger</div>
                            </div>
                            
                            <c:if test="${empty paymentHistory}">
                                <div class="empty-state" style="padding: 3rem;">
                                    <div class="empty-icon"><i class='bx bx-history'></i></div>
                                    <h3>No transactions found</h3>
                                    <p>There are no recorded fee payments for this student yet.</p>
                                </div>
                            </c:if>

                            <c:if test="${not empty paymentHistory}">
                                <div class="table-responsive">
                                    <table>
                                        <thead>
                                            <tr>
                                                <th>Receipt ID</th>
                                                <th>Date</th>
                                                <th>Amount Paid</th>
                                                <th>Method</th>
                                                <th>Remarks</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="payment" items="${paymentHistory}">
                                                <tr>
                                                    <td><span class="badge" style="background: var(--bg-main); color: var(--text-main);">#${payment.paymentId}</span></td>
                                                    <td><fmt:formatDate pattern="MMM dd, yyyy" value="${payment.paymentDate}" /></td>
                                                    <td><strong style="color: var(--success);"><fmt:formatNumber value="${payment.amountPaid}" type="currency" currencySymbol="$"/></strong></td>
                                                    <td><span class="badge" style="background: rgba(79, 70, 229, 0.1); color: var(--primary-color);">${payment.paymentMethod}</span></td>
                                                    <td>${payment.remarks}</td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                            </c:if>
                        </div>
                    </c:otherwise>
                </c:choose>
            </c:if>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>
