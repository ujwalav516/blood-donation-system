package com.blooddonation.dao;

import com.blooddonation.model.Notification;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Notification Data Access Object (DAO)
 * Handles dashboard notifications for users.
 */
public class NotificationDAO {

    /** Creates a new notification for a user. */
    public boolean createNotification(int userId, String message, String type) throws SQLException {
        String sql = "INSERT INTO notifications (user_id, message, type) VALUES (?, ?, ?)";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setString(2, message);
            stmt.setString(3, type);
            return stmt.executeUpdate() > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Gets all notifications for a user (most recent first). */
    public List<Notification> findByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC LIMIT 20";
        Connection conn = null;
        List<Notification> list = new ArrayList<>();
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Notification n = new Notification();
                n.setId(rs.getInt("id"));
                n.setUserId(rs.getInt("user_id"));
                n.setMessage(rs.getString("message"));
                n.setType(rs.getString("type"));
                n.setRead(rs.getBoolean("is_read"));
                n.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(n);
            }
            return list;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Gets unread notification count for a user. */
    public int countUnread(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = false";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
            return 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /** Marks all notifications as read for a user. */
    public boolean markAllRead(int userId) throws SQLException {
        String sql = "UPDATE notifications SET is_read = true WHERE user_id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }
}
