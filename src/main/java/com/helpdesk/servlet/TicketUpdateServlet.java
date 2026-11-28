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

@WebServlet("/tickets/status")
public class TicketUpdateServlet extends HttpServlet {

    private final TicketService ticketService = new TicketService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = (User) request.getSession(false).getAttribute("currentUser");
        String ticketIdParam = request.getParameter("ticketId");
        String newStatus = request.getParameter("status");
        String note = request.getParameter("note");

        try {
            int ticketId = Integer.parseInt(ticketIdParam);
            ticketService.updateStatus(user, ticketId, newStatus, note);
            response.sendRedirect(request.getContextPath() + "/tickets/details?id=" + ticketId + "&updated=true");
        } catch (SecurityException e) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("errorMessage", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            String msg = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/tickets/details?id=" + ticketIdParam + "&error=" + msg);
        } catch (SQLException e) {
            throw new ServletException("Failed to update ticket status.", e);
        }
    }
}