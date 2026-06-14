package com.blooddonation.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Password Utility Class
 * Provides methods for hashing passwords using SHA-256.
 * Used for secure password storage and verification.
 */
public class PasswordUtil {

    /**
     * Hashes a plain-text password using SHA-256 algorithm.
     * @param password The plain-text password to hash
     * @return The SHA-256 hashed password as a hex string
     */
    public static String hashPassword(String password) {
        try {
            // Get SHA-256 message digest instance
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            // Compute the hash bytes
            byte[] hashBytes = md.digest(password.getBytes());

            // Convert byte array to hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is always available in Java, so this shouldn't happen
            throw new RuntimeException("Error hashing password", e);
        }
    }

    /**
     * Verifies a plain-text password against a stored hash.
     * @param password The plain-text password to verify
     * @param hashedPassword The stored hashed password
     * @return true if the password matches, false otherwise
     */
    public static boolean verifyPassword(String password, String hashedPassword) {
        String hashedInput = hashPassword(password);
        return hashedInput.equals(hashedPassword);
    }
}
