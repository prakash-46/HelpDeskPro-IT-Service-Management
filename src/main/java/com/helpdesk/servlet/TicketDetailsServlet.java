package com.helpdesk.servlet;

import com.helpdesk.dao.FeedbackDAO;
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

@WebServlet("/tickets/details")
public class TicketDetailsServlet extends HttpServlet {

    private final TicketService ticketService = new TicketService();
    private final UserDAO userDAO = new UserDAO();
    private final FeedbackDAO feedbackDAO = new FeedbackDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = (User) request.getSession(false).getAttribute("currentUser");
        String idParam = request.getParameter("id");

        try {
            int ticketId = Integer.parseInt(idParam);
            Ticket ticket = ticketService.getTicketForUser(user, ticketId);

            request.setAttribute("ticket", ticket);
            request.setAttribute("comments", ticketService.getComments(user, ticketId));
            request.setAttribute("historyList", ticketService.getHistory(user, ticketId));
            feedbackDAO.findByTicketId(ticketId).ifPresent(fb -> request.setAttribute("existingFeedback", fb));

            if ("ADMIN".equals(user.getRoleName())) {
                request.setAttribute("technicians", userDAO.findActiveByRole("TECHNICIAN"));
            }

            request.getRequestDispatcher("/WEB-INF/views/common/ticket-details.jsp").forward(request, response);
        } catch (SecurityException e) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("errorMessage", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            request.getRequestDispatcher("/WEB-INF/views/error/404.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load ticket details.", e);
        }
    }
}