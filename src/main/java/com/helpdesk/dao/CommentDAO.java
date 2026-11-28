package com.helpdesk.dao;

import com.helpdesk.config.DatabaseConnection;
import com.helpdesk.model.Comment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommentDAO {

    public void addComment(int ticketId, int userId, String commentText, boolean isInternal) throws SQLException {
        String sql = "INSERT INTO ticket_comments (ticket_id, user_id, comment, is_internal) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticketId);
            ps.setInt(2, userId);
            ps.setString(3, commentText.trim());
            ps.setBoolean(4, isInternal);
            ps.executeUpdate();
        }
    }

    public List<Comment> findByTicketId(int ticketId, boolean includeInternal) throws SQLException {
        String sql = "SELECT c.comment_id, c.ticket_id, c.user_id, u.full_name, r.role_name, c.comment, c.is_internal, c.created_at " +
                     "FROM ticket_comments c " +
                     "JOIN users u ON c.user_id = u.user_id " +
                     "JOIN roles r ON u.role_id = r.role_id " +
                     "WHERE c.ticket_id = ? " + (includeInternal ? "" : "AND c.is_internal = FALSE ") +
                     "ORDER BY c.created_at ASC";
        List<Comment> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticketId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Comment c = new Comment();
                    c.setCommentId(rs.getInt("comment_id"));
                    c.setTicketId(rs.getInt("ticket_id"));
                    c.setUserId(rs.getInt("user_id"));
                    c.setAuthorName(rs.getString("full_name"));
                    c.setAuthorRole(rs.getString("role_name"));
                    c.setComment(rs.getString("comment"));
                    c.setInternal(rs.getBoolean("is_internal"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) c.setCreatedAt(ts.toLocalDateTime());
                    list.add(c);
                }
            }
        }
        return list;
    }
}