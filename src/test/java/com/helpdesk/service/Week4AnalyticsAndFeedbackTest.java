package com.helpdesk.service;

import com.helpdesk.dao.*;
import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class Week4AnalyticsAndFeedbackTest {

    private static final String ADMIN_EMAIL = "junit.w4.admin@helpdeskpro.com";
    private static final String TECH_EMAIL  = "junit.w4.tech@helpdeskpro.com";
    private static final String EMP_EMAIL   = "junit.w4.emp@helpdeskpro.com";

    private final AuthService authService = new AuthService();
    private final TicketService ticketService = new TicketService();
    private final UserDAO userDAO = new UserDAO();
    private final TicketDAO ticketDAO = new TicketDAO();
    private final FeedbackDAO feedbackDAO = new FeedbackDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final ReportDAO reportDAO = new ReportDAO();

    private User admin, tech, emp;
    private Integer ticketId;

    @BeforeEach
    void setUp() throws Exception {
        authService.ensureDefaultAccount("W4 Admin", ADMIN_EMAIL, "Admin@123", "ADMIN", 1);
        authService.ensureDefaultAccount("W4 Tech", TECH_EMAIL, "Tech@123", "TECHNICIAN", 1);
        authService.ensureDefaultAccount("W4 Emp", EMP_EMAIL, "Employee@123", "EMPLOYEE", 2);
        admin = userDAO.findByEmail(ADMIN_EMAIL).orElseThrow();
        tech  = userDAO.findByEmail(TECH_EMAIL).orElseThrow();
        emp   = userDAO.findByEmail(EMP_EMAIL).orElseThrow();
    }

    @AfterEach
    void tearDown() throws Exception {
        if (ticketId != null) ticketDAO.deleteById(ticketId);
        userDAO.deleteByEmail(ADMIN_EMAIL);
        userDAO.deleteByEmail(TECH_EMAIL);
        userDAO.deleteByEmail(EMP_EMAIL);
    }

    @Test
    void shouldTrackNotificationsPreventDuplicateFeedbackAndComputeReports() throws Exception {
        Ticket t = ticketService.createTicket(emp, 1, 2, "Outlook sync issue", "Emails stuck in Outbox since morning.");
        ticketId = t.getTicketId();

        // Assign -> generates unread notification for technician
        ticketService.assignTechnician(admin, ticketId, tech.getUserId());
        assertTrue(notificationDAO.countUnread(tech.getUserId()) >= 1);
        notificationDAO.markAllAsRead(tech.getUserId());
        assertEquals(0, notificationDAO.countUnread(tech.getUserId()));

        // Resolve -> submit feedback -> block duplicate feedback
        ticketService.updateStatus(tech, ticketId, "RESOLVED", "Rebuilt Outlook profile");
        feedbackDAO.createFeedback(ticketId, emp.getUserId(), 5, "Fast and helpful!");
        assertTrue(feedbackDAO.findByTicketId(ticketId).isPresent());
        assertThrows(IllegalStateException.class, () ->
                feedbackDAO.createFeedback(ticketId, emp.getUserId(), 4, "Duplicate attempt"));

        // Verify SQL reporting aggregations execute cleanly
        Map<String, Object> summary = reportDAO.getSummaryMetrics();
        assertTrue((Integer) summary.get("totalTickets") >= 1);
        assertFalse(reportDAO.getTicketCountsByCategory().isEmpty());
        assertFalse(reportDAO.getTechnicianLeaderboard().isEmpty());
    }
}