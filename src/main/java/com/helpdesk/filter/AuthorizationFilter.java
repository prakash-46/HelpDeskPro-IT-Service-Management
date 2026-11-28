package com.helpdesk.filter;

import com.helpdesk.model.User;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class AuthorizationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);

        User user = (session != null) ? (User) session.getAttribute("currentUser") : null;
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getServletPath();
        String role = user.getRoleName();

        boolean allowed = true;
        if (path.startsWith("/admin/") && !"ADMIN".equals(role)) {
            allowed = false;
        } else if (path.startsWith("/technician/") && !"TECHNICIAN".equals(role)) {
            allowed = false;
        } else if (path.startsWith("/employee/") && !"EMPLOYEE".equals(role)) {
            allowed = false;
        }

        if (!allowed) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("errorMessage", "You do not have permission to access this portal.");
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
            return;
        }

        chain.doFilter(req, res);
    }
}