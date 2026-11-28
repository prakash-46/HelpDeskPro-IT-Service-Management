package com.helpdesk.servlet;

import com.helpdesk.dao.CategoryDAO;
import com.helpdesk.dao.PriorityDAO;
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

@WebServlet("/tickets/create")
public class TicketCreateServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final PriorityDAO priorityDAO = new PriorityDAO();
    private final TicketService ticketService = new TicketService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("categories", categoryDAO.findAll());
            request.setAttribute("priorities", priorityDAO.findAll());
            request.getRequestDispatcher("/WEB-INF/views/employee/create-ticket.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load ticket form options.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession(false).getAttribute("currentUser");
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String categoryParam = request.getParameter("categoryId");
        String priorityParam = request.getParameter("priorityId");

        try {
            int categoryId = Integer.parseInt(categoryParam);
            int priorityId = Integer.parseInt(priorityParam);

            Ticket created = ticketService.createTicket(user, categoryId, priorityId, title, description);
            response.sendRedirect(request.getContextPath() + "/tickets/details?id=" + created.getTicketId() + "&created=true");
        } catch (NumberFormatException e) {
            forwardWithError(request, response, "Please select a valid category and priority.", title, description);
        } catch (IllegalArgumentException e) {
            forwardWithError(request, response, e.getMessage(), title, description);
        } catch (SQLException e) {
            throw new ServletException("Database error while creating ticket.", e);
        }
    }

    private void forwardWithError(HttpServletRequest request, HttpServletResponse response,
                                  String error, String title, String description) throws ServletException, IOException {
        request.setAttribute("error", error);
        request.setAttribute("title", title);
        request.setAttribute("description", description);
        try {
            request.setAttribute("categories", categoryDAO.findAll());
            request.setAttribute("priorities", priorityDAO.findAll());
        } catch (SQLException e) {
            throw new ServletException("Unable to reload form options.", e);
        }
        request.getRequestDispatcher("/WEB-INF/views/employee/create-ticket.jsp").forward(request, response);
    }
}