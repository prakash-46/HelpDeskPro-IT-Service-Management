package com.helpdesk.servlet;

import com.helpdesk.dao.UserDAO;
import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import com.helpdesk.service.TicketService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet(urlPatterns = {"/dashboard", "/employee/dashboard", "/technician/dashboard", "/admin/dashboard"})
public class DashboardServlet extends HttpServlet {

    private final TicketService ticketService = new TicketService();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = (User) request.getSession(false).getAttribute("currentUser");
        String path = request.getServletPath();

        if ("/dashboard".equals(path)) {
            switch (user.getRoleName()) {
                case "ADMIN" -> response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                case "TECHNICIAN" -> response.sendRedirect(request.getContextPath() + "/technician/dashboard");
                default -> response.sendRedirect(request.getContextPath() + "/employee/dashboard");
            }
            return;
        }

        try {
            String statusFilter = request.getParameter("status");
            List<Ticket> allMyTickets = ticketService.getTicketsForDashboard(user, "ALL");
            List<Ticket> displayTickets = ("/admin/dashboard".equals(path) && statusFilter != null && !statusFilter.isBlank())
                    ? ticketService.getTicketsForDashboard(user, statusFilter)
                    : allMyTickets;

            long openCount = allMyTickets.stream().filter(t -> "OPEN".equals(t.getStatus()) || "ASSIGNED".equals(t.getStatus())).count();
            long inProgressCount = allMyTickets.stream().filter(t -> "IN_PROGRESS".equals(t.getStatus()) || "PENDING".equals(t.getStatus()) || "REOPENED".equals(t.getStatus())).count();
            long resolvedCount = allMyTickets.stream().filter(t -> "RESOLVED".equals(t.getStatus()) || "CLOSED".equals(t.getStatus())).count();
            long overdueCount = allMyTickets.stream().filter(Ticket::isOverdue).count();

            request.setAttribute("tickets", displayTickets);
            request.setAttribute("totalCount", allMyTickets.size());
            request.setAttribute("openCount", openCount);
            request.setAttribute("inProgressCount", inProgressCount);
            request.setAttribute("resolvedCount", resolvedCount);
            request.setAttribute("overdueCount", overdueCount);
            request.setAttribute("selectedStatus", statusFilter == null ? "ALL" : statusFilter.toUpperCase());

            if ("/admin/dashboard".equals(path)) {
                request.setAttribute("technicians", userDAO.findActiveByRole("TECHNICIAN"));
                request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
            } else if ("/technician/dashboard".equals(path)) {
                request.getRequestDispatcher("/WEB-INF/views/technician/dashboard.jsp").forward(request, response);
            } else {
                request.getRequestDispatcher("/WEB-INF/views/employee/dashboard.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to load dashboard data.", e);
        }
    }
}