package com.blooddonation.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Session Utility Class
 * Provides helper methods for managing user sessions.
 * Used across servlets for authentication checks and session data access.
 */
public class SessionUtil {

    // Session timeout in seconds (30 minutes)
    private static final int SESSION_TIMEOUT = 1800;

    /**
     * Creates a new session for a logged-in user.
     * Stores user ID, name, email, and role in the session.
     */
    public static void createSession(HttpServletRequest request,
                                      int userId, String name,
                                      String email, String role) {
        // Invalidate any existing session first
        HttpSession existingSession = request.getSession(false);
        if (existingSession != null) {
            existingSession.invalidate();
        }

        // Create a new session
        HttpSession session = request.getSession(true);
        session.setMaxInactiveInterval(SESSION_TIMEOUT);

        // Store user info in session
        session.setAttribute("userId", userId);
        session.setAttribute("userName", name);
        session.setAttribute("userEmail", email);
        session.setAttribute("userRole", role);
        session.setAttribute("isLoggedIn", true);
    }

    /**
     * Destroys the current session (logout).
     */
    public static void destroySession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    /**
     * Checks if the user is logged in.
     * @return true if a valid session exists with login flag
     */
    public static boolean isLoggedIn(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return false;
        Boolean isLoggedIn = (Boolean) session.getAttribute("isLoggedIn");
        return isLoggedIn != null && isLoggedIn;
    }

    /**
     * Gets the logged-in user's ID from the session.
     * @return user ID, or -1 if not logged in
     */
    public static int getUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return -1;
        Integer userId = (Integer) session.getAttribute("userId");
        return userId != null ? userId : -1;
    }

    /**
     * Gets the logged-in user's role from the session.
     * @return user role string, or null if not logged in
     */
    public static String getUserRole(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        return (String) session.getAttribute("userRole");
    }

    /**
     * Gets the logged-in user's name from the session.
     */
    public static String getUserName(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        return (String) session.getAttribute("userName");
    }

    /**
     * Validates that the user is logged in and has the required role.
     * Redirects to login page if not authenticated.
     * @return true if authorized, false if redirected
     */
    public static boolean validateAccess(HttpServletRequest request,
                                          HttpServletResponse response,
                                          String requiredRole) throws IOException {
        if (!isLoggedIn(request)) {
            response.sendRedirect("login.html?error=Please+login+first");
            return false;
        }

        String userRole = getUserRole(request);
        if (requiredRole != null && !requiredRole.equals(userRole)) {
            response.sendRedirect("login.html?error=Unauthorized+access");
            return false;
        }

        return true;
    }
}
