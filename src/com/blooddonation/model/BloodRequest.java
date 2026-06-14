package com.blooddonation.model;

import java.sql.Timestamp;

/**
 * BloodRequest Model Class
 * Represents a blood donation request from a recipient to a donor.
 * Tracks the status of the request through its lifecycle.
 */
public class BloodRequest {
    private int id;
    private int donorId;
    private int recipientId;
    private String bloodGroup;
    private int units;
    private String message;
    private String status;          // "pending", "approved", "rejected", "completed"
    private Timestamp requestDate;
    private Timestamp responseDate;

    // Fields from joined tables (for display purposes)
    private String donorName;
    private String recipientName;
    private String donorLocation;
    private String recipientLocation;
    private String recipientHospital;

    // Default constructor
    public BloodRequest() {}

    // Constructor for creating a new request
    public BloodRequest(int donorId, int recipientId, String bloodGroup, int units, String message) {
        this.donorId = donorId;
        this.recipientId = recipientId;
        this.bloodGroup = bloodGroup;
        this.units = units;
        this.message = message;
        this.status = "pending";
    }

    // ---- Getters and Setters ----

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getDonorId() { return donorId; }
    public void setDonorId(int donorId) { this.donorId = donorId; }

    public int getRecipientId() { return recipientId; }
    public void setRecipientId(int recipientId) { this.recipientId = recipientId; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public int getUnits() { return units; }
    public void setUnits(int units) { this.units = units; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getRequestDate() { return requestDate; }
    public void setRequestDate(Timestamp requestDate) { this.requestDate = requestDate; }

    public Timestamp getResponseDate() { return responseDate; }
    public void setResponseDate(Timestamp responseDate) { this.responseDate = responseDate; }

    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }

    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }

    public String getDonorLocation() { return donorLocation; }
    public void setDonorLocation(String donorLocation) { this.donorLocation = donorLocation; }

    public String getRecipientLocation() { return recipientLocation; }
    public void setRecipientLocation(String recipientLocation) { this.recipientLocation = recipientLocation; }

    public String getRecipientHospital() { return recipientHospital; }
    public void setRecipientHospital(String recipientHospital) { this.recipientHospital = recipientHospital; }

    @Override
    public String toString() {
        return "BloodRequest{id=" + id + ", bloodGroup='" + bloodGroup +
               "', status='" + status + "', units=" + units + "}";
    }
}
