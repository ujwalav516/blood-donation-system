package com.blooddonation.servlet;

import com.blooddonation.dao.*;
import com.blooddonation.model.*;
import com.blooddonation.util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * RegisterServlet - Handles new user registration.
 * Supports both donor and recipient registration.
 */
@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();
    private DonorDAO donorDAO = new DonorDAO();
    private RecipientDAO recipientDAO = new RecipientDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get common fields
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String phone = request.getParameter("phone");
        String role = request.getParameter("role");
        String bloodGroup = request.getParameter("bloodGroup");
        String location = request.getParameter("location");

        // Basic validation
        if (name == null || name.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            password == null || password.trim().isEmpty() ||
            role == null || role.trim().isEmpty()) {
            response.sendRedirect("register.html?error=Please+fill+all+required+fields");
            return;
        }

        try {
            // Check if email already exists
            if (userDAO.findByEmail(email.trim()) != null) {
                response.sendRedirect("register.html?error=Email+already+registered");
                return;
            }

            // Hash the password
            String hashedPassword = PasswordUtil.hashPassword(password.trim());

            // Create user record
            User user = new User(name.trim(), email.trim(), hashedPassword,
                    phone != null ? phone.trim() : "", role.trim());
            int userId = userDAO.createUser(user);

            if (userId == -1) {
                response.sendRedirect("register.html?error=Registration+failed.+Try+again.");
                return;
            }

            // Create role-specific profile
            if ("donor".equals(role)) {
                String ageStr = request.getParameter("age");
                int age = (ageStr != null && !ageStr.isEmpty()) ? Integer.parseInt(ageStr) : 0;

                Donor donor = new Donor(userId,
                        bloodGroup != null ? bloodGroup : "O+",
                        location != null ? location.trim() : "",
                        age, "available");
                donorDAO.createDonor(donor);

            } else if ("recipient".equals(role)) {
                String hospital = request.getParameter("hospital");

                Recipient recipient = new Recipient(userId,
                        bloodGroup != null ? bloodGroup : "O+",
                        location != null ? location.trim() : "",
                        hospital != null ? hospital.trim() : "");
                recipientDAO.createRecipient(recipient);
            }

            // Send notification to admin about new registration
            NotificationDAO notifDAO = new NotificationDAO();
            // Notify admin (user ID 1)
            notifDAO.createNotification(1,
                    "New " + role + " registration: " + name.trim() + " (" + email.trim() + ")",
                    "info");

            response.sendRedirect("login.html?message=Registration+successful!+Wait+for+admin+approval.");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("register.html?error=Server+error.+Please+try+again.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("register.html");
    }
}
