package com.blooddonation.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class DBConnection {

    private static final String URL ="jdbc:mysql://localhost:3306/smart_blood_donation";
    private static final String USER = "Raksha@123";           // Your MySQL username
    private static final String PASSWORD = "root";       // Your MySQL password
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    /**
     * Gets a connection to the MySQL database.
     * Loads the MySQL JDBC driver and establishes a connection.
     * 
     * @return Connection object to the database
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Load MySQL JDBC Driver
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            System.err.println("Make sure mysql-connector-j-x.x.x.jar is in WEB-INF/lib/");
            throw new SQLException("JDBC Driver not found", e);
        }

        // Establish and return the connection
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Safely closes a database connection.
     * @param connection The connection to close
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }

    /**
     * Tests the database connection.
     * Useful for debugging connection issues.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("Database connection successful!");
            return true;
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            return false;
        }
    }
}
