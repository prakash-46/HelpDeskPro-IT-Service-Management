package com.helpdesk.servlet;

import com.helpdesk.dao.FeedbackDAO;
import com.helpdesk.model.Ticket;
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

@WebServlet("/tickets/feedback")
public class FeedbackServlet extends HttpServlet {

    private final TicketService ticketService = new TicketService();
    private final FeedbackDAO feedbackDAO = new FeedbackDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = (User) request.getSession(false).getAttribute("currentUser");
        String ticketIdParam = request.getParameter("ticketId");
        String ratingParam = request.getParameter("rating");
        String comments = request.getParameter("comments");

        try {
            int ticketId = Integer.parseInt(ticketIdParam);
            int rating = Integer.parseInt(ratingParam);
            Ticket ticket = ticketService.getTicketForUser(user, ticketId);

            if (!"EMPLOYEE".equals(user.getRoleName()) || ticket.getEmployeeId() != user.getUserId()) {
                throw new SecurityException("Only the ticket requester can submit satisfaction feedback.");
            }
            if (!"RESOLVED".equals(ticket.getStatus()) && !"CLOSED".equals(ticket.getStatus())) {
                throw new IllegalArgumentException("Feedback can only be submitted after a ticket is resolved or closed.");
            }

            feedbackDAO.createFeedback(ticketId, user.getUserId(), rating, comments);
            response.sendRedirect(request.getContextPath() + "/tickets/details?id=" + ticketId + "&feedbackSaved=true");
        } catch (SecurityException e) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("errorMessage", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
        } catch (IllegalArgumentException | IllegalStateException e) {
            String msg = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/tickets/details?id=" + ticketIdParam + "&error=" + msg);
        } catch (SQLException e) {
            throw new ServletException("Unable to save feedback.", e);
        }
    }
}