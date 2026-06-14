package com.blooddonation.dao;

import com.blooddonation.model.Recipient;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Recipient Data Access Object (DAO)
 * Handles all database operations for the recipients table.
 */
public class RecipientDAO {

    /** Creates a new recipient profile. */
    public boolean createRecipient(Recipient recipient) throws SQLException {
        String sql = "INSERT INTO recipients (user_id, blood_group, location, hospital, urgency) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, recipient.getUserId());
            stmt.setString(2, recipient.getBloodGroup());
            stmt.setString(3, recipient.getLocation());
            stmt.setString(4, recipient.getHospital());
            stmt.setString(5, recipient.getUrgency() != null ? recipient.getUrgency() : "normal");
            return stmt.executeUpdate() > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Finds a recipient by user ID. */
    public Recipient findByUserId(int userId) throws SQLException {
        String sql = "SELECT r.*, u.name, u.email, u.phone FROM recipients r JOIN users u ON r.user_id = u.id WHERE r.user_id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return extractRecipient(rs);
            return null;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Finds a recipient by recipient ID. */
    public Recipient findById(int recipientId) throws SQLException {
        String sql = "SELECT r.*, u.name, u.email, u.phone FROM recipients r JOIN users u ON r.user_id = u.id WHERE r.id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, recipientId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return extractRecipient(rs);
            return null;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Gets all recipients. */
    public List<Recipient> findAll() throws SQLException {
        String sql = "SELECT r.*, u.name, u.email, u.phone FROM recipients r JOIN users u ON r.user_id = u.id ORDER BY r.id DESC";
        Connection conn = null;
        List<Recipient> list = new ArrayList<>();
        try {
            conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) list.add(extractRecipient(rs));
            return list;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Updates recipient profile. */
    public boolean updateRecipient(Recipient recipient) throws SQLException {
        String sql = "UPDATE recipients SET blood_group = ?, location = ?, hospital = ?, urgency = ? WHERE user_id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, recipient.getBloodGroup());
            stmt.setString(2, recipient.getLocation());
            stmt.setString(3, recipient.getHospital());
            stmt.setString(4, recipient.getUrgency());
            stmt.setInt(5, recipient.getUserId());
            return stmt.executeUpdate() > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    private Recipient extractRecipient(ResultSet rs) throws SQLException {
        Recipient r = new Recipient();
        r.setId(rs.getInt("id"));
        r.setUserId(rs.getInt("user_id"));
        r.setBloodGroup(rs.getString("blood_group"));
        r.setLocation(rs.getString("location"));
        r.setHospital(rs.getString("hospital"));
        r.setUrgency(rs.getString("urgency"));
        r.setName(rs.getString("name"));
        r.setEmail(rs.getString("email"));
        r.setPhone(rs.getString("phone"));
        return r;
    }
}
