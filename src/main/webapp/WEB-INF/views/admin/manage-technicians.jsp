<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Manage Technicians - HelpDeskPro</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css?v=3" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />
<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h1 class="h4 fw-bold mb-0">IT Technicians &amp; Problem Specialties</h1>
            <p class="text-muted small mb-0">Add technicians and assign each specialist to a problem category for smart ticket routing.</p>
        </div>
        <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-outline-secondary btn-sm">&larr; Command Center</a>
    </div>

    <c:if test="${param.created == 'true'}"><div class="alert alert-success py-2 small">New specialist technician added!</div></c:if>
    <c:if test="${param.updated == 'true'}"><div class="alert alert-success py-2 small">Technician details updated.</div></c:if>
    <c:if test="${not empty param.error}"><div class="alert alert-danger py-2 small"><c:out value="${param.error}" /></div></c:if>

    <div class="row g-4">
        <div class="col-lg-4">
            <div class="card border-0 shadow-sm p-4" style="border-radius: 14px;">
                <h2 class="h6 fw-bold text-uppercase text-muted mb-3">+ Add Specialist Technician</h2>
                <form method="post" action="${pageContext.request.contextPath}/admin/technicians">
                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                    <input type="hidden" name="action" value="create">
                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Full Name</label>
                        <input type="text" name="fullName" class="form-control form-control-sm" required placeholder="e.g., Ramesh Krishnan">
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Corporate Email</label>
                        <input type="email" name="email" class="form-control form-control-sm" required placeholder="ramesh.tech@helpdeskpro.com">
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Temporary Password (min 8 chars)</label>
                        <input type="password" name="password" class="form-control form-control-sm" minlength="8" required placeholder="Tech@123">
                    </div>
                    <div class="mb-4">
                        <label class="form-label small fw-semibold">Problem Specialty</label>
                        <select name="specialtyCategoryId" class="form-select form-select-sm" required>
                            <option value="">Choose problem category...</option>
                            <c:forEach var="cat" items="${categories}">
                                <option value="${cat.categoryId}"><c:out value="${cat.categoryName}" /></option>
                            </c:forEach>
                        </select>
                    </div>
                    <button type="submit" class="btn btn-primary btn-sm w-100 fw-semibold">Add Technician</button>
                </form>
            </div>
        </div>

        <div class="col-lg-8">
            <div class="card border-0 shadow-sm" style="border-radius: 14px;">
                <div class="card-header bg-white py-3 fw-bold">Registered IT Technicians</div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0 small">
                        <thead class="table-light">
                            <tr>
                                <th>Name</th><th>Email</th><th>Problem Specialty</th><th>Status</th><th></th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="tech" items="${technicians}">
                                <tr>
                                    <td class="fw-semibold"><c:out value="${tech.fullName}" /></td>
                                    <td class="text-muted"><c:out value="${tech.email}" /></td>
                                    <td style="min-width: 220px;">
                                        <form method="post" action="${pageContext.request.contextPath}/admin/technicians" class="d-flex gap-1">
                                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                            <input type="hidden" name="action" value="updateSpecialty">
                                            <input type="hidden" name="userId" value="${tech.userId}">
                                            <select name="specialtyCategoryId" class="form-select form-select-sm">
                                                <option value="">General IT</option>
                                                <c:forEach var="cat" items="${categories}">
                                                    <option value="${cat.categoryId}" ${tech.specialtyCategoryId == cat.categoryId ? 'selected' : ''}>
                                                        <c:out value="${cat.categoryName}" />
                                                    </option>
                                                </c:forEach>
                                            </select>
                                            <button type="submit" class="btn btn-outline-primary btn-sm">Save</button>
                                        </form>
                                    </td>
                                    <td>
                                        <span class="badge ${tech.active ? 'bg-success' : 'bg-secondary'}">
                                            ${tech.active ? 'Active' : 'Inactive'}
                                        </span>
                                    </td>
                                    <td class="text-end">
                                        <form method="post" action="${pageContext.request.contextPath}/admin/technicians" class="m-0">
                                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                                            <input type="hidden" name="action" value="toggleActive">
                                            <input type="hidden" name="userId" value="${tech.userId}">
                                            <input type="hidden" name="active" value="${tech.active ? 'false' : 'true'}">
                                            <button type="submit" class="btn btn-sm ${tech.active ? 'btn-outline-danger' : 'btn-outline-success'}">
                                                ${tech.active ? 'Disable' : 'Enable'}
                                            </button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>