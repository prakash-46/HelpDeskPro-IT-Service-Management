package com.helpdesk.service;

import com.helpdesk.dao.UserDAO;
import com.helpdesk.model.User;
import com.helpdesk.util.PasswordUtil;
import com.helpdesk.util.ValidationUtil;

import java.sql.SQLException;
import java.util.Optional;

public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public User registerEmployee(String fullName, String email, String password, Integer departmentId) throws SQLException {
        return createAccount(fullName, email, password, "EMPLOYEE", departmentId, null);
    }

    public User createTechnician(String fullName, String email, String password, Integer departmentId, Integer specialtyCategoryId) throws SQLException {
        if (specialtyCategoryId == null) {
            throw new IllegalArgumentException("Please select a problem specialty category for the technician.");
        }
        return createAccount(fullName, email, password, "TECHNICIAN", departmentId, specialtyCategoryId);
    }

    private User createAccount(String fullName, String email, String password, String roleName,
                               Integer departmentId, Integer specialtyCategoryId) throws SQLException {
        if (!ValidationUtil.isNotBlank(fullName)) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 8 characters long.");
        }

        String normalizedEmail = email.trim().toLowerCase();
        if (userDAO.emailExists(normalizedEmail)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        int roleId = userDAO.findRoleIdByName(roleName);
        User user = new User();
        user.setRoleId(roleId);
        user.setRoleName(roleName);
        user.setDepartmentId(departmentId);
        user.setSpecialtyCategoryId(specialtyCategoryId);
        user.setFullName(fullName.trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(PasswordUtil.hashPassword(password));
        user.setActive(true);

        userDAO.createUser(user);
        return user;
    }

    public Optional<User> authenticate(String email, String plainPassword) throws SQLException {
        if (!ValidationUtil.isValidEmail(email) || !ValidationUtil.isNotBlank(plainPassword)) {
            return Optional.empty();
        }
        Optional<User> userOpt = userDAO.findByEmail(email);
        if (userOpt.isEmpty() || !userOpt.get().isActive()) {
            return Optional.empty();
        }
        if (PasswordUtil.verifyPassword(plainPassword, userOpt.get().getPasswordHash())) {
            return userOpt;
        }
        return Optional.empty();
    }

    public void ensureDefaultAccount(String fullName, String email, String plainPassword, String roleName, Integer departmentId) throws SQLException {
        ensureDefaultAccount(fullName, email, plainPassword, roleName, departmentId, null);
    }

    public void ensureDefaultAccount(String fullName, String email, String plainPassword, String roleName,
                                     Integer departmentId, Integer specialtyCategoryId) throws SQLException {
        String normalized = email.trim().toLowerCase();
        Optional<User> existing = userDAO.findByEmail(normalized);
        if (existing.isPresent()) {
            if (specialtyCategoryId != null && existing.get().getSpecialtyCategoryId() == null) {
                userDAO.updateSpecialty(existing.get().getUserId(), specialtyCategoryId);
            }
            return;
        }
        int roleId = userDAO.findRoleIdByName(roleName);
        User user = new User();
        user.setRoleId(roleId);
        user.setRoleName(roleName);
        user.setDepartmentId(departmentId);
        user.setSpecialtyCategoryId(specialtyCategoryId);
        user.setFullName(fullName);
        user.setEmail(normalized);
        user.setPasswordHash(PasswordUtil.hashPassword(plainPassword));
        user.setActive(true);
        userDAO.createUser(user);
    }
}