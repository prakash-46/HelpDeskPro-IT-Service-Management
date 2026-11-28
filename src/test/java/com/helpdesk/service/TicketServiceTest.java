package com.helpdesk.service;

import com.helpdesk.dao.TicketDAO;
import com.helpdesk.dao.UserDAO;
import com.helpdesk.model.Comment;
import com.helpdesk.model.Ticket;
import com.helpdesk.model.TicketHistory;
import com.helpdesk.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TicketServiceTest {

    private static final String ADMIN_EMAIL = "junit.ticket.admin@helpdeskpro.com";
    private static final String TECH_EMAIL  = "junit.ticket.tech@helpdeskpro.com";
    private static final String EMP1_EMAIL  = "junit.ticket.emp1@helpdeskpro.com";
    private static final String EMP2_EMAIL  = "junit.ticket.emp2@helpdeskpro.com";

    private final AuthService authService = new AuthService();
    private final TicketService ticketService = new TicketService();
    private final UserDAO userDAO = new UserDAO();
    private final TicketDAO ticketDAO = new TicketDAO();

    private User admin, tech, emp1, emp2;
    private Integer createdTicketId;

    @BeforeEach
    void setUp() throws Exception {
        authService.ensureDefaultAccount("JUnit Admin", ADMIN_EMAIL, "Admin@123", "ADMIN", 1);
        authService.ensureDefaultAccount("JUnit Tech", TECH_EMAIL, "Tech@123", "TECHNICIAN", 1);
        authService.ensureDefaultAccount("JUnit Emp1", EMP1_EMAIL, "Employee@123", "EMPLOYEE", 2);
        authService.ensureDefaultAccount("JUnit Emp2", EMP2_EMAIL, "Employee@123", "EMPLOYEE", 2);

        admin = userDAO.findByEmail(ADMIN_EMAIL).orElseThrow();
        tech  = userDAO.findByEmail(TECH_EMAIL).orElseThrow();
        emp1  = userDAO.findByEmail(EMP1_EMAIL).orElseThrow();
        emp2  = userDAO.findByEmail(EMP2_EMAIL).orElseThrow();
    }

    @AfterEach
    void tearDown() throws Exception {
        if (createdTicketId != null) {
            ticketDAO.deleteById(createdTicketId);
        }
        userDAO.deleteByEmail(ADMIN_EMAIL);
        userDAO.deleteByEmail(TECH_EMAIL);
        userDAO.deleteByEmail(EMP1_EMAIL);
        userDAO.deleteByEmail(EMP2_EMAIL);
    }

    @Test
    void shouldEnforceFullTicketLifecycleSlaAndIdorSecurity() throws Exception {
        // 1. Employee creates Critical ticket (priorityId = 1 -> 15m response, 240m resolution)
        Ticket t = ticketService.createTicket(emp1, 1, 1, "Laptop battery overheating", "ThinkPad shuts down after 10 minutes of use.");
        createdTicketId = t.getTicketId();

        assertTrue(t.getTicketNumber().startsWith("INC-"));
        assertEquals("OPEN", t.getStatus());
        assertNotNull(t.getResponseDueAt());
        assertNotNull(t.getResolutionDueAt());

        // 2. IDOR protection: Emp2 cannot view Emp1's ticket
        assertThrows(SecurityException.class, () -> ticketService.getTicketForUser(emp2, createdTicketId));

        // 3. Admin assigns Technician (transactional update + assignment + history + notification)
        ticketService.assignTechnician(admin, createdTicketId, tech.getUserId());
        Ticket assigned = ticketService.getTicketForUser(tech, createdTicketId);
        assertEquals("ASSIGNED", assigned.getStatus());
        assertEquals(tech.getUserId(), assigned.getAssignedTechnicianId());

        // 4. Technician updates status to IN_PROGRESS and RESOLVED
        ticketService.updateStatus(tech, createdTicketId, "IN_PROGRESS", "Diagnosing battery cells");
        ticketService.updateStatus(tech, createdTicketId, "RESOLVED", "Replaced faulty battery unit");

        Ticket resolved = ticketService.getTicketForUser(emp1, createdTicketId);
        assertEquals("RESOLVED", resolved.getStatus());
        assertNotNull(resolved.getResolvedAt());

        // 5. Internal notes hidden from Employee, visible to Technician
        ticketService.addComment(tech, createdTicketId, "Internal note: ordered spare unit #44", true);
        ticketService.addComment(tech, createdTicketId, "Your battery has been replaced. Please test.", false);

        List<Comment> empComments = ticketService.getComments(emp1, createdTicketId);
        List<Comment> techComments = ticketService.getComments(tech, createdTicketId);
        assertEquals(1, empComments.size());
        assertEquals(2, techComments.size());

        // 6. Full audit history tracked (OPEN -> ASSIGNED -> IN_PROGRESS -> RESOLVED)
        List<TicketHistory> history = ticketService.getHistory(admin, createdTicketId);
        assertEquals(4, history.size());
    }
}