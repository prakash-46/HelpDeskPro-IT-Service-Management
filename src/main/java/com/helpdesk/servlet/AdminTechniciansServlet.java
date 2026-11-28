package com.helpdesk.servlet;

import com.helpdesk.dao.CategoryDAO;
import com.helpdesk.dao.DepartmentDAO;
import com.helpdesk.dao.UserDAO;
import com.helpdesk.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

@WebServlet("/admin/technicians")
public class AdminTechniciansServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("technicians", userDAO.findAllTechnicians());
            request.setAttribute("categories", categoryDAO.findAll());
            request.setAttribute("departments", departmentDAO.findAll());
            request.getRequestDispatcher("/WEB-INF/views/admin/manage-technicians.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load technicians.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("create".equals(action)) {
                String fullName = request.getParameter("fullName");
                String email = request.getParameter("email");
                String password = request.getParameter("password");
                String specParam = request.getParameter("specialtyCategoryId");
                Integer specId = (specParam != null && !specParam.isBlank()) ? Integer.parseInt(specParam) : null;

                authService.createTechnician(fullName, email, password, 1, specId);
                response.sendRedirect(request.getContextPath() + "/admin/technicians?created=true");
                return;
            }

            if ("updateSpecialty".equals(action)) {
                int userId = Integer.parseInt(request.getParameter("userId"));
                String specParam = request.getParameter("specialtyCategoryId");
                Integer specId = (specParam != null && !specParam.isBlank()) ? Integer.parseInt(specParam) : null;
                userDAO.updateSpecialty(userId, specId);
                response.sendRedirect(request.getContextPath() + "/admin/technicians?updated=true");
                return;
            }

            if ("toggleActive".equals(action)) {
                int userId = Integer.parseInt(request.getParameter("userId"));
                boolean makeActive = "true".equals(request.getParameter("active"));
                userDAO.setActive(userId, makeActive);
                response.sendRedirect(request.getContextPath() + "/admin/technicians?updated=true");
                return;
            }

            response.sendRedirect(request.getContextPath() + "/admin/technicians");
        } catch (IllegalArgumentException e) {
            String msg = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/admin/technicians?error=" + msg);
        } catch (SQLException e) {
            throw new ServletException("Database error while managing technicians.", e);
        }
    }
}