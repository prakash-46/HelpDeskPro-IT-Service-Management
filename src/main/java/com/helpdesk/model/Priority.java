package com.helpdesk.model;

public class Priority {
    private int priorityId;
    private String priorityName;
    private int responseMinutes;
    private int resolutionMinutes;

    public Priority() {}

    public Priority(int priorityId, String priorityName, int responseMinutes, int resolutionMinutes) {
        this.priorityId = priorityId;
        this.priorityName = priorityName;
        this.responseMinutes = responseMinutes;
        this.resolutionMinutes = resolutionMinutes;
    }

    public int getPriorityId() { return priorityId; }
    public void setPriorityId(int priorityId) { this.priorityId = priorityId; }

    public String getPriorityName() { return priorityName; }
    public void setPriorityName(String priorityName) { this.priorityName = priorityName; }

    public int getResponseMinutes() { return responseMinutes; }
    public void setResponseMinutes(int responseMinutes) { this.responseMinutes = responseMinutes; }

    public int getResolutionMinutes() { return resolutionMinutes; }
    public void setResolutionMinutes(int resolutionMinutes) { this.resolutionMinutes = resolutionMinutes; }
}