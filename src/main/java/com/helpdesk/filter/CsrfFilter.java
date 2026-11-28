package com.helpdesk.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

public class CsrfFilter implements Filter {

    public static final String CSRF_ATTR = "csrfToken";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generateToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String path = request.getServletPath();

        if (path != null && path.startsWith("/assets/")) {
            chain.doFilter(req, res);
            return;
        }

        if ("GET".equalsIgnoreCase(request.getMethod())) {
            HttpSession session = request.getSession(true);
            if (session.getAttribute(CSRF_ATTR) == null) {
                session.setAttribute(CSRF_ATTR, generateToken());
            }
            chain.doFilter(req, res);
            return;
        }

        if ("POST".equalsIgnoreCase(request.getMethod())) {
            HttpSession session = request.getSession(false);
            String sessionToken = (session != null) ? (String) session.getAttribute(CSRF_ATTR) : null;
            String requestToken = request.getParameter(CSRF_ATTR);

            if (sessionToken == null || !sessionToken.equals(requestToken)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.setAttribute("errorMessage", "Invalid or expired security token. Please refresh and try again.");
                request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
                return;
            }
        }

        chain.doFilter(req, res);
    }
}