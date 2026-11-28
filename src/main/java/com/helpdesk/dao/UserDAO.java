package com.helpdesk.dao;

import com.helpdesk.config.DatabaseConnection;
import com.helpdesk.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAO {

    private static final String BASE_SELECT =
            "SELECT u.user_id, u.role_id, r.role_name, u.department_id, d.department_name, " +
            "u.specialty_category_id, sc.category_name AS specialty_category_name, " +
            "u.full_name, u.email, u.password_hash, u.is_active, u.created_at " +
            "FROM users u " +
            "JOIN roles r ON u.role_id = r.role_id " +
            "LEFT JOIN departments d ON u.department_id = d.department_id " +
            "LEFT JOIN categories sc ON u.specialty_category_id = sc.category_id ";

    public Optional<User> findByEmail(String email) throws SQLException {
        String sql = BASE_SELECT + "WHERE u.email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    public Optional<User> findById(int userId) throws SQLException {
        String sql = BASE_SELECT + "WHERE u.user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    public List<User> findActiveByRole(String roleName) throws SQLException {
        String sql = BASE_SELECT + "WHERE r.role_name = ? AND u.is_active = TRUE ORDER BY sc.category_name, u.full_name";
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roleName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<User> findAllTechnicians() throws SQLException {
        String sql = BASE_SELECT + "WHERE r.role_name = 'TECHNICIAN' ORDER BY u.is_active DESC, sc.category_name, u.full_name";
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int findRoleIdByName(String roleName) throws SQLException {
        String sql = "SELECT role_id FROM roles WHERE role_name = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roleName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("role_id");
            }
        }
        throw new IllegalStateException("Role not found in database: " + roleName);
    }

    public int createUser(User user) throws SQLException {
        String sql = "INSERT INTO users (role_id, department_id, specialty_category_id, full_name, email, password_hash, is_active) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, user.getRoleId());
            if (user.getDepartmentId() != null) ps.setInt(2, user.getDepartmentId());
            else ps.setNull(2, Types.INTEGER);
            if (user.getSpecialtyCategoryId() != null) ps.setInt(3, user.getSpecialtyCategoryId());
            else ps.setNull(3, Types.INTEGER);
            ps.setString(4, user.getFullName().trim());
            ps.setString(5, user.getEmail().trim().toLowerCase());
            ps.setString(6, user.getPasswordHash());
            ps.setBoolean(7, user.isActive());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    user.setUserId(generatedId);
                    return generatedId;
                }
            }
        }
        throw new SQLException("Creating user failed, no ID obtained.");
    }

    public void updateSpecialty(int userId, Integer specialtyCategoryId) throws SQLException {
        String sql = "UPDATE users SET specialty_category_id = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (specialtyCategoryId != null) ps.setInt(1, specialtyCategoryId);
            else ps.setNull(1, Types.INTEGER);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void setActive(int userId, boolean active) throws SQLException {
        String sql = "UPDATE users SET is_active = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void deleteByEmail(String email) throws SQLException {
        String sql = "DELETE FROM users WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            ps.executeUpdate();
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setRoleId(rs.getInt("role_id"));
        u.setRoleName(rs.getString("role_name"));
        int deptId = rs.getInt("department_id");
        u.setDepartmentId(rs.wasNull() ? null : deptId);
        u.setDepartmentName(rs.getString("department_name"));
        int specId = rs.getInt("specialty_category_id");
        u.setSpecialtyCategoryId(rs.wasNull() ? null : specId);
        u.setSpecialtyCategoryName(rs.getString("specialty_category_name"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setActive(rs.getBoolean("is_active"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) u.setCreatedAt(ts.toLocalDateTime());
        return u;
    }
}