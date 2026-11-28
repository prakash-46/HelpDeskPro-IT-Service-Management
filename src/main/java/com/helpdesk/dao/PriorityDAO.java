package com.helpdesk.dao;

import com.helpdesk.config.DatabaseConnection;
import com.helpdesk.model.Priority;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PriorityDAO {

    private static final String BASE_SQL =
            "SELECT p.priority_id, p.priority_name, s.response_minutes, s.resolution_minutes " +
            "FROM priorities p JOIN sla_rules s ON p.priority_id = s.priority_id ";

    public List<Priority> findAll() throws SQLException {
        String sql = BASE_SQL + "ORDER BY s.resolution_minutes ASC";
        List<Priority> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Priority(
                        rs.getInt("priority_id"),
                        rs.getString("priority_name"),
                        rs.getInt("response_minutes"),
                        rs.getInt("resolution_minutes")
                ));
            }
        }
        return list;
    }

    public Optional<Priority> findById(int priorityId) throws SQLException {
        String sql = BASE_SQL + "WHERE p.priority_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, priorityId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Priority(
                            rs.getInt("priority_id"),
                            rs.getString("priority_name"),
                            rs.getInt("response_minutes"),
                            rs.getInt("resolution_minutes")
                    ));
                }
            }
        }
        return Optional.empty();
    }
}