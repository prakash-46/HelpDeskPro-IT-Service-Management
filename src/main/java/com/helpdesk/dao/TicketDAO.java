package com.helpdesk.dao;

import com.helpdesk.config.DatabaseConnection;
import com.helpdesk.model.Ticket;
import com.helpdesk.model.TicketHistory;
import com.helpdesk.util.TicketNumberUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class TicketDAO {

    private static final String BASE_SELECT =
            "SELECT t.ticket_id, t.ticket_number, t.employee_id, e.full_name AS employee_name, e.email AS employee_email, " +
            "t.assigned_technician_id, tech.full_name AS technician_name, " +
            "t.category_id, c.category_name, t.priority_id, p.priority_name, " +
            "t.title, t.description, t.status, t.response_due_at, t.resolution_due_at, " +
            "t.created_at, t.updated_at, t.resolved_at " +
            "FROM tickets t " +
            "JOIN users e ON t.employee_id = e.user_id " +
            "LEFT JOIN users tech ON t.assigned_technician_id = tech.user_id " +
            "JOIN categories c ON t.category_id = c.category_id " +
            "JOIN priorities p ON t.priority_id = p.priority_id ";

    public Ticket createTicket(Ticket ticket) throws SQLException {
        String insertSql =
                "INSERT INTO tickets (ticket_number, employee_id, category_id, priority_id, title, description, status, response_due_at, resolution_due_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, 'OPEN', ?, ?)";
        String updateNumSql = "UPDATE tickets SET ticket_number = ? WHERE ticket_id = ?";
        String historySql = "INSERT INTO ticket_history (ticket_id, changed_by, old_status, new_status, note) VALUES (?, ?, NULL, 'OPEN', 'Ticket created')";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String tempNumber = "TMP-" + UUID.randomUUID().toString().substring(0, 12);
            int generatedId;

            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, tempNumber);
                ps.setInt(2, ticket.getEmployeeId());
                ps.setInt(3, ticket.getCategoryId());
                ps.setInt(4, ticket.getPriorityId());
                ps.setString(5, ticket.getTitle().trim());
                ps.setString(6, ticket.getDescription().trim());
                ps.setTimestamp(7, Timestamp.valueOf(ticket.getResponseDueAt()));
                ps.setTimestamp(8, Timestamp.valueOf(ticket.getResolutionDueAt()));
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Failed to obtain ticket ID.");
                    generatedId = keys.getInt(1);
                }
            }

            String finalNumber = TicketNumberUtil.format(generatedId);
            try (PreparedStatement ps = conn.prepareStatement(updateNumSql)) {
                ps.setString(1, finalNumber);
                ps.setInt(2, generatedId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(historySql)) {
                ps.setInt(1, generatedId);
                ps.setInt(2, ticket.getEmployeeId());
                ps.executeUpdate();
            }

            conn.commit();
            return findById(generatedId).orElseThrow();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public Optional<Ticket> findById(int ticketId) throws SQLException {
        String sql = BASE_SELECT + "WHERE t.ticket_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticketId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    public List<Ticket> findByEmployeeId(int employeeId) throws SQLException {
        String sql = BASE_SELECT + "WHERE t.employee_id = ? ORDER BY t.created_at DESC";
        return queryList(sql, employeeId);
    }

    public List<Ticket> findByTechnicianId(int technicianId) throws SQLException {
        String sql = BASE_SELECT + "WHERE t.assigned_technician_id = ? ORDER BY t.resolution_due_at ASC";
        return queryList(sql, technicianId);
    }

    public List<Ticket> findAll(String statusFilter) throws SQLException {
        boolean hasFilter = statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter);
        String sql = hasFilter
                ? BASE_SELECT + "WHERE t.status = ? ORDER BY t.created_at DESC"
                : BASE_SELECT + "ORDER BY t.created_at DESC";

        List<Ticket> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasFilter) ps.setString(1, statusFilter.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public void assignTechnician(int ticketId, int technicianId, int adminId, String currentStatus, String ticketNumber) throws SQLException {
        String nextStatus = "OPEN".equals(currentStatus) ? "ASSIGNED" : currentStatus;
        String updateSql = "UPDATE tickets SET assigned_technician_id = ?, status = ? WHERE ticket_id = ?";
        String assignSql = "INSERT INTO ticket_assignments (ticket_id, technician_id, assigned_by) VALUES (?, ?, ?)";
        String historySql = "INSERT INTO ticket_history (ticket_id, changed_by, old_status, new_status, note) VALUES (?, ?, ?, ?, ?)";
        String notifSql = "INSERT INTO notifications (user_id, ticket_id, message) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setInt(1, technicianId);
                ps.setString(2, nextStatus);
                ps.setInt(3, ticketId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(assignSql)) {
                ps.setInt(1, ticketId);
                ps.setInt(2, technicianId);
                ps.setInt(3, adminId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(historySql)) {
                ps.setInt(1, ticketId);
                ps.setInt(2, adminId);
                ps.setString(3, currentStatus);
                ps.setString(4, nextStatus);
                ps.setString(5, "Technician assigned (ID #" + technicianId + ")");
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(notifSql)) {
                ps.setInt(1, technicianId);
                ps.setInt(2, ticketId);
                ps.setString(3, "New incident assigned to you: " + ticketNumber);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public void updateStatus(Ticket ticket, String newStatus, int changedByUserId, String note) throws SQLException {
        String updateSql = "RESOLVED".equals(newStatus)
                ? "UPDATE tickets SET status = ?, resolved_at = CURRENT_TIMESTAMP WHERE ticket_id = ?"
                : ("REOPENED".equals(newStatus)
                    ? "UPDATE tickets SET status = ?, resolved_at = NULL WHERE ticket_id = ?"
                    : "UPDATE tickets SET status = ? WHERE ticket_id = ?");
        String historySql = "INSERT INTO ticket_history (ticket_id, changed_by, old_status, new_status, note) VALUES (?, ?, ?, ?, ?)";
        String notifSql = "INSERT INTO notifications (user_id, ticket_id, message) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, newStatus);
                ps.setInt(2, ticket.getTicketId());
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(historySql)) {
                ps.setInt(1, ticket.getTicketId());
                ps.setInt(2, changedByUserId);
                ps.setString(3, ticket.getStatus());
                ps.setString(4, newStatus);
                ps.setString(5, (note == null || note.isBlank()) ? "Status changed to " + newStatus : note.trim());
                ps.executeUpdate();
            }

            if (ticket.getEmployeeId() != changedByUserId) {
                try (PreparedStatement ps = conn.prepareStatement(notifSql)) {
                    ps.setInt(1, ticket.getEmployeeId());
                    ps.setInt(2, ticket.getTicketId());
                    ps.setString(3, "Ticket " + ticket.getTicketNumber() + " status updated to " + newStatus);
                    ps.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public List<TicketHistory> findHistoryByTicketId(int ticketId) throws SQLException {
        String sql = "SELECT h.history_id, h.ticket_id, h.changed_by, u.full_name, h.old_status, h.new_status, h.note, h.changed_at " +
                     "FROM ticket_history h JOIN users u ON h.changed_by = u.user_id " +
                     "WHERE h.ticket_id = ? ORDER BY h.changed_at ASC";
        List<TicketHistory> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticketId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TicketHistory h = new TicketHistory();
                    h.setHistoryId(rs.getInt("history_id"));
                    h.setTicketId(rs.getInt("ticket_id"));
                    h.setChangedBy(rs.getInt("changed_by"));
                    h.setChangedByName(rs.getString("full_name"));
                    h.setOldStatus(rs.getString("old_status"));
                    h.setNewStatus(rs.getString("new_status"));
                    h.setNote(rs.getString("note"));
                    Timestamp ts = rs.getTimestamp("changed_at");
                    if (ts != null) h.setChangedAt(ts.toLocalDateTime());
                    list.add(h);
                }
            }
        }
        return list;
    }

    public void deleteById(int ticketId) throws SQLException {
        String sql = "DELETE FROM tickets WHERE ticket_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticketId);
            ps.executeUpdate();
        }
    }

    private List<Ticket> queryList(String sql, int idParam) throws SQLException {
        List<Ticket> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idParam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Ticket mapRow(ResultSet rs) throws SQLException {
        Ticket t = new Ticket();
        t.setTicketId(rs.getInt("ticket_id"));
        t.setTicketNumber(rs.getString("ticket_number"));
        t.setEmployeeId(rs.getInt("employee_id"));
        t.setEmployeeName(rs.getString("employee_name"));
        t.setEmployeeEmail(rs.getString("employee_email"));
        int techId = rs.getInt("assigned_technician_id");
        t.setAssignedTechnicianId(rs.wasNull() ? null : techId);
        t.setAssignedTechnicianName(rs.getString("technician_name"));
        t.setCategoryId(rs.getInt("category_id"));
        t.setCategoryName(rs.getString("category_name"));
        t.setPriorityId(rs.getInt("priority_id"));
        t.setPriorityName(rs.getString("priority_name"));
        t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description"));
        t.setStatus(rs.getString("status"));
        Timestamp respDue = rs.getTimestamp("response_due_at");
        if (respDue != null) t.setResponseDueAt(respDue.toLocalDateTime());
        Timestamp resDue = rs.getTimestamp("resolution_due_at");
        if (resDue != null) t.setResolutionDueAt(resDue.toLocalDateTime());
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) t.setCreatedAt(created.toLocalDateTime());
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) t.setUpdatedAt(updated.toLocalDateTime());
        Timestamp resolved = rs.getTimestamp("resolved_at");
        if (resolved != null) t.setResolvedAt(resolved.toLocalDateTime());
        return t;
    }
}