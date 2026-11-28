package com.helpdesk.servlet;

import com.helpdesk.dao.ReportDAO;
import com.helpdesk.dao.TicketDAO;
import com.helpdesk.model.Ticket;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/admin/reports")
public class AdminReportsServlet extends HttpServlet {

    private final ReportDAO reportDAO = new ReportDAO();
    private final TicketDAO ticketDAO = new TicketDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if ("csv".equalsIgnoreCase(request.getParameter("export"))) {
                exportCsv(response);
                return;
            }

            Map<String, Object> summary = reportDAO.getSummaryMetrics();
            Map<String, Integer> statusCounts = reportDAO.getTicketCountsByStatus();
            Map<String, Integer> categoryCounts = reportDAO.getTicketCountsByCategory();
            Map<String, Integer> priorityCounts = reportDAO.getTicketCountsByPriority();

            request.setAttribute("summary", summary);
            request.setAttribute("leaderboard", reportDAO.getTechnicianLeaderboard());
            request.setAttribute("statusLabelsJson", toJsonStrings(statusCounts.keySet()));
            request.setAttribute("statusDataJson", toJsonInts(statusCounts.values()));
            request.setAttribute("categoryLabelsJson", toJsonStrings(categoryCounts.keySet()));
            request.setAttribute("categoryDataJson", toJsonInts(categoryCounts.values()));
            request.setAttribute("priorityLabelsJson", toJsonStrings(priorityCounts.keySet()));
            request.setAttribute("priorityDataJson", toJsonInts(priorityCounts.values()));

            request.getRequestDispatcher("/WEB-INF/views/admin/reports.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to generate analytics report.", e);
        }
    }

    private void exportCsv(HttpServletResponse response) throws SQLException, IOException {
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"helpdeskpro_incidents_report.csv\"");
        List<Ticket> tickets = ticketDAO.findAll("ALL");

        try (PrintWriter out = response.getWriter()) {
            out.println("Ticket Number,Title,Requester,Category,Priority,Status,Technician,Created At,Resolution SLA,Resolved At,Overdue");
            for (Ticket t : tickets) {
                out.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s%n",
                        csv(t.getTicketNumber()), csv(t.getTitle()), csv(t.getEmployeeName()),
                        csv(t.getCategoryName()), csv(t.getPriorityName()), csv(t.getStatus()),
                        csv(t.getAssignedTechnicianName() == null ? "Unassigned" : t.getAssignedTechnicianName()),
                        csv(String.valueOf(t.getCreatedAt())), csv(String.valueOf(t.getResolutionDueAt())),
                        csv(t.getResolvedAt() == null ? "" : String.valueOf(t.getResolvedAt())),
                        t.isOverdue() ? "YES" : "NO");
            }
        }
    }

    private String csv(String v) {
        if (v == null) return "";
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }

    private String toJsonStrings(Iterable<String> items) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (String s : items) {
            if (!first) sb.append(",");
            sb.append("\"").append(s.replace("\\", "\\\\").replace("\"", "\\\"")).append("\"");
            first = false;
        }
        return sb.append("]").toString();
    }

    private String toJsonInts(Iterable<Integer> items) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Integer i : items) {
            if (!first) sb.append(",");
            sb.append(i);
            first = false;
        }
        return sb.append("]").toString();
    }
}