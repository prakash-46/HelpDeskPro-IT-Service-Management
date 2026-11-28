package com.helpdesk.config;

import com.helpdesk.dao.CategoryDAO;
import com.helpdesk.service.AuthService;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppStartupListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            AuthService authService = new AuthService();
            CategoryDAO categoryDAO = new CategoryDAO();

            Integer hardwareId = categoryDAO.findIdByName("Hardware").orElse(null);
            Integer softwareId = categoryDAO.findIdByName("Software").orElse(null);
            Integer networkId  = categoryDAO.findIdByName("Network").orElse(null);
            Integer securityId = categoryDAO.findIdByName("Access & Security").orElse(null);
            Integer emailId    = categoryDAO.findIdByName("Email & Collaboration").orElse(null);
            Integer printerId  = categoryDAO.findIdByName("Printer & Peripherals").orElse(null);

            authService.ensureDefaultAccount("System Admin", "admin@helpdeskpro.com", "Admin@123", "ADMIN", 1);
            authService.ensureDefaultAccount("Priya Sharma", "employee@helpdeskpro.com", "Employee@123", "EMPLOYEE", 2);

            // Problem-based specialist technicians (password: Tech@123)
            authService.ensureDefaultAccount("Arun Kumar",  "tech@helpdeskpro.com",          "Tech@123", "TECHNICIAN", 1, hardwareId);
            authService.ensureDefaultAccount("Karthik Nair","software.tech@helpdeskpro.com", "Tech@123", "TECHNICIAN", 1, softwareId);
            authService.ensureDefaultAccount("Divya Menon", "network.tech@helpdeskpro.com",  "Tech@123", "TECHNICIAN", 1, networkId);
            authService.ensureDefaultAccount("Vikram Rao",  "security.tech@helpdeskpro.com", "Tech@123", "TECHNICIAN", 1, securityId);
            authService.ensureDefaultAccount("Meena Iyer",  "email.tech@helpdeskpro.com",    "Tech@123", "TECHNICIAN", 1, emailId);
            authService.ensureDefaultAccount("Suresh Babu", "printer.tech@helpdeskpro.com",  "Tech@123", "TECHNICIAN", 1, printerId);

            System.out.println("[HelpDeskPro] Default accounts and category specialists verified.");
        } catch (Exception e) {
            System.err.println("[HelpDeskPro] Failed to seed default accounts: " + e.getMessage());
            e.printStackTrace();
        }
    }
}