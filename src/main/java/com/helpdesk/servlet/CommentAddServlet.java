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

@WebServlet("/tickets/comment")
public class CommentAddServlet extends HttpServlet {

    private final TicketService ticketService = new TicketService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = (User) request.getSession(false).getAttribute("currentUser");
        String ticketIdParam = request.getParameter("ticketId");
        String commentText = request.getParameter("comment");
        boolean isInternal = "true".equals(request.getParameter("isInternal"));

        try {
            int ticketId = Integer.parseInt(ticketIdParam);
            ticketService.addComment(user, ticketId, commentText, isInternal);
            response.sendRedirect(request.getContextPath() + "/tickets/details?id=" + ticketId + "&commented=true");
        } catch (SecurityException e) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("errorMessage", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            String msg = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/tickets/details?id=" + ticketIdParam + "&error=" + msg);
        } catch (SQLException e) {
            throw new ServletException("Failed to save comment.", e);
        }
    }
}