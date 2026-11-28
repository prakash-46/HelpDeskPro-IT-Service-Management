package com.helpdesk.servlet;

import com.helpdesk.dao.DepartmentDAO;
import com.helpdesk.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final AuthService authService = new AuthService();
    private final DepartmentDAO departmentDAO = new DepartmentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("departments", departmentDAO.findAll());
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load departments.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String deptParam = request.getParameter("departmentId");

        try {
            if (password == null || !password.equals(confirmPassword)) {
                throw new IllegalArgumentException("Passwords do not match.");
            }
            Integer deptId = (deptParam != null && !deptParam.isBlank()) ? Integer.parseInt(deptParam) : null;
            authService.registerEmployee(fullName, email, password, deptId);
            response.sendRedirect(request.getContextPath() + "/login?registered=true");
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("fullName", fullName);
            request.setAttribute("email", email);
            try {
                request.setAttribute("departments", departmentDAO.findAll());
            } catch (SQLException ex) {
                throw new ServletException("Unable to reload departments.", ex);
            }
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Database error during registration.", e);
        }
    }
}