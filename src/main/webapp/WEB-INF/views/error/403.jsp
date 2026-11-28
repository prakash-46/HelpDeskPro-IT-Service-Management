<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>403 Access Denied - HelpDeskPro</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light d-flex align-items-center justify-content-center vh-100">
    <div class="card shadow-sm border-0 p-5 text-center" style="max-width: 460px;">
        <h1 class="display-5 fw-bold text-danger">403</h1>
        <h2 class="h5 mb-2">Access Denied</h2>
        <p class="text-muted small mb-4"><c:out value="${empty errorMessage ? 'You do not have permission to view this page.' : errorMessage}" /></p>
        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary">Return to My Dashboard</a>
    </div>
</body>
</html>