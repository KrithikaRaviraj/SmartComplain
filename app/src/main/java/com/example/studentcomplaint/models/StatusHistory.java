package com.example.studentcomplaint.models;

public class StatusHistory {
    private int historyId;
    private int complaintId;
    private String status;
    private String remarks;
    private String updatedAt;

    public StatusHistory() {}

    public StatusHistory(int historyId, int complaintId, String status, String remarks, String updatedAt) {
        this.historyId = historyId;
        this.complaintId = complaintId;
        this.status = status;
        this.remarks = remarks;
        this.updatedAt = updatedAt;
    }

    public int getHistoryId() { return historyId; }
    public void setHistoryId(int historyId) { this.historyId = historyId; }

    public int getComplaintId() { return complaintId; }
    public void setComplaintId(int complaintId) { this.complaintId = complaintId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
