<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Employee Registration - HelpDeskPro</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css?v=3" rel="stylesheet">
</head>
<body class="login-bg d-flex align-items-center min-vh-100 py-4">
<div class="container">
    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-5">
            <div class="card border-0 shadow-lg p-4 p-lg-5 login-card">
                <div class="stagger-1">
                    <h1 class="h4 fw-bold mb-1">Employee Registration</h1>
                    <p class="text-muted small mb-4">Create your HelpDeskPro account to report and track IT incidents.</p>
                </div>

                <c:if test="${not empty error}">
                    <div class="alert alert-danger py-2 small shake-error"><c:out value="${error}" /></div>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/register">
                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                    <div class="mb-3 stagger-1">
                        <label class="form-label small fw-semibold">Full Name</label>
                        <input type="text" name="fullName" class="form-control animated-input" required value="<c:out value='${fullName}' />">
                    </div>
                    <div class="mb-3 stagger-2">
                        <label class="form-label small fw-semibold">Corporate Email</label>
                        <input type="email" name="email" class="form-control animated-input" required value="<c:out value='${email}' />">
                    </div>
                    <div class="mb-3 stagger-2">
                        <label class="form-label small fw-semibold">Department</label>
                        <select name="departmentId" class="form-select animated-input" required>
                            <option value="">Select department...</option>
                            <c:forEach var="dept" items="${departments}">
                                <option value="${dept.departmentId}"><c:out value="${dept.departmentName}" /></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="mb-3 stagger-3">
                        <label class="form-label small fw-semibold">Password (min 8 characters)</label>
                        <input type="password" name="password" class="form-control animated-input" minlength="8" required>
                    </div>
                    <div class="mb-4 stagger-3">
                        <label class="form-label small fw-semibold">Confirm Password</label>
                        <input type="password" name="confirmPassword" class="form-control animated-input" minlength="8" required>
                    </div>
                    <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold btn-animated stagger-4">Register Account</button>
                </form>

                <p class="text-center text-muted small mt-4 mb-0 stagger-4">
                    Already registered? <a href="${pageContext.request.contextPath}/login" class="fw-semibold text-decoration-none">Sign in</a>
                </p>
            </div>
        </div>
    </div>
</div>
</body>
</html>