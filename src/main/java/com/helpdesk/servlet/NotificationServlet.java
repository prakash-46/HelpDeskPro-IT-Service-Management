package com.helpdesk.servlet;

import com.helpdesk.dao.NotificationDAO;
import com.helpdesk.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"/notifications", "/notifications/read"})
public class NotificationServlet extends HttpServlet {

    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession(false).getAttribute("currentUser");
        try {
            request.setAttribute("notifications", notificationDAO.findByUserId(user.getUserId()));
            request.getRequestDispatcher("/WEB-INF/views/common/notifications.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load notifications.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession(false).getAttribute("currentUser");
        String action = request.getParameter("action");
        String idParam = request.getParameter("notificationId");

        try {
            if ("all".equals(action)) {
                notificationDAO.markAllAsRead(user.getUserId());
            } else if (idParam != null && !idParam.isBlank()) {
                notificationDAO.markAsRead(Integer.parseInt(idParam), user.getUserId());
            }
            response.sendRedirect(request.getContextPath() + "/notifications");
        } catch (SQLException e) {
            throw new ServletException("Unable to update notification.", e);
        }
    }
}