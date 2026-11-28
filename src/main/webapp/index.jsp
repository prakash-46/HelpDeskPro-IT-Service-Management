<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not empty sessionScope.currentUser}">
    <c:redirect url="/dashboard" />
</c:if>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>HelpDeskPro - Enterprise IT Service Desk</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css?v=3" rel="stylesheet">
</head>
<body class="login-bg d-flex align-items-center justify-content-center min-vh-100 p-3">
    <div class="card border-0 shadow-lg overflow-hidden login-card text-center" style="max-width: 600px; width: 100%;">
        <div class="brand-panel text-white p-5">
            <span class="orb orb-1"></span>
            <span class="orb orb-2"></span>
            <span class="orb orb-3"></span>
            <div class="brand-content">
                <div class="d-inline-flex align-items-center gap-2 px-3 py-1 rounded-pill small mb-3"
                     style="background: rgba(255,255,255,0.16);">
                    <span class="pulse-dot"></span>
                    <span>Enterprise ITSM Platform</span>
                </div>
                <h1 class="display-6 fw-bold mb-2">HelpDeskPro</h1>
                <p class="opacity-75 mb-0">Report. Assign. Resolve. Improve.</p>
            </div>
        </div>
        <div class="p-4 p-md-5 bg-white">
            <p class="text-muted mb-4 stagger-1">
                Centralized IT incident tracking with automated SLA deadlines, specialist routing, audit trails, and real-time analytics.
            </p>
            <div class="d-grid gap-2 d-sm-flex justify-content-sm-center stagger-2">
                <a href="${pageContext.request.contextPath}/login" class="btn btn-primary px-4 py-2 fw-semibold btn-animated">Sign In</a>
                <a href="${pageContext.request.contextPath}/register" class="btn btn-outline-secondary px-4 py-2 fw-semibold">Employee Registration</a>
            </div>
        </div>
    </div>
</body>
</html>