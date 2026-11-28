<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${ticket.ticketNumber}" /> - HelpDeskPro</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css?v=3" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />
<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <a href="${pageContext.request.contextPath}/dashboard" class="text-decoration-none small">&larr; Back to Dashboard</a>
            <h1 class="h4 fw-bold mt-1 mb-0">
                <span class="text-primary"><c:out value="${ticket.ticketNumber}" /></span> · <c:out value="${ticket.title}" />
            </h1>
        </div>
        <div class="d-flex gap-2">
            <span class="badge fs-6 ${ticket.priorityName == 'CRITICAL' ? 'bg-danger' : (ticket.priorityName == 'HIGH' ? 'bg-warning text-dark' : (ticket.priorityName == 'MEDIUM' ? 'bg-info text-dark' : 'bg-secondary'))}">
                <c:out value="${ticket.priorityName}" />
            </span>
            <span class="badge fs-6 bg-dark"><c:out value="${ticket.status}" /></span>
            <c:if test="${ticket.overdue}"><span class="badge fs-6 bg-danger">SLA Breached</span></c:if>
        </div>
    </div>

    <c:if test="${param.created == 'true'}"><div class="alert alert-success py-2 small">Incident ticket created successfully!</div></c:if>
    <c:if test="${param.assigned == 'true'}"><div class="alert alert-success py-2 small">Technician assignment updated!</div></c:if>
    <c:if test="${param.updated == 'true'}"><div class="alert alert-success py-2 small">Ticket status updated and logged to audit history!</div></c:if>
    <c:if test="${param.commented == 'true'}"><div class="alert alert-success py-2 small">Comment added.</div></c:if>
    <c:if test="${param.feedbackSaved == 'true'}"><div class="alert alert-success py-2 small">Thank you! Your satisfaction feedback has been recorded.</div></c:if>
    <c:if test="${not empty param.error}"><div class="alert alert-danger py-2 small"><c:out value="${param.error}" /></div></c:if>

    <div class="row g-4">
        <div class="col-lg-8">
            <div class="card border-0 shadow-sm p-4 mb-4" style="border-radius: 14px;">
                <h2 class="h6 fw-bold text-uppercase text-muted mb-2">Issue Description</h2>
                <p class="mb-0" style="white-space: pre-wrap;"><c:out value="${ticket.description}" /></p>
            </div>

            <div class="card border-0 shadow-sm p-4 mb-4" style="border-radius: 14px;">
                <h2 class="h6 fw-bold text-uppercase text-muted mb-3">Conversation &amp; Troubleshooting Notes</h2>

                <c:choose>
                    <c:when test="${empty comments}">
                        <p class="text-muted small mb-3">No comments yet. Start the conversation below.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="d-flex flex-column gap-3 mb-4">
                            <c:forEach var="cm" items="${comments}">
                                <div class="p-3 rounded ${cm.internal ? 'bg-warning-subtle border border-warning' : 'bg-light'}">
                                    <div class="d-flex justify-content-between align-items-center mb-1">
                                        <div class="small fw-bold">
                                            <c:out value="${cm.authorName}" />
                                            <span class="badge bg-secondary ms-1"><c:out value="${cm.authorRole}" /></span>
                                            <c:if test="${cm.internal}"><span class="badge bg-warning text-dark ms-1">Internal IT Note</span></c:if>
                                        </div>
                                        <span class="text-muted" style="font-size: 0.75rem;">
                                            <c:out value="${fn:replace(fn:substring(cm.createdAt, 0, 16), 'T', ' ')}" />
                                        </span>
                                    </div>
                                    <div class="small" style="white-space: pre-wrap;"><c:out value="${cm.comment}" /></div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>

                <form method="post" action="${pageContext.request.contextPath}/tickets/comment">
                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                    <input type="hidden" name="ticketId" value="${ticket.ticketId}">
                    <div class="mb-2">
                        <textarea name="comment" rows="3" class="form-control" required placeholder="Add a reply or troubleshooting update..."></textarea>
                    </div>
                    <div class="d-flex justify-content-between align-items-center">
                        <div>
                            <c:if test="${sessionScope.currentUser.roleName != 'EMPLOYEE'}">
                                <div class="form-check">
                                    <input class="form-check-input" type="checkbox" name="isInternal" value="true" id="internalCheck">
                                    <label class="form-check-label small text-muted" for="internalCheck">
                                        Internal IT Note (hidden from Employee)
                                    </label>
                                </div>
                            </c:if>
                        </div>
                        <button type="submit" class="btn btn-primary btn-sm px-3">Post Comment</button>
                    </div>
                </form>
            </div>

            <div class="card border-0 shadow-sm p-4" style="border-radius: 14px;">
                <h2 class="h6 fw-bold text-uppercase text-muted mb-3">Status Audit Timeline</h2>
                <ul class="list-group list-group-flush small">
                    <c:forEach var="h" items="${historyList}">
                        <li class="list-group-item px-0 d-flex justify-content-between">
                            <div>
                                <span class="fw-semibold"><c:out value="${h.changedByName}" /></span>
                                changed status
                                <c:if test="${not empty h.oldStatus}">from <code><c:out value="${h.oldStatus}" /></code></c:if>
                                to <code><c:out value="${h.newStatus}" /></code>
                                <c:if test="${not empty h.note}"> — <span class="text-muted"><c:out value="${h.note}" /></span></c:if>
                            </div>
                            <span class="text-muted text-nowrap ms-2">
                                <c:out value="${fn:replace(fn:substring(h.changedAt, 0, 16), 'T', ' ')}" />
                            </span>
                        </li>
                    </c:forEach>
                </ul>
            </div>
        </div>

        <div class="col-lg-4">
            <div class="card border-0 shadow-sm p-4 mb-4" style="border-radius: 14px;">
                <h2 class="h6 fw-bold text-uppercase text-muted mb-3">SLA &amp; Ticket Info</h2>
                <dl class="row small mb-0">
                    <dt class="col-5 text-muted">Category</dt><dd class="col-7"><c:out value="${ticket.categoryName}" /></dd>
                    <dt class="col-5 text-muted">Requester</dt><dd class="col-7"><c:out value="${ticket.employeeName}" /></dd>
                    <dt class="col-5 text-muted">Technician</dt><dd class="col-7"><c:out value="${empty ticket.assignedTechnicianName ? 'Unassigned' : ticket.assignedTechnicianName}" /></dd>
                    <dt class="col-5 text-muted">Created</dt><dd class="col-7"><c:out value="${fn:replace(fn:substring(ticket.createdAt, 0, 16), 'T', ' ')}" /></dd>
                    <dt class="col-5 text-muted">Response SLA</dt><dd class="col-7"><c:out value="${fn:replace(fn:substring(ticket.responseDueAt, 0, 16), 'T', ' ')}" /></dd>
                    <dt class="col-5 text-muted">Resolve SLA</dt><dd class="col-7 fw-semibold ${ticket.overdue ? 'text-danger' : ''}"><c:out value="${fn:replace(fn:substring(ticket.resolutionDueAt, 0, 16), 'T', ' ')}" /></dd>
                    <c:if test="${not empty ticket.resolvedAt}">
                        <dt class="col-5 text-muted">Resolved At</dt><dd class="col-7 text-success"><c:out value="${fn:replace(fn:substring(ticket.resolvedAt, 0, 16), 'T', ' ')}" /></dd>
                    </c:if>
                </dl>
            </div>

            <c:if test="${sessionScope.currentUser.roleName == 'ADMIN'}">
                <div class="card border-0 shadow-sm p-4 mb-4" style="border-radius: 14px;">
                    <h2 class="h6 fw-bold text-uppercase text-muted mb-3">Assign Technician</h2>
                    <form method="post" action="${pageContext.request.contextPath}/tickets/assign">
                        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                        <input type="hidden" name="ticketId" value="${ticket.ticketId}">
                        <div class="mb-3">
                            <select name="technicianId" class="form-select form-select-sm" required>
                                <option value="">Select specialist...</option>
                                <optgroup label="Recommended (${fn:escapeXml(ticket.categoryName)})">
                                    <c:forEach var="tech" items="${technicians}">
                                        <c:if test="${tech.specialtyCategoryId == ticket.categoryId}">
                                            <option value="${tech.userId}" ${ticket.assignedTechnicianId == tech.userId ? 'selected' : ''}>
                                                &#9733; <c:out value="${tech.fullName}" /> (<c:out value="${tech.specialtyCategoryName}" />)
                                            </option>
                                        </c:if>
                                    </c:forEach>
                                </optgroup>
                                <optgroup label="Other IT Technicians">
                                    <c:forEach var="tech" items="${technicians}">
                                        <c:if test="${tech.specialtyCategoryId != ticket.categoryId}">
                                            <option value="${tech.userId}" ${ticket.assignedTechnicianId == tech.userId ? 'selected' : ''}>
                                                <c:out value="${tech.fullName}" /><c:if test="${not empty tech.specialtyCategoryName}"> (<c:out value="${tech.specialtyCategoryName}" />)</c:if>
                                            </option>
                                        </c:if>
                                    </c:forEach>
                                </optgroup>
                            </select>
                        </div>
                        <button type="submit" class="btn btn-dark btn-sm w-100">Save Assignment</button>
                    </form>
                </div>
            </c:if>

            <c:if test="${sessionScope.currentUser.roleName == 'TECHNICIAN' or sessionScope.currentUser.roleName == 'ADMIN'}">
                <div class="card border-0 shadow-sm p-4 mb-4" style="border-radius: 14px;">
                    <h2 class="h6 fw-bold text-uppercase text-muted mb-3">Update Ticket Status</h2>
                    <form method="post" action="${pageContext.request.contextPath}/tickets/status">
                        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                        <input type="hidden" name="ticketId" value="${ticket.ticketId}">
                        <div class="mb-2">
                            <select name="status" class="form-select form-select-sm" required>
                                <option value="IN_PROGRESS" ${ticket.status == 'IN_PROGRESS' ? 'selected' : ''}>IN_PROGRESS</option>
                                <option value="PENDING" ${ticket.status == 'PENDING' ? 'selected' : ''}>PENDING</option>
                                <option value="RESOLVED" ${ticket.status == 'RESOLVED' ? 'selected' : ''}>RESOLVED</option>
                                <option value="CLOSED" ${ticket.status == 'CLOSED' ? 'selected' : ''}>CLOSED</option>
                            </select>
                        </div>
                        <div class="mb-3">
                            <input type="text" name="note" class="form-control form-control-sm" placeholder="Resolution or status note...">
                        </div>
                        <button type="submit" class="btn btn-primary btn-sm w-100">Update Status</button>
                    </form>
                </div>
            </c:if>

            <c:if test="${sessionScope.currentUser.roleName == 'EMPLOYEE'}">
                <div class="card border-0 shadow-sm p-4 mb-4" style="border-radius: 14px;">
                    <h2 class="h6 fw-bold text-uppercase text-muted mb-3">Employee Actions</h2>
                    <c:choose>
                        <c:when test="${ticket.status == 'RESOLVED'}">
                            <form method="post" action="${pageContext.request.contextPath}/tickets/status" class="mb-2">
                                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                <input type="hidden" name="ticketId" value="${ticket.ticketId}">
                                <input type="hidden" name="status" value="CLOSED">
                                <input type="hidden" name="note" value="Confirmed fix by employee">
                                <button type="submit" class="btn btn-success btn-sm w-100">Confirm &amp; Close Ticket</button>
                            </form>
                            <form method="post" action="${pageContext.request.contextPath}/tickets/status">
                                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                <input type="hidden" name="ticketId" value="${ticket.ticketId}">
                                <input type="hidden" name="status" value="REOPENED">
                                <input type="hidden" name="note" value="Issue still persists">
                                <button type="submit" class="btn btn-outline-warning btn-sm w-100">Reopen Ticket</button>
                            </form>
                        </c:when>
                        <c:when test="${ticket.status == 'OPEN'}">
                            <form method="post" action="${pageContext.request.contextPath}/tickets/status">
                                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                <input type="hidden" name="ticketId" value="${ticket.ticketId}">
                                <input type="hidden" name="status" value="CANCELLED">
                                <input type="hidden" name="note" value="Cancelled by employee">
                                <button type="submit" class="btn btn-outline-danger btn-sm w-100">Cancel Ticket</button>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <p class="text-muted small mb-0">No status actions available right now.</p>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:if>

            <c:if test="${not empty existingFeedback}">
                <div class="card border-0 shadow-sm p-4" style="border-radius: 14px;">
                    <h2 class="h6 fw-bold text-uppercase text-muted mb-2">Employee Satisfaction Rating</h2>
                    <div class="fs-5 fw-bold text-warning mb-1">${existingFeedback.rating} / 5 &#9733;</div>
                    <c:if test="${not empty existingFeedback.comments}">
                        <p class="small text-muted mb-0"><c:out value="${existingFeedback.comments}" /></p>
                    </c:if>
                </div>
            </c:if>

            <c:if test="${empty existingFeedback and sessionScope.currentUser.roleName == 'EMPLOYEE' and (ticket.status == 'RESOLVED' or ticket.status == 'CLOSED')}">
                <div class="card border-0 shadow-sm p-4" style="border-radius: 14px;">
                    <h2 class="h6 fw-bold text-uppercase text-muted mb-3">Rate Support Experience</h2>
                    <form method="post" action="${pageContext.request.contextPath}/tickets/feedback">
                        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                        <input type="hidden" name="ticketId" value="${ticket.ticketId}">
                        <div class="mb-2">
                            <select name="rating" class="form-select form-select-sm" required>
                                <option value="5">5 - Excellent</option>
                                <option value="4">4 - Good</option>
                                <option value="3">3 - Average</option>
                                <option value="2">2 - Below Expectations</option>
                                <option value="1">1 - Poor</option>
                            </select>
                        </div>
                        <div class="mb-3">
                            <textarea name="comments" rows="2" class="form-control form-control-sm" placeholder="Optional feedback for IT support..."></textarea>
                        </div>
                        <button type="submit" class="btn btn-warning btn-sm w-100 fw-semibold">Submit Feedback</button>
                    </form>
                </div>
            </c:if>
        </div>
    </div>
</div>
</body>
</html>