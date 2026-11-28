package com.helpdesk.service;

import com.helpdesk.dao.CommentDAO;
import com.helpdesk.dao.PriorityDAO;
import com.helpdesk.dao.TicketDAO;
import com.helpdesk.dao.UserDAO;
import com.helpdesk.model.*;
import com.helpdesk.util.ValidationUtil;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class TicketService {

    private static final Set<String> VALID_STATUSES = Set.of(
            "OPEN", "ASSIGNED", "IN_PROGRESS", "PENDING", "RESOLVED", "CLOSED", "REOPENED", "CANCELLED"
    );

    private final TicketDAO ticketDAO = new TicketDAO();
    private final PriorityDAO priorityDAO = new PriorityDAO();
    private final CommentDAO commentDAO = new CommentDAO();
    private final UserDAO userDAO = new UserDAO();

    public Ticket createTicket(User actor, int categoryId, int priorityId, String title, String description) throws SQLException {
        if (!ValidationUtil.isNotBlank(title) || title.trim().length() < 5) {
            throw new IllegalArgumentException("Ticket title must be at least 5 characters.");
        }
        if (!ValidationUtil.isNotBlank(description) || description.trim().length() < 10) {
            throw new IllegalArgumentException("Please describe the issue (at least 10 characters).");
        }

        Priority priority = priorityDAO.findById(priorityId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid priority selected."));

        LocalDateTime now = LocalDateTime.now();
        Ticket ticket = new Ticket();
        ticket.setEmployeeId(actor.getUserId());
        ticket.setCategoryId(categoryId);
        ticket.setPriorityId(priorityId);
        ticket.setTitle(title.trim());
        ticket.setDescription(description.trim());
        ticket.setResponseDueAt(now.plusMinutes(priority.getResponseMinutes()));
        ticket.setResolutionDueAt(now.plusMinutes(priority.getResolutionMinutes()));

        return ticketDAO.createTicket(ticket);
    }

    public boolean canViewTicket(User user, Ticket ticket) {
        if (user == null || ticket == null) return false;
        if ("ADMIN".equals(user.getRoleName())) return true;
        if ("TECHNICIAN".equals(user.getRoleName())) {
            return (ticket.getAssignedTechnicianId() != null && ticket.getAssignedTechnicianId().equals(user.getUserId()))
                    || ticket.getEmployeeId() == user.getUserId();
        }
        return ticket.getEmployeeId() == user.getUserId();
    }

    public Ticket getTicketForUser(User user, int ticketId) throws SQLException {
        Ticket ticket = ticketDAO.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found."));
        if (!canViewTicket(user, ticket)) {
            throw new SecurityException("You are not authorized to view this ticket.");
        }
        return ticket;
    }

    public void assignTechnician(User admin, int ticketId, int technicianId) throws SQLException {
        if (!"ADMIN".equals(admin.getRoleName())) {
            throw new SecurityException("Only administrators can assign technicians.");
        }
        Ticket ticket = ticketDAO.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found."));
        User tech = userDAO.findById(technicianId)
                .orElseThrow(() -> new IllegalArgumentException("Technician not found."));
        if (!"TECHNICIAN".equals(tech.getRoleName()) || !tech.isActive()) {
            throw new IllegalArgumentException("Selected user is not an active IT Technician.");
        }

        ticketDAO.assignTechnician(ticketId, technicianId, admin.getUserId(), ticket.getStatus(), ticket.getTicketNumber());
    }

    public void updateStatus(User actor, int ticketId, String newStatus, String note) throws SQLException {
        if (!ValidationUtil.isNotBlank(newStatus) || !VALID_STATUSES.contains(newStatus.toUpperCase())) {
            throw new IllegalArgumentException("Invalid status value.");
        }
        String target = newStatus.toUpperCase();
        Ticket ticket = getTicketForUser(actor, ticketId);
        String role = actor.getRoleName();

        if ("EMPLOYEE".equals(role)) {
            boolean canClose = "RESOLVED".equals(ticket.getStatus()) && "CLOSED".equals(target);
            boolean canReopen = "RESOLVED".equals(ticket.getStatus()) && "REOPENED".equals(target);
            boolean canCancel = "OPEN".equals(ticket.getStatus()) && "CANCELLED".equals(target);
            if (!canClose && !canReopen && !canCancel) {
                throw new SecurityException("Employees can only cancel OPEN tickets or close/reopen RESOLVED tickets.");
            }
        } else if ("TECHNICIAN".equals(role)) {
            if (ticket.getAssignedTechnicianId() == null || !ticket.getAssignedTechnicianId().equals(actor.getUserId())) {
                throw new SecurityException("You can only update tickets assigned to you.");
            }
        }

        ticketDAO.updateStatus(ticket, target, actor.getUserId(), note);
    }

    public void addComment(User actor, int ticketId, String commentText, boolean isInternal) throws SQLException {
        if (!ValidationUtil.isNotBlank(commentText)) {
            throw new IllegalArgumentException("Comment cannot be empty.");
        }
        getTicketForUser(actor, ticketId);
        boolean allowInternal = isInternal && !"EMPLOYEE".equals(actor.getRoleName());
        commentDAO.addComment(ticketId, actor.getUserId(), commentText, allowInternal);
    }

    public List<Comment> getComments(User actor, int ticketId) throws SQLException {
        getTicketForUser(actor, ticketId);
        boolean includeInternal = !"EMPLOYEE".equals(actor.getRoleName());
        return commentDAO.findByTicketId(ticketId, includeInternal);
    }

    public List<TicketHistory> getHistory(User actor, int ticketId) throws SQLException {
        getTicketForUser(actor, ticketId);
        return ticketDAO.findHistoryByTicketId(ticketId);
    }

    public List<Ticket> getTicketsForDashboard(User user, String statusFilter) throws SQLException {
        return switch (user.getRoleName()) {
            case "ADMIN" -> ticketDAO.findAll(statusFilter);
            case "TECHNICIAN" -> ticketDAO.findByTechnicianId(user.getUserId());
            default -> ticketDAO.findByEmployeeId(user.getUserId());
        };
    }
}