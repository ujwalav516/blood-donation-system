package com.blooddonation.dao;

import com.blooddonation.model.Donor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Donor Data Access Object (DAO)
 * Handles all database operations related to the donors table.
 */
public class DonorDAO {

    /** Creates a new donor profile linked to an existing user. */
    public boolean createDonor(Donor donor) throws SQLException {
        String sql = "INSERT INTO donors (user_id, blood_group, location, age, availability) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, donor.getUserId());
            stmt.setString(2, donor.getBloodGroup());
            stmt.setString(3, donor.getLocation());
            stmt.setInt(4, donor.getAge());
            stmt.setString(5, donor.getAvailability());
            return stmt.executeUpdate() > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Finds a donor by their user ID (joins with users table). */
    public Donor findByUserId(int userId) throws SQLException {
        String sql = "SELECT d.*, u.name, u.email, u.phone, u.status FROM donors d JOIN users u ON d.user_id = u.id WHERE d.user_id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return extractDonor(rs);
            return null;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Finds a donor by their donor ID. */
    public Donor findById(int donorId) throws SQLException {
        String sql = "SELECT d.*, u.name, u.email, u.phone, u.status FROM donors d JOIN users u ON d.user_id = u.id WHERE d.id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, donorId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return extractDonor(rs);
            return null;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Gets all active donors. */
    public List<Donor> findAll() throws SQLException {
        String sql = "SELECT d.*, u.name, u.email, u.phone, u.status FROM donors d JOIN users u ON d.user_id = u.id WHERE u.status = 'active' ORDER BY d.id DESC";
        Connection conn = null;
        List<Donor> donors = new ArrayList<>();
        try {
            conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) donors.add(extractDonor(rs));
            return donors;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Searches available donors by blood group. */
    public List<Donor> searchByBloodGroup(String bloodGroup) throws SQLException {
        String sql = "SELECT d.*, u.name, u.email, u.phone, u.status FROM donors d JOIN users u ON d.user_id = u.id WHERE d.blood_group = ? AND d.availability = 'available' AND u.status = 'active'";
        Connection conn = null;
        List<Donor> donors = new ArrayList<>();
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, bloodGroup);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) donors.add(extractDonor(rs));
            return donors;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Searches available donors by location (partial match). */
    public List<Donor> searchByLocation(String location) throws SQLException {
        String sql = "SELECT d.*, u.name, u.email, u.phone, u.status FROM donors d JOIN users u ON d.user_id = u.id WHERE d.location LIKE ? AND d.availability = 'available' AND u.status = 'active'";
        Connection conn = null;
        List<Donor> donors = new ArrayList<>();
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, "%" + location + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) donors.add(extractDonor(rs));
            return donors;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Searches donors by both blood group AND location. */
    public List<Donor> searchByBloodGroupAndLocation(String bloodGroup, String location) throws SQLException {
        String sql = "SELECT d.*, u.name, u.email, u.phone, u.status FROM donors d JOIN users u ON d.user_id = u.id WHERE d.blood_group = ? AND d.location LIKE ? AND d.availability = 'available' AND u.status = 'active'";
        Connection conn = null;
        List<Donor> donors = new ArrayList<>();
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, bloodGroup);
            stmt.setString(2, "%" + location + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) donors.add(extractDonor(rs));
            return donors;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Updates donor profile. */
    public boolean updateDonor(Donor donor) throws SQLException {
        String sql = "UPDATE donors SET blood_group = ?, location = ?, age = ?, availability = ? WHERE user_id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, donor.getBloodGroup());
            stmt.setString(2, donor.getLocation());
            stmt.setInt(3, donor.getAge());
            stmt.setString(4, donor.getAvailability());
            stmt.setInt(5, donor.getUserId());
            return stmt.executeUpdate() > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Toggles availability status. */
    public boolean updateAvailability(int userId, String availability) throws SQLException {
        String sql = "UPDATE donors SET availability = ? WHERE user_id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, availability);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Increments donation count. */
    public boolean incrementDonationCount(int donorId) throws SQLException {
        String sql = "UPDATE donors SET total_donations = total_donations + 1, last_donation_date = CURRENT_DATE WHERE id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, donorId);
            return stmt.executeUpdate() > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Counts available donors. */
    public int countAvailable() throws SQLException {
        String sql = "SELECT COUNT(*) FROM donors d JOIN users u ON d.user_id = u.id WHERE d.availability = 'available' AND u.status = 'active'";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(sql);
            if (rs.next()) return rs.getInt(1);
            return 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Extracts a Donor from ResultSet. */
    private Donor extractDonor(ResultSet rs) throws SQLException {
        Donor donor = new Donor();
        donor.setId(rs.getInt("id"));
        donor.setUserId(rs.getInt("user_id"));
        donor.setBloodGroup(rs.getString("blood_group"));
        donor.setLocation(rs.getString("location"));
        donor.setAge(rs.getInt("age"));
        donor.setAvailability(rs.getString("availability"));
        donor.setTotalDonations(rs.getInt("total_donations"));
        donor.setWeight(rs.getDouble("weight"));
        donor.setLastDonationDate(rs.getDate("last_donation_date"));
        donor.setName(rs.getString("name"));
        donor.setEmail(rs.getString("email"));
        donor.setPhone(rs.getString("phone"));
        donor.setStatus(rs.getString("status"));
        return donor;
    }
}
