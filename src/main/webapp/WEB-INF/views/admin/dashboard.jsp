<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin Command Center - HelpDeskPro</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css?v=3" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />
<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h1 class="h4 fw-bold mb-0">Administrator Command Center</h1>
            <p class="text-muted small mb-0">Monitor incidents, route to problem specialists, and enforce SLA compliance</p>
        </div>
        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/admin/technicians" class="btn btn-outline-dark btn-sm fw-semibold">Manage Technicians</a>
            <a href="${pageContext.request.contextPath}/tickets/create" class="btn btn-primary btn-sm fw-semibold">+ New Ticket</a>
        </div>
    </div>

    <c:if test="${param.assigned == 'true'}">
        <div class="alert alert-success py-2 small">Technician assigned and notification sent!</div>
    </c:if>

    <div class="row g-3 mb-4">
        <div class="col-6 col-md"><div class="card kpi-card p-3"><div class="text-muted small">Total Tickets</div><div class="h3 fw-bold mb-0">${totalCount}</div></div></div>
        <div class="col-6 col-md"><div class="card kpi-card p-3"><div class="text-muted small">Open / Assigned</div><div class="h3 fw-bold text-primary mb-0">${openCount}</div></div></div>
        <div class="col-6 col-md"><div class="card kpi-card p-3"><div class="text-muted small">In Progress</div><div class="h3 fw-bold text-warning mb-0">${inProgressCount}</div></div></div>
        <div class="col-6 col-md"><div class="card kpi-card p-3"><div class="text-muted small">Resolved / Closed</div><div class="h3 fw-bold text-success mb-0">${resolvedCount}</div></div></div>
        <div class="col-12 col-md"><div class="card kpi-card p-3"><div class="text-muted small">SLA Breached</div><div class="h3 fw-bold text-danger mb-0">${overdueCount}</div></div></div>
    </div>

    <div class="mb-3 d-flex flex-wrap gap-2">
        <c:forEach var="st" items="${fn:split('ALL,OPEN,ASSIGNED,IN_PROGRESS,PENDING,RESOLVED,CLOSED', ',')}">
            <a href="${pageContext.request.contextPath}/admin/dashboard?status=${st}"
               class="btn btn-sm ${selectedStatus == st ? 'btn-dark' : 'btn-outline-secondary'}">
                <c:out value="${st}" />
            </a>
        </c:forEach>
    </div>

    <div class="card border-0 shadow-sm" style="border-radius: 14px;">
        <div class="card-header bg-white py-3 fw-bold">All Organization Incidents</div>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light small">
                    <tr>
                        <th>Ticket #</th><th>Title</th><th>Requester</th><th>Priority</th><th>Status</th><th>Assign Technician (By Problem)</th><th>SLA Due</th><th></th>
                    </tr>
                </thead>
                <tbody class="small">
                    <c:choose>
                        <c:when test="${empty tickets}">
                            <tr><td colspan="8" class="text-center text-muted py-4">No incidents match this filter.</td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="t" items="${tickets}">
                                <tr>
                                    <td class="fw-semibold"><c:out value="${t.ticketNumber}" /></td>
                                    <td>
                                        <div class="fw-semibold"><c:out value="${t.title}" /></div>
                                        <div class="text-muted" style="font-size: 0.75rem;"><c:out value="${t.categoryName}" /></div>
                                    </td>
                                    <td><c:out value="${t.employeeName}" /></td>
                                    <td>
                                        <span class="badge ${t.priorityName == 'CRITICAL' ? 'bg-danger' : (t.priorityName == 'HIGH' ? 'bg-warning text-dark' : (t.priorityName == 'MEDIUM' ? 'bg-info text-dark' : 'bg-secondary'))}">
                                            <c:out value="${t.priorityName}" />
                                        </span>
                                    </td>
                                    <td><span class="badge bg-dark-subtle text-dark"><c:out value="${t.status}" /></span></td>
                                    <td style="min-width: 260px;">
                                        <form method="post" action="${pageContext.request.contextPath}/tickets/assign" class="d-flex gap-1">
                                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                            <input type="hidden" name="ticketId" value="${t.ticketId}">
                                            <input type="hidden" name="source" value="dashboard">
                                            <select name="technicianId" class="form-select form-select-sm" required>
                                                <option value="">Select specialist...</option>
                                                <optgroup label="Recommended (${fn:escapeXml(t.categoryName)})">
                                                    <c:forEach var="tech" items="${technicians}">
                                                        <c:if test="${tech.specialtyCategoryId == t.categoryId}">
                                                            <option value="${tech.userId}" ${t.assignedTechnicianId == tech.userId ? 'selected' : ''}>
                                                                &#9733; <c:out value="${tech.fullName}" /> (<c:out value="${tech.specialtyCategoryName}" />)
                                                            </option>
                                                        </c:if>
                                                    </c:forEach>
                                                </optgroup>
                                                <optgroup label="Other IT Technicians">
                                                    <c:forEach var="tech" items="${technicians}">
                                                        <c:if test="${tech.specialtyCategoryId != t.categoryId}">
                                                            <option value="${tech.userId}" ${t.assignedTechnicianId == tech.userId ? 'selected' : ''}>
                                                                <c:out value="${tech.fullName}" /><c:if test="${not empty tech.specialtyCategoryName}"> (<c:out value="${tech.specialtyCategoryName}" />)</c:if>
                                                            </option>
                                                        </c:if>
                                                    </c:forEach>
                                                </optgroup>
                                            </select>
                                            <button type="submit" class="btn btn-outline-primary btn-sm">Assign</button>
                                        </form>
                                    </td>
                                    <td>
                                        <c:out value="${fn:replace(fn:substring(t.resolutionDueAt, 0, 16), 'T', ' ')}" />
                                        <c:if test="${t.overdue}"><span class="badge bg-danger ms-1">Overdue</span></c:if>
                                    </td>
                                    <td class="text-end">
                                        <a href="${pageContext.request.contextPath}/tickets/details?id=${t.ticketId}" class="btn btn-outline-dark btn-sm">Details</a>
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