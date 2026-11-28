package com.helpdesk.dao;

import com.helpdesk.config.DatabaseConnection;
import com.helpdesk.model.Feedback;

import java.sql.*;
import java.util.Optional;

public class FeedbackDAO {

    public Optional<Feedback> findByTicketId(int ticketId) throws SQLException {
        String sql = "SELECT f.feedback_id, f.ticket_id, f.employee_id, u.full_name, f.rating, f.comments, f.created_at " +
                     "FROM feedback f JOIN users u ON f.employee_id = u.user_id WHERE f.ticket_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticketId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Feedback f = new Feedback();
                    f.setFeedbackId(rs.getInt("feedback_id"));
                    f.setTicketId(rs.getInt("ticket_id"));
                    f.setEmployeeId(rs.getInt("employee_id"));
                    f.setEmployeeName(rs.getString("full_name"));
                    f.setRating(rs.getInt("rating"));
                    f.setComments(rs.getString("comments"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) f.setCreatedAt(ts.toLocalDateTime());
                    return Optional.of(f);
                }
            }
        }
        return Optional.empty();
    }

    public void createFeedback(int ticketId, int employeeId, int rating, String comments) throws SQLException {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
        if (findByTicketId(ticketId).isPresent()) {
            throw new IllegalStateException("Feedback has already been submitted for this ticket.");
        }
        String sql = "INSERT INTO feedback (ticket_id, employee_id, rating, comments) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticketId);
            ps.setInt(2, employeeId);
            ps.setInt(3, rating);
            ps.setString(4, (comments == null || comments.isBlank()) ? null : comments.trim());
            ps.executeUpdate();
        }
    }
}