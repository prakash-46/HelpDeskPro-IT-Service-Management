package com.helpdesk.dao;

import com.helpdesk.config.DatabaseConnection;
import com.helpdesk.model.TechnicianMetric;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportDAO {

    public Map<String, Object> getSummaryMetrics() throws SQLException {
        String sql =
            "SELECT " +
            "  COUNT(*) AS total_tickets, " +
            "  COALESCE(SUM(CASE WHEN status IN ('RESOLVED','CLOSED') THEN 1 ELSE 0 END), 0) AS resolved_tickets, " +
            "  COALESCE(SUM(CASE WHEN status IN ('RESOLVED','CLOSED') AND resolved_at IS NOT NULL AND resolved_at <= resolution_due_at THEN 1 ELSE 0 END), 0) AS sla_met, " +
            "  COALESCE(SUM(CASE WHEN (status NOT IN ('RESOLVED','CLOSED','CANCELLED') AND NOW() > resolution_due_at) " +
            "                     OR (status IN ('RESOLVED','CLOSED') AND resolved_at IS NOT NULL AND resolved_at > resolution_due_at) THEN 1 ELSE 0 END), 0) AS sla_breached, " +
            "  COALESCE(ROUND(AVG(CASE WHEN resolved_at IS NOT NULL THEN TIMESTAMPDIFF(MINUTE, created_at, resolved_at) / 60.0 END), 2), 0) AS avg_res_hours, " +
            "  COALESCE((SELECT ROUND(AVG(rating), 2) FROM feedback), 0) AS avg_rating " +
            "FROM tickets";

        Map<String, Object> map = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int total = rs.getInt("total_tickets");
                int resolved = rs.getInt("resolved_tickets");
                int slaMet = rs.getInt("sla_met");
                int slaBreached = rs.getInt("sla_breached");
                double compliance = (resolved > 0) ? Math.round((slaMet * 1000.0) / resolved) / 10.0 : 100.0;

                map.put("totalTickets", total);
                map.put("resolvedTickets", resolved);
                map.put("slaMet", slaMet);
                map.put("slaBreached", slaBreached);
                map.put("slaCompliancePct", compliance);
                map.put("avgResolutionHours", rs.getDouble("avg_res_hours"));
                map.put("avgRating", rs.getDouble("avg_rating"));
            }
        }
        return map;
    }

    public Map<String, Integer> getTicketCountsByStatus() throws SQLException {
        String sql = "SELECT status, COUNT(*) AS cnt FROM tickets GROUP BY status ORDER BY cnt DESC";
        return queryGroupMap(sql, "status");
    }

    public Map<String, Integer> getTicketCountsByCategory() throws SQLException {
        String sql = "SELECT c.category_name, COUNT(t.ticket_id) AS cnt " +
                     "FROM categories c LEFT JOIN tickets t ON c.category_id = t.category_id " +
                     "GROUP BY c.category_id, c.category_name ORDER BY cnt DESC, c.category_name ASC";
        return queryGroupMap(sql, "category_name");
    }

    public Map<String, Integer> getTicketCountsByPriority() throws SQLException {
        String sql = "SELECT p.priority_name, COUNT(t.ticket_id) AS cnt " +
                     "FROM priorities p LEFT JOIN tickets t ON p.priority_id = t.priority_id " +
                     "GROUP BY p.priority_id, p.priority_name ORDER BY p.priority_id ASC";
        return queryGroupMap(sql, "priority_name");
    }

    public List<TechnicianMetric> getTechnicianLeaderboard() throws SQLException {
        String sql =
            "SELECT u.user_id, u.full_name, " +
            "  COUNT(t.ticket_id) AS total_assigned, " +
            "  COALESCE(SUM(CASE WHEN t.status IN ('RESOLVED','CLOSED') THEN 1 ELSE 0 END), 0) AS resolved_count, " +
            "  COALESCE(SUM(CASE WHEN t.status NOT IN ('RESOLVED','CLOSED','CANCELLED') THEN 1 ELSE 0 END), 0) AS active_backlog, " +
            "  COALESCE(ROUND(AVG(CASE WHEN t.resolved_at IS NOT NULL THEN TIMESTAMPDIFF(MINUTE, t.created_at, t.resolved_at) / 60.0 END), 2), 0) AS avg_hours, " +
            "  COALESCE(ROUND(AVG(f.rating), 2), 0) AS avg_rating " +
            "FROM users u " +
            "JOIN roles r ON u.role_id = r.role_id " +
            "LEFT JOIN tickets t ON t.assigned_technician_id = u.user_id " +
            "LEFT JOIN feedback f ON f.ticket_id = t.ticket_id " +
            "WHERE r.role_name = 'TECHNICIAN' " +
            "GROUP BY u.user_id, u.full_name " +
            "ORDER BY resolved_count DESC, u.full_name ASC";

        List<TechnicianMetric> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TechnicianMetric m = new TechnicianMetric();
                m.setUserId(rs.getInt("user_id"));
                m.setFullName(rs.getString("full_name"));
                m.setTotalAssigned(rs.getInt("total_assigned"));
                m.setResolvedCount(rs.getInt("resolved_count"));
                m.setActiveBacklog(rs.getInt("active_backlog"));
                m.setAvgResolutionHours(rs.getDouble("avg_hours"));
                m.setAvgRating(rs.getDouble("avg_rating"));
                list.add(m);
            }
        }
        return list;
    }

    private Map<String, Integer> queryGroupMap(String sql, String labelCol) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString(labelCol), rs.getInt("cnt"));
            }
        }
        return map;
    }
}