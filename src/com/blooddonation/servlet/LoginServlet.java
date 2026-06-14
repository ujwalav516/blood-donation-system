package com.blooddonation.servlet;

import com.blooddonation.dao.UserDAO;
import com.blooddonation.model.User;
import com.blooddonation.util.PasswordUtil;
import com.blooddonation.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * LoginServlet - Handles user authentication.
 * POST: Validates credentials and creates session.
 */
@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        // Basic validation
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            response.sendRedirect("login.html?error=Please+fill+in+all+fields");
            return;
        }

        try {
            // Hash the password and check against database
            String hashedPassword = PasswordUtil.hashPassword(password.trim());
            User user = userDAO.findByEmailAndPassword(email.trim(), hashedPassword);

            if (user == null) {
                response.sendRedirect("login.html?error=Invalid+email+or+password");
                return;
            }

            // Check if account is approved
            if ("pending".equals(user.getStatus())) {
                response.sendRedirect("login.html?error=Account+pending+approval.+Please+wait.");
                return;
            }
            if ("rejected".equals(user.getStatus())) {
                response.sendRedirect("login.html?error=Account+has+been+rejected.+Contact+admin.");
                return;
            }

            // Create session for the user
            SessionUtil.createSession(request, user.getId(), user.getName(),
                    user.getEmail(), user.getRole());

            // Redirect based on role
            switch (user.getRole()) {
                case "admin":
                    response.sendRedirect("AdminServlet?action=dashboard");
                    break;
                case "donor":
                    response.sendRedirect("DonorServlet?action=dashboard");
                    break;
                case "recipient":
                    response.sendRedirect("RecipientServlet?action=dashboard");
                    break;
                default:
                    response.sendRedirect("index.html");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("login.html?error=Server+error.+Please+try+again.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("login.html");
    }
}
