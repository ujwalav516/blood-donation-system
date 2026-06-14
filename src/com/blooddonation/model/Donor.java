package com.blooddonation.model;

import java.sql.Date;

/**
 * Donor Model Class
 * Represents a blood donor with extended profile information.
 * Linked to a User record via user_id.
 */
public class Donor {
    private int id;
    private int userId;
    private String bloodGroup;
    private String location;
    private int age;
    private double weight;
    private Date lastDonationDate;
    private String availability;   // "available" or "not_available"
    private int totalDonations;

    // Fields from joined User table (for display purposes)
    private String name;
    private String email;
    private String phone;
    private String status;

    // Default constructor
    public Donor() {}

    // Constructor for registration
    public Donor(int userId, String bloodGroup, String location, int age, String availability) {
        this.userId = userId;
        this.bloodGroup = bloodGroup;
        this.location = location;
        this.age = age;
        this.availability = availability;
        this.totalDonations = 0;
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

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public Date getLastDonationDate() { return lastDonationDate; }
    public void setLastDonationDate(Date lastDonationDate) { this.lastDonationDate = lastDonationDate; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }

    public int getTotalDonations() { return totalDonations; }
    public void setTotalDonations(int totalDonations) { this.totalDonations = totalDonations; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Donor{id=" + id + ", bloodGroup='" + bloodGroup +
               "', location='" + location + "', availability='" + availability + "'}";
    }
}
