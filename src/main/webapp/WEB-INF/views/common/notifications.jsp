<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Notifications - HelpDeskPro</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css?v=3" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />
<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h1 class="h4 fw-bold mb-0">Notifications &amp; Alerts</h1>
            <p class="text-muted small mb-0">Stay updated on ticket assignments and status changes.</p>
        </div>
        <form method="post" action="${pageContext.request.contextPath}/notifications/read">
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
            <input type="hidden" name="action" value="all">
            <button type="submit" class="btn btn-outline-secondary btn-sm">Mark All Read</button>
        </form>
    </div>

    <div class="card border-0 shadow-sm" style="border-radius: 14px;">
        <ul class="list-group list-group-flush">
            <c:choose>
                <c:when test="${empty notifications}">
                    <li class="list-group-item text-center text-muted py-4 small">No notifications yet.</li>
                </c:when>
                <c:otherwise>
                    <c:forEach var="n" items="${notifications}">
                        <li class="list-group-item d-flex justify-content-between align-items-center py-3 ${n.read ? '' : 'bg-primary-subtle'}">
                            <div>
                                <div class="small ${n.read ? 'text-muted' : 'fw-semibold'}">
                                    <c:out value="${n.message}" />
                                </div>
                                <div class="text-muted" style="font-size: 0.75rem;">
                                    <c:out value="${fn:replace(fn:substring(n.createdAt, 0, 16), 'T', ' ')}" />
                                </div>
                            </div>
                            <div class="d-flex gap-2">
                                <c:if test="${not empty n.ticketId}">
                                    <a href="${pageContext.request.contextPath}/tickets/details?id=${n.ticketId}" class="btn btn-outline-primary btn-sm">Open Ticket</a>
                                </c:if>
                                <c:if test="${not n.read}">
                                    <form method="post" action="${pageContext.request.contextPath}/notifications/read" class="m-0">
                                        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                        <input type="hidden" name="notificationId" value="${n.notificationId}">
                                        <button type="submit" class="btn btn-light btn-sm">Mark Read</button>
                                    </form>
                                </c:if>
                            </div>
                        </li>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </ul>
    </div>
</div>
</body>
</html>