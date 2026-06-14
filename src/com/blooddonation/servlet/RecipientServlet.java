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
 * RecipientServlet - Handles recipient operations.
 * Actions: dashboard, search, updateProfile
 */
@WebServlet("/RecipientServlet")
public class RecipientServlet extends HttpServlet {

    private RecipientDAO recipientDAO = new RecipientDAO();
    private DonorDAO donorDAO = new DonorDAO();
    private UserDAO userDAO = new UserDAO();
    private RequestDAO requestDAO = new RequestDAO();
    private NotificationDAO notifDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionUtil.validateAccess(request, response, "recipient")) return;

        String action = request.getParameter("action");
        if (action == null) action = "dashboard";

        try {
            int userId = SessionUtil.getUserId(request);
            switch (action) {
                case "dashboard":
                    showDashboard(request, response, userId);
                    break;
                case "search":
                    searchDonors(request, response, userId);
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

        if (!SessionUtil.validateAccess(request, response, "recipient")) return;

        String action = request.getParameter("action");
        int userId = SessionUtil.getUserId(request);

        try {
            if ("updateProfile".equals(action)) {
                updateProfile(request, response, userId);
            } else {
                response.sendRedirect("RecipientServlet?action=dashboard");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("RecipientServlet?action=dashboard&error=Server+error");
        }
    }

    private void showDashboard(HttpServletRequest request, HttpServletResponse response, int userId)
            throws Exception {
        User user = userDAO.findById(userId);
        Recipient recipient = recipientDAO.findByUserId(userId);
        List<Notification> notifications = notifDAO.findByUserId(userId);
        int unreadCount = notifDAO.countUnread(userId);

        // Get this recipient's requests
        List<BloodRequest> myRequests = null;
        if (recipient != null) {
            myRequests = requestDAO.findByRecipientId(recipient.getId());
        }

        request.setAttribute("user", user);
        request.setAttribute("recipient", recipient);
        request.setAttribute("myRequests", myRequests);
        request.setAttribute("notifications", notifications);
        request.setAttribute("unreadCount", unreadCount);

        request.getRequestDispatcher("recipient-dashboard.jsp").forward(request, response);
    }

    private void searchDonors(HttpServletRequest request, HttpServletResponse response, int userId)
            throws Exception {
        String bloodGroup = request.getParameter("bloodGroup");
        String location = request.getParameter("location");

        List<Donor> results;

        // Search based on provided filters
        if (bloodGroup != null && !bloodGroup.isEmpty() && location != null && !location.isEmpty()) {
            results = donorDAO.searchByBloodGroupAndLocation(bloodGroup, location);
        } else if (bloodGroup != null && !bloodGroup.isEmpty()) {
            results = donorDAO.searchByBloodGroup(bloodGroup);
        } else if (location != null && !location.isEmpty()) {
            results = donorDAO.searchByLocation(location);
        } else {
            results = donorDAO.findAll();
        }

        User user = userDAO.findById(userId);
        Recipient recipient = recipientDAO.findByUserId(userId);
        List<Notification> notifications = notifDAO.findByUserId(userId);
        int unreadCount = notifDAO.countUnread(userId);
        List<BloodRequest> myRequests = null;
        if (recipient != null) {
            myRequests = requestDAO.findByRecipientId(recipient.getId());
        }

        request.setAttribute("user", user);
        request.setAttribute("recipient", recipient);
        request.setAttribute("searchResults", results);
        request.setAttribute("myRequests", myRequests);
        request.setAttribute("notifications", notifications);
        request.setAttribute("unreadCount", unreadCount);
        request.setAttribute("searchBloodGroup", bloodGroup);
        request.setAttribute("searchLocation", location);

        request.getRequestDispatcher("recipient-dashboard.jsp").forward(request, response);
    }

    private void updateProfile(HttpServletRequest request, HttpServletResponse response, int userId)
            throws Exception {
        String bloodGroup = request.getParameter("bloodGroup");
        String location = request.getParameter("location");
        String hospital = request.getParameter("hospital");
        String name = request.getParameter("name");
        String phone = request.getParameter("phone");

        Recipient recipient = recipientDAO.findByUserId(userId);
        if (recipient != null) {
            recipient.setBloodGroup(bloodGroup);
            recipient.setLocation(location);
            recipient.setHospital(hospital);
            recipientDAO.updateRecipient(recipient);
        }

        User user = userDAO.findById(userId);
        if (user != null && name != null) {
            user.setName(name.trim());
            user.setPhone(phone != null ? phone.trim() : "");
            userDAO.updateUser(user);
        }

        response.sendRedirect("RecipientServlet?action=dashboard&message=Profile+updated");
    }
}
