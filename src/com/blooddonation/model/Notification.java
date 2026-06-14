package com.blooddonation.model;

import java.sql.Timestamp;

/**
 * Notification Model Class
 * Represents a notification message for dashboard alerts.
 * Notifications are tied to a specific user.
 */
public class Notification {
    private int id;
    private int userId;
    private String message;
    private String type;       // "info", "success", "warning", "error"
    private boolean isRead;
    private Timestamp createdAt;

    // Default constructor
    public Notification() {}

    // Constructor for creating a new notification
    public Notification(int userId, String message, String type) {
        this.userId = userId;
        this.message = message;
        this.type = type;
        this.isRead = false;
    }

    // ---- Getters and Setters ----

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
