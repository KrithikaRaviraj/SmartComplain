package com.example.studentcomplaint.models;

import java.io.Serializable;

public class Complaint implements Serializable {
    private int complaintId;
    private int userId;
    private String title;
    private String category;
    private String description;
    private String priority; // "Low", "Medium", "High"
    private String photoPath;
    private double latitude;
    private double longitude;
    private String status; // "Reported", "Acknowledged", "Assigned", "In Progress", "Resolved", "Rejected"
    private String assignedTo;
    private String createdAt;

    public Complaint() {}

    public Complaint(int complaintId, int userId, String title, String category,
                     String description, String priority, String photoPath,
                     double latitude, double longitude, String status,
                     String assignedTo, String createdAt) {
        this.complaintId = complaintId;
        this.userId = userId;
        this.title = title;
        this.category = category;
        this.description = description;
        this.priority = priority;
        this.photoPath = photoPath;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = status;
        this.assignedTo = assignedTo;
        this.createdAt = createdAt;
    }

    public int getComplaintId() { return complaintId; }
    public void setComplaintId(int complaintId) { this.complaintId = complaintId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
