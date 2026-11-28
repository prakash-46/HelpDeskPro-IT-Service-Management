<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="navbar navbar-expand-lg navbar-dark bg-dark shadow-sm">
    <div class="container">
        <a class="navbar-brand fw-bold d-flex align-items-center gap-2" href="${pageContext.request.contextPath}/dashboard">
            <span class="pulse-dot"></span>
            <span>HelpDeskPro</span>
        </a>
        <div class="navbar-nav me-auto flex-row gap-3">
            <a class="nav-link text-white-50" href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
            <a class="nav-link text-white-50" href="${pageContext.request.contextPath}/tickets/create">+ New Ticket</a>
            <c:if test="${sessionScope.currentUser.roleName == 'ADMIN'}">
                <a class="nav-link text-info" href="${pageContext.request.contextPath}/admin/technicians">Technicians</a>
                <a class="nav-link text-warning" href="${pageContext.request.contextPath}/admin/reports">Reports &amp; KPIs</a>
            </c:if>
            <a class="nav-link text-white-50" href="${pageContext.request.contextPath}/notifications">
                Alerts
                <c:if test="${unreadNotifications > 0}">
                    <span class="badge rounded-pill bg-danger ms-1">${unreadNotifications}</span>
                </c:if>
            </a>
        </div>
        <div class="d-flex align-items-center gap-3">
            <span class="badge bg-primary"><c:out value="${sessionScope.currentUser.roleName}" /></span>
            <span class="text-white-50 small d-none d-md-inline">
                <c:out value="${sessionScope.currentUser.fullName}" />
            </span>
            <form method="post" action="${pageContext.request.contextPath}/logout" class="m-0">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                <button type="submit" class="btn btn-outline-light btn-sm">Logout</button>
            </form>
        </div>
    </div>
</nav>
<script src="${pageContext.request.contextPath}/assets/js/animations.js?v=3"></script>