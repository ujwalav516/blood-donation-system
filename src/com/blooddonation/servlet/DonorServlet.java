package com.blooddonation.servlet;

import com.blooddonation.dao.*;
import com.blooddonation.model.*;
import com.blooddonation.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * DonorServlet - Handles all donor-related operations.
 * Actions: dashboard, updateProfile, toggleAvailability
 */
@WebServlet("/DonorServlet")
public class DonorServlet extends HttpServlet {

    private DonorDAO donorDAO = new DonorDAO();
    private UserDAO userDAO = new UserDAO();
    private RequestDAO requestDAO = new RequestDAO();
    private NotificationDAO notifDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionUtil.validateAccess(request, response, "donor")) return;

        String action = request.getParameter("action");
        if (action == null) action = "dashboard";

        try {
            int userId = SessionUtil.getUserId(request);

            switch (action) {
                case "dashboard":
                    showDashboard(request, response, userId);
                    break;
                default:
                    showDashboard(request, response, userId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("login.html?error=Server+error");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionUtil.validateAccess(request, response, "donor")) return;

        String action = request.getParameter("action");
        int userId = SessionUtil.getUserId(request);

        try {
            switch (action) {
                case "updateProfile":
                    updateProfile(request, response, userId);
                    break;
                case "toggleAvailability":
                    toggleAvailability(request, response, userId);
                    break;
                case "respondRequest":
                    respondToRequest(request, response, userId);
                    break;
                default:
                    response.sendRedirect("DonorServlet?action=dashboard");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("DonorServlet?action=dashboard&error=Server+error");
        }
    }

    private void showDashboard(HttpServletRequest request, HttpServletResponse response, int userId)
            throws Exception {
        Donor donor = donorDAO.findByUserId(userId);
        User user = userDAO.findById(userId);
        List<Notification> notifications = notifDAO.findByUserId(userId);
        int unreadCount = notifDAO.countUnread(userId);

        // Get requests directed to this donor
        List<BloodRequest> requests = null;
        if (donor != null) {
            requests = requestDAO.findByDonorId(donor.getId());
        }

        request.setAttribute("user", user);
        request.setAttribute("donor", donor);
        request.setAttribute("requests", requests);
        request.setAttribute("notifications", notifications);
        request.setAttribute("unreadCount", unreadCount);

        request.getRequestDispatcher("donor-dashboard.jsp").forward(request, response);
    }

    private void updateProfile(HttpServletRequest request, HttpServletResponse response, int userId)
            throws Exception {
        String bloodGroup = request.getParameter("bloodGroup");
        String location = request.getParameter("location");
        String ageStr = request.getParameter("age");
        String name = request.getParameter("name");
        String phone = request.getParameter("phone");

        int age = (ageStr != null && !ageStr.isEmpty()) ? Integer.parseInt(ageStr) : 0;

        // Update donor profile
        Donor donor = donorDAO.findByUserId(userId);
        if (donor != null) {
            donor.setBloodGroup(bloodGroup);
            donor.setLocation(location);
            donor.setAge(age);
            donorDAO.updateDonor(donor);
        }

        // Update user info
        User user = userDAO.findById(userId);
        if (user != null && name != null) {
            user.setName(name.trim());
            user.setPhone(phone != null ? phone.trim() : "");
            userDAO.updateUser(user);
        }

        response.sendRedirect("DonorServlet?action=dashboard&message=Profile+updated+successfully");
    }

    private void toggleAvailability(HttpServletRequest request, HttpServletResponse response, int userId)
            throws Exception {
        Donor donor = donorDAO.findByUserId(userId);
        if (donor != null) {
            String newStatus = "available".equals(donor.getAvailability()) ? "not_available" : "available";
            donorDAO.updateAvailability(userId, newStatus);
        }
        response.sendRedirect("DonorServlet?action=dashboard&message=Availability+updated");
    }

    private void respondToRequest(HttpServletRequest request, HttpServletResponse response, int userId)
            throws Exception {
        String requestIdStr = request.getParameter("requestId");
        String status = request.getParameter("status");

        if (requestIdStr != null && status != null) {
            int requestId = Integer.parseInt(requestIdStr);
            requestDAO.updateStatus(requestId, status);

            // If approved, increment donation count
            BloodRequest br = requestDAO.findById(requestId);
            if (br != null && "completed".equals(status)) {
                donorDAO.incrementDonationCount(br.getDonorId());
            }

            // Notify the recipient
            if (br != null) {
                Recipient rec = new RecipientDAO().findById(br.getRecipientId());
                if (rec != null) {
                    String msg = "Your blood request has been " + status + " by donor " + SessionUtil.getUserName(request);
                    notifDAO.createNotification(rec.getUserId(), msg,
                            "approved".equals(status) ? "success" : "warning");
                }
            }
        }
        response.sendRedirect("DonorServlet?action=dashboard&message=Request+" + status);
    }
}
