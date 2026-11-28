<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Raise IT Incident - HelpDeskPro</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css?v=3" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />
<div class="container py-4">
    <div class="row justify-content-center">
        <div class="col-lg-8">
            <div class="card border-0 shadow-sm p-4" style="border-radius: 14px;">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <div>
                        <h1 class="h4 fw-bold mb-0">Raise New IT Incident</h1>
                        <p class="text-muted small mb-0">SLA deadlines are calculated automatically from the selected priority.</p>
                    </div>
                    <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline-secondary btn-sm">Back</a>
                </div>

                <c:if test="${not empty error}">
                    <div class="alert alert-danger py-2 small"><c:out value="${error}" /></div>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/tickets/create">
                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                    <div class="mb-3">
                        <label class="form-label fw-semibold small">Incident Title</label>
                        <input type="text" name="title" class="form-control" minlength="5" maxlength="200" required
                               value="<c:out value='${title}' />" placeholder="e.g., VPN disconnects every 5 minutes on Windows 11">
                    </div>
                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label class="form-label fw-semibold small">Category</label>
                            <select name="categoryId" class="form-select" required>
                                <option value="">Choose category...</option>
                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat.categoryId}"><c:out value="${cat.categoryName}" /></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold small">Priority (with SLA Target)</label>
                            <select name="priorityId" class="form-select" required>
                                <option value="">Choose priority...</option>
                                <c:forEach var="p" items="${priorities}">
                                    <option value="${p.priorityId}">
                                        <c:out value="${p.priorityName}" /> (Response: ${p.responseMinutes}m / Resolve: ${p.resolutionMinutes / 60}h)
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
                    <div class="mb-4">
                        <label class="form-label fw-semibold small">Detailed Description</label>
                        <textarea name="description" rows="5" class="form-control" minlength="10" required
                                  placeholder="Include error messages, affected software/device, and steps to reproduce..."><c:out value="${description}" /></textarea>
                    </div>
                    <div class="d-flex justify-content-end gap-2">
                        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-light">Cancel</a>
                        <button type="submit" class="btn btn-primary px-4 fw-semibold">Submit Incident Ticket</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>
</body>
</html>