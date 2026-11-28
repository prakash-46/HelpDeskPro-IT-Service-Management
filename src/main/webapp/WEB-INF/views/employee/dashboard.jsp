<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Employee Dashboard - HelpDeskPro</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css?v=3" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />
<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h1 class="h4 fw-bold mb-0">Employee Service Portal</h1>
            <p class="text-muted small mb-0">Welcome, <c:out value="${sessionScope.currentUser.fullName}" /> · <c:out value="${sessionScope.currentUser.departmentName}" /></p>
        </div>
        <a href="${pageContext.request.contextPath}/tickets/create" class="btn btn-primary fw-semibold">+ Raise Incident Ticket</a>
    </div>

    <div class="row g-3 mb-4">
        <div class="col-6 col-md-3"><div class="card kpi-card p-3"><div class="text-muted small">My Tickets</div><div class="h3 fw-bold mb-0">${totalCount}</div></div></div>
        <div class="col-6 col-md-3"><div class="card kpi-card p-3"><div class="text-muted small">Open / Assigned</div><div class="h3 fw-bold text-primary mb-0">${openCount}</div></div></div>
        <div class="col-6 col-md-3"><div class="card kpi-card p-3"><div class="text-muted small">In Progress</div><div class="h3 fw-bold text-warning mb-0">${inProgressCount}</div></div></div>
        <div class="col-6 col-md-3"><div class="card kpi-card p-3"><div class="text-muted small">Resolved / Closed</div><div class="h3 fw-bold text-success mb-0">${resolvedCount}</div></div></div>
    </div>

    <div class="card border-0 shadow-sm" style="border-radius: 14px;">
        <div class="card-header bg-white py-3 fw-bold">My Reported Incidents</div>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light small">
                    <tr>
                        <th>Ticket #</th><th>Title</th><th>Category</th><th>Priority</th><th>Status</th><th>Assigned To</th><th>SLA Due</th><th></th>
                    </tr>
                </thead>
                <tbody class="small">
                    <c:choose>
                        <c:when test="${empty tickets}">
                            <tr><td colspan="8" class="text-center text-muted py-4">No incidents reported yet. Click <strong>+ Raise Incident Ticket</strong> to create your first one.</td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="t" items="${tickets}">
                                <tr>
                                    <td class="fw-semibold"><c:out value="${t.ticketNumber}" /></td>
                                    <td><c:out value="${t.title}" /></td>
                                    <td><c:out value="${t.categoryName}" /></td>
                                    <td>
                                        <span class="badge ${t.priorityName == 'CRITICAL' ? 'bg-danger' : (t.priorityName == 'HIGH' ? 'bg-warning text-dark' : (t.priorityName == 'MEDIUM' ? 'bg-info text-dark' : 'bg-secondary'))}">
                                            <c:out value="${t.priorityName}" />
                                        </span>
                                    </td>
                                    <td><span class="badge bg-dark-subtle text-dark"><c:out value="${t.status}" /></span></td>
                                    <td><c:out value="${empty t.assignedTechnicianName ? 'Unassigned' : t.assignedTechnicianName}" /></td>
                                    <td>
                                        <c:out value="${fn:replace(fn:substring(t.resolutionDueAt, 0, 16), 'T', ' ')}" />
                                        <c:if test="${t.overdue}"><span class="badge bg-danger ms-1">SLA Breached</span></c:if>
                                    </td>
                                    <td class="text-end">
                                        <a href="${pageContext.request.contextPath}/tickets/details?id=${t.ticketId}" class="btn btn-outline-primary btn-sm">View</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>