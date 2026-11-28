<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign In - HelpDeskPro</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css?v=3" rel="stylesheet">
</head>
<body class="login-bg d-flex align-items-center min-vh-100 py-4">
<div class="container">
    <div class="row justify-content-center">
        <div class="col-lg-9 col-xl-8">
            <div class="card border-0 shadow-lg overflow-hidden login-card">
                <div class="row g-0">
                    <!-- Left Animated Brand Panel -->
                    <div class="col-md-5 brand-panel text-white p-4 p-lg-5 d-flex flex-column justify-content-between">
                        <span class="orb orb-1"></span>
                        <span class="orb orb-2"></span>
                        <span class="orb orb-3"></span>

                        <div class="brand-content">
                            <div class="d-inline-flex align-items-center gap-2 px-3 py-1 rounded-pill small mb-3"
                                 style="background: rgba(255,255,255,0.16);">
                                <span class="pulse-dot"></span>
                                <span>IT Service Desk Online</span>
                            </div>
                            <h2 class="h3 fw-bold mb-2">HelpDeskPro</h2>
                            <p class="small opacity-75 mb-4">
                                Report. Assign. Resolve. Improve.<br>
                                Enterprise Incident Management Portal
                            </p>
                        </div>

                        <div class="brand-content d-flex flex-column gap-2 mt-3">
                            <div class="feature-pill p-2 px-3 small">
                                <div class="fw-semibold">Smart SLA Tracking</div>
                                <div class="opacity-75" style="font-size: 0.78rem;">Automated priority deadlines &amp; alerts</div>
                            </div>
                            <div class="feature-pill p-2 px-3 small">
                                <div class="fw-semibold">Role-Based Workflows</div>
                                <div class="opacity-75" style="font-size: 0.78rem;">Employee, Technician &amp; Admin portals</div>
                            </div>
                            <div class="feature-pill p-2 px-3 small">
                                <div class="fw-semibold">Full Audit &amp; Analytics</div>
                                <div class="opacity-75" style="font-size: 0.78rem;">Real-time KPIs &amp; incident history</div>
                            </div>
                        </div>
                    </div>

                    <!-- Right Animated Sign-In Form -->
                    <div class="col-md-7 p-4 p-lg-5 bg-white">
                        <div class="stagger-1">
                            <h1 class="h4 fw-bold mb-1">Sign in to your account</h1>
                            <p class="text-muted small mb-4">Enter your corporate credentials to continue.</p>
                        </div>

                        <c:if test="${param.registered == 'true'}">
                            <div class="alert alert-success py-2 small stagger-1">Account created successfully! Please sign in.</div>
                        </c:if>
                        <c:if test="${param.loggedOut == 'true'}">
                            <div class="alert alert-info py-2 small stagger-1">You have been signed out safely.</div>
                        </c:if>
                        <c:if test="${not empty error}">
                            <div class="alert alert-danger py-2 small shake-error"><c:out value="${error}" /></div>
                        </c:if>

                        <form id="loginForm" method="post" action="${pageContext.request.contextPath}/login">
                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">

                            <div class="mb-3 stagger-2">
                                <label class="form-label small fw-semibold" for="emailInput">Email address</label>
                                <input id="emailInput" type="email" name="email" class="form-control animated-input" required
                                       value="<c:out value='${email}' />" placeholder="name@helpdeskpro.com" autocomplete="email">
                            </div>

                            <div class="mb-4 stagger-3">
                                <label class="form-label small fw-semibold" for="passwordInput">Password</label>
                                <div class="input-group">
                                    <input id="passwordInput" type="password" name="password" class="form-control animated-input" required
                                           placeholder="Enter your password" autocomplete="current-password">
                                    <button type="button" id="togglePassword" class="btn btn-outline-secondary btn-sm px-3"
                                            aria-label="Toggle password visibility">Show</button>
                                </div>
                            </div>

                            <div class="stagger-4">
                                <button id="loginBtn" type="submit" class="btn btn-primary w-100 py-2 fw-semibold btn-animated">
                                    <span id="btnText">Sign In</span>
                                    <span id="btnSpinner" class="spinner-border spinner-border-sm ms-2 d-none" role="status" aria-hidden="true"></span>
                                </button>
                            </div>
                        </form>

                        <p class="text-center text-muted small mt-4 mb-0 stagger-4">
                            New employee? <a href="${pageContext.request.contextPath}/register" class="fw-semibold text-decoration-none">Create an account</a>
                        </p>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
document.getElementById('togglePassword').addEventListener('click', function () {
    const pwd = document.getElementById('passwordInput');
    const hidden = pwd.type === 'password';
    pwd.type = hidden ? 'text' : 'password';
    this.textContent = hidden ? 'Hide' : 'Show';
});

document.getElementById('loginForm').addEventListener('submit', function () {
    const btn = document.getElementById('loginBtn');
    document.getElementById('btnText').textContent = 'Signing in...';
    document.getElementById('btnSpinner').classList.remove('d-none');
    btn.disabled = true;
});
</script>
</body>
</html>