<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>KPIs &amp; Analytics - HelpDeskPro</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css?v=3" rel="stylesheet">
    <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
</head>
<body>
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />
<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h1 class="h4 fw-bold mb-0">ITSM KPIs &amp; Performance Analytics</h1>
            <p class="text-muted small mb-0">Live SQL-aggregated SLA compliance, category volume, and technician leaderboard</p>
        </div>
        <a href="${pageContext.request.contextPath}/admin/reports?export=csv" class="btn btn-success btn-sm fw-semibold">Export Incidents CSV</a>
    </div>

    <div class="row g-3 mb-4">
        <div class="col-6 col-md-3"><div class="card kpi-card p-3"><div class="text-muted small">Total Incidents</div><div class="h3 fw-bold mb-0">${summary.totalTickets}</div></div></div>
        <div class="col-6 col-md-3"><div class="card kpi-card p-3"><div class="text-muted small">SLA Compliance</div><div class="h3 fw-bold text-success mb-0">${summary.slaCompliancePct}%</div></div></div>
        <div class="col-6 col-md-3"><div class="card kpi-card p-3"><div class="text-muted small">Avg Resolution</div><div class="h3 fw-bold text-primary mb-0">${summary.avgResolutionHours}h</div></div></div>
        <div class="col-6 col-md-3"><div class="card kpi-card p-3"><div class="text-muted small">Avg Satisfaction</div><div class="h3 fw-bold text-warning mb-0">${summary.avgRating} / 5</div></div></div>
    </div>

    <div class="row g-4 mb-4">
        <div class="col-md-5">
            <div class="card border-0 shadow-sm p-4 h-100" style="border-radius: 14px;">
                <h2 class="h6 fw-bold mb-3">Incidents by Status</h2>
                <canvas id="statusChart" height="220"></canvas>
            </div>
        </div>
        <div class="col-md-7">
            <div class="card border-0 shadow-sm p-4 h-100" style="border-radius: 14px;">
                <h2 class="h6 fw-bold mb-3">Top Incident Categories</h2>
                <canvas id="categoryChart" height="220"></canvas>
            </div>
        </div>
    </div>

    <div class="card border-0 shadow-sm" style="border-radius: 14px;">
        <div class="card-header bg-white py-3 fw-bold">IT Technician Performance Leaderboard</div>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0 small">
                <thead class="table-light">
                    <tr>
                        <th>Technician</th><th>Assigned</th><th>Resolved</th><th>Active Backlog</th><th>Avg Resolution (hrs)</th><th>Avg Rating</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="m" items="${leaderboard}">
                        <tr>
                            <td class="fw-semibold"><c:out value="${m.fullName}" /></td>
                            <td>${m.totalAssigned}</td>
                            <td class="text-success fw-semibold">${m.resolvedCount}</td>
                            <td>${m.activeBacklog}</td>
                            <td>${m.avgResolutionHours}h</td>
                            <td class="text-warning fw-semibold">${m.avgRating} / 5</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<script>
const statusLabels = ${statusLabelsJson};
const statusData = ${statusDataJson};
const categoryLabels = ${categoryLabelsJson};
const categoryData = ${categoryDataJson};

new Chart(document.getElementById('statusChart'), {
    type: 'doughnut',
    data: {
        labels: statusLabels.length ? statusLabels : ['No Tickets Yet'],
        datasets: [{
            data: statusData.length ? statusData : [1],
            backgroundColor: ['#0d6efd', '#ffc107', '#198754', '#6c757d', '#dc3545', '#0dcaf0']
        }]
    },
    options: { responsive: true, plugins: { legend: { position: 'bottom' } } }
});

new Chart(document.getElementById('categoryChart'), {
    type: 'bar',
    data: {
        labels: categoryLabels,
        datasets: [{
            label: 'Tickets',
            data: categoryData,
            backgroundColor: '#0d6efd',
            borderRadius: 6
        }]
    },
    options: {
        responsive: true,
        scales: { y: { beginAtZero: true, ticks: { precision: 0 } } },
        plugins: { legend: { display: false } }
    }
});
</script>
</body>
</html>