package com.helpdesk.model;

public class TechnicianMetric {
    private int userId;
    private String fullName;
    private int totalAssigned;
    private int resolvedCount;
    private int activeBacklog;
    private double avgResolutionHours;
    private double avgRating;

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public int getTotalAssigned() { return totalAssigned; }
    public void setTotalAssigned(int totalAssigned) { this.totalAssigned = totalAssigned; }

    public int getResolvedCount() { return resolvedCount; }
    public void setResolvedCount(int resolvedCount) { this.resolvedCount = resolvedCount; }

    public int getActiveBacklog() { return activeBacklog; }
    public void setActiveBacklog(int activeBacklog) { this.activeBacklog = activeBacklog; }

    public double getAvgResolutionHours() { return avgResolutionHours; }
    public void setAvgResolutionHours(double avgResolutionHours) { this.avgResolutionHours = avgResolutionHours; }

    public double getAvgRating() { return avgRating; }
    public void setAvgRating(double avgRating) { this.avgRating = avgRating; }
}