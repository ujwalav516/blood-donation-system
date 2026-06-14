package com.blooddonation.dao;

import com.blooddonation.model.BloodRequest;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Request Data Access Object (DAO)
 * Handles all database operations for the requests table.
 */
public class RequestDAO {

    /** Creates a new blood request. */
    public boolean createRequest(BloodRequest request) throws SQLException {
        String sql = "INSERT INTO requests (donor_id, recipient_id, blood_group, units, message, status) VALUES (?, ?, ?, ?, ?, 'pending')";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, request.getDonorId());
            stmt.setInt(2, request.getRecipientId());
            stmt.setString(3, request.getBloodGroup());
            stmt.setInt(4, request.getUnits());
            stmt.setString(5, request.getMessage());
            return stmt.executeUpdate() > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Finds a request by ID with donor and recipient names. */
    public BloodRequest findById(int requestId) throws SQLException {
        String sql = "SELECT r.*, du.name AS donor_name, ru.name AS recipient_name, " +
                "d.location AS donor_location, rec.location AS recipient_location, rec.hospital AS recipient_hospital " +
                "FROM requests r " +
                "JOIN donors d ON r.donor_id = d.id JOIN users du ON d.user_id = du.id " +
                "JOIN recipients rec ON r.recipient_id = rec.id JOIN users ru ON rec.user_id = ru.id " +
                "WHERE r.id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, requestId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return extractRequest(rs);
            return null;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Gets all requests for a specific donor (by donor table ID). */
    public List<BloodRequest> findByDonorId(int donorId) throws SQLException {
        String sql = "SELECT r.*, du.name AS donor_name, ru.name AS recipient_name, " +
                "d.location AS donor_location, rec.location AS recipient_location, rec.hospital AS recipient_hospital " +
                "FROM requests r " +
                "JOIN donors d ON r.donor_id = d.id JOIN users du ON d.user_id = du.id " +
                "JOIN recipients rec ON r.recipient_id = rec.id JOIN users ru ON rec.user_id = ru.id " +
                "WHERE r.donor_id = ? ORDER BY r.request_date DESC";
        Connection conn = null;
        List<BloodRequest> list = new ArrayList<>();
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, donorId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(extractRequest(rs));
            return list;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Gets all requests made by a specific recipient. */
    public List<BloodRequest> findByRecipientId(int recipientId) throws SQLException {
        String sql = "SELECT r.*, du.name AS donor_name, ru.name AS recipient_name, " +
                "d.location AS donor_location, rec.location AS recipient_location, rec.hospital AS recipient_hospital " +
                "FROM requests r " +
                "JOIN donors d ON r.donor_id = d.id JOIN users du ON d.user_id = du.id " +
                "JOIN recipients rec ON r.recipient_id = rec.id JOIN users ru ON rec.user_id = ru.id " +
                "WHERE r.recipient_id = ? ORDER BY r.request_date DESC";
        Connection conn = null;
        List<BloodRequest> list = new ArrayList<>();
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, recipientId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(extractRequest(rs));
            return list;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Gets all requests (for admin). */
    public List<BloodRequest> findAll() throws SQLException {
        String sql = "SELECT r.*, du.name AS donor_name, ru.name AS recipient_name, " +
                "d.location AS donor_location, rec.location AS recipient_location, rec.hospital AS recipient_hospital " +
                "FROM requests r " +
                "JOIN donors d ON r.donor_id = d.id JOIN users du ON d.user_id = du.id " +
                "JOIN recipients rec ON r.recipient_id = rec.id JOIN users ru ON rec.user_id = ru.id " +
                "ORDER BY r.request_date DESC";
        Connection conn = null;
        List<BloodRequest> list = new ArrayList<>();
        try {
            conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) list.add(extractRequest(rs));
            return list;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Updates request status. */
    public boolean updateStatus(int requestId, String status) throws SQLException {
        String sql = "UPDATE requests SET status = ?, response_date = CURRENT_TIMESTAMP WHERE id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, status);
            stmt.setInt(2, requestId);
            return stmt.executeUpdate() > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Counts requests by status. */
    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM requests WHERE status = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
            return 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Counts all requests. */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM requests";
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

    private BloodRequest extractRequest(ResultSet rs) throws SQLException {
        BloodRequest req = new BloodRequest();
        req.setId(rs.getInt("id"));
        req.setDonorId(rs.getInt("donor_id"));
        req.setRecipientId(rs.getInt("recipient_id"));
        req.setBloodGroup(rs.getString("blood_group"));
        req.setUnits(rs.getInt("units"));
        req.setMessage(rs.getString("message"));
        req.setStatus(rs.getString("status"));
        req.setRequestDate(rs.getTimestamp("request_date"));
        req.setResponseDate(rs.getTimestamp("response_date"));
        req.setDonorName(rs.getString("donor_name"));
        req.setRecipientName(rs.getString("recipient_name"));
        req.setDonorLocation(rs.getString("donor_location"));
        req.setRecipientLocation(rs.getString("recipient_location"));
        req.setRecipientHospital(rs.getString("recipient_hospital"));
        return req;
    }
}
