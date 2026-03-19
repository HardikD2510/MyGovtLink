package com.example.mygovtlink;

public class Complaint {
    private String id;
    private String userName;
    private String department;
    private String description;
    private String location;
    private String status;
    private String imageUrl;
    private String priority;
    private long timestamp;
    private int escalationLevel;
    private long lastUpdated;

    public Complaint() {}

    public Complaint(String id, String userName, String department, String description, String location, String status, String imageUrl, String priority, long timestamp, int escalationLevel, long lastUpdated) {
        this.id = id;
        this.userName = userName;
        this.department = department;
        this.description = description;
        this.location = location;
        this.status = status;
        this.imageUrl = imageUrl;
        this.priority = priority;
        this.timestamp = timestamp;
        this.escalationLevel = escalationLevel;
        this.lastUpdated = lastUpdated;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public int getEscalationLevel() { return escalationLevel; }
    public void setEscalationLevel(int escalationLevel) { this.escalationLevel = escalationLevel; }
    public long getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(long lastUpdated) { this.lastUpdated = lastUpdated; }
}
