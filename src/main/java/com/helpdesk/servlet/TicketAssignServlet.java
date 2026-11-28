package com.helpdesk.servlet;

import com.helpdesk.model.User;
import com.helpdesk.service.TicketService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

@WebServlet("/tickets/assign")
public class TicketAssignServlet extends HttpServlet {

    private final TicketService ticketService = new TicketService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = (User) request.getSession(false).getAttribute("currentUser");
        String ticketIdParam = request.getParameter("ticketId");
        String techIdParam = request.getParameter("technicianId");
        String source = request.getParameter("source");

        try {
            int ticketId = Integer.parseInt(ticketIdParam);
            int techId = Integer.parseInt(techIdParam);
            ticketService.assignTechnician(user, ticketId, techId);

            if ("dashboard".equals(source)) {
                response.sendRedirect(request.getContextPath() + "/admin/dashboard?assigned=true");
            } else {
                response.sendRedirect(request.getContextPath() + "/tickets/details?id=" + ticketId + "&assigned=true");
            }
        } catch (SecurityException e) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("errorMessage", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            String msg = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/tickets/details?id=" + ticketIdParam + "&error=" + msg);
        } catch (SQLException e) {
            throw new ServletException("Failed to assign technician.", e);
        }
    }
}