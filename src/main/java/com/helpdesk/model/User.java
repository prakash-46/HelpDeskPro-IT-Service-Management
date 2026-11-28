package com.helpdesk.model;

import java.time.LocalDateTime;

public class User {
    private int userId;
    private int roleId;
    private String roleName;
    private Integer departmentId;
    private String departmentName;
    private Integer specialtyCategoryId;
    private String specialtyCategoryName;
    private String fullName;
    private String email;
    private String passwordHash;
    private boolean active = true;
    private LocalDateTime createdAt;

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getRoleId() { return roleId; }
    public void setRoleId(int roleId) { this.roleId = roleId; }

    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }

    public Integer getDepartmentId() { return departmentId; }
    public void setDepartmentId(Integer departmentId) { this.departmentId = departmentId; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public Integer getSpecialtyCategoryId() { return specialtyCategoryId; }
    public void setSpecialtyCategoryId(Integer specialtyCategoryId) { this.specialtyCategoryId = specialtyCategoryId; }

    public String getSpecialtyCategoryName() { return specialtyCategoryName; }
    public void setSpecialtyCategoryName(String specialtyCategoryName) { this.specialtyCategoryName = specialtyCategoryName; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}