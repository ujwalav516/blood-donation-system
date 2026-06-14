package com.blooddonation.model;

/**
 * Recipient Model Class
 * Represents a blood recipient with their profile information.
 * Linked to a User record via user_id.
 */
public class Recipient {
    private int id;
    private int userId;
    private String bloodGroup;
    private String location;
    private String hospital;
    private String urgency;    // "normal", "urgent", "critical"

    // Fields from joined User table (for display purposes)
    private String name;
    private String email;
    private String phone;

    // Default constructor
    public Recipient() {}

    // Constructor for registration
    public Recipient(int userId, String bloodGroup, String location, String hospital) {
        this.userId = userId;
        this.bloodGroup = bloodGroup;
        this.location = location;
        this.hospital = hospital;
        this.urgency = "normal";
    }

    // ---- Getters and Setters ----

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getHospital() { return hospital; }
    public void setHospital(String hospital) { this.hospital = hospital; }

    public String getUrgency() { return urgency; }
    public void setUrgency(String urgency) { this.urgency = urgency; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return "Recipient{id=" + id + ", bloodGroup='" + bloodGroup +
               "', location='" + location + "', hospital='" + hospital + "'}";
    }
}
