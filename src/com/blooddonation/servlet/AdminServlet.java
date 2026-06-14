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
 * AdminServlet - Handles admin panel operations.
 * Actions: dashboard, approveUser, rejectUser, deleteUser, manageRequests
 */
@WebServlet("/AdminServlet")
public class AdminServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();
    private DonorDAO donorDAO = new DonorDAO();
    private RequestDAO requestDAO = new RequestDAO();
    private NotificationDAO notifDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionUtil.validateAccess(request, response, "admin")) return;

        String action = request.getParameter("action");
        if (action == null) action = "dashboard";

        try {
            switch (action) {
                case "dashboard":
                    showDashboard(request, response);
                    break;
                case "users":
                    showUsers(request, response);
                    break;
                case "requests":
                    showRequests(request, response);
                    break;
                default:
                    showDashboard(request, response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("login.html?error=Server+error");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionUtil.validateAccess(request, response, "admin")) return;

        String action = request.getParameter("action");

        try {
            switch (action) {
                case "approveUser":
                    changeUserStatus(request, response, "active");
                    break;
                case "rejectUser":
                    changeUserStatus(request, response, "rejected");
                    break;
                case "deleteUser":
                    deleteUser(request, response);
                    break;
                case "updateRequestStatus":
                    updateRequestStatus(request, response);
                    break;
                default:
                    response.sendRedirect("AdminServlet?action=dashboard");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("AdminServlet?action=dashboard&error=Server+error");
        }
    }

    private void showDashboard(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        int userId = SessionUtil.getUserId(request);

        // Statistics
        int totalDonors = userDAO.countByRole("donor");
        int totalRecipients = userDAO.countByRole("recipient");
        int pendingUsers = userDAO.countByRoleAndStatus("donor", "pending")
                + userDAO.countByRoleAndStatus("recipient", "pending");
        int totalRequests = requestDAO.countAll();
        int pendingRequests = requestDAO.countByStatus("pending");
        int approvedRequests = requestDAO.countByStatus("approved");
        int availableDonors = donorDAO.countAvailable();

        // Recent users and requests
        List<User> allUsers = userDAO.findAll();
        List<BloodRequest> allRequests = requestDAO.findAll();
        List<Notification> notifications = notifDAO.findByUserId(userId);
        int unreadCount = notifDAO.countUnread(userId);

        request.setAttribute("totalDonors", totalDonors);
        request.setAttribute("totalRecipients", totalRecipients);
        request.setAttribute("pendingUsers", pendingUsers);
        request.setAttribute("totalRequests", totalRequests);
        request.setAttribute("pendingRequests", pendingRequests);
        request.setAttribute("approvedRequests", approvedRequests);
        request.setAttribute("availableDonors", availableDonors);
        request.setAttribute("allUsers", allUsers);
        request.setAttribute("allRequests", allRequests);
        request.setAttribute("notifications", notifications);
        request.setAttribute("unreadCount", unreadCount);

        request.getRequestDispatcher("admin-dashboard.jsp").forward(request, response);
    }

    private void showUsers(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        showDashboard(request, response);
    }

    private void showRequests(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        showDashboard(request, response);
    }

    private void changeUserStatus(HttpServletRequest request, HttpServletResponse response,
                                   String status) throws Exception {
        String userIdStr = request.getParameter("userId");
        if (userIdStr != null) {
            int targetUserId = Integer.parseInt(userIdStr);
            userDAO.updateStatus(targetUserId, status);

            // Notify the user
            String msg = "active".equals(status)
                    ? "Your account has been approved! You can now log in."
                    : "Your account registration has been rejected.";
            notifDAO.createNotification(targetUserId, msg,
                    "active".equals(status) ? "success" : "error");
        }
        response.sendRedirect("AdminServlet?action=dashboard&message=User+" + status);
    }

    private void deleteUser(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String userIdStr = request.getParameter("userId");
        if (userIdStr != null) {
            int targetUserId = Integer.parseInt(userIdStr);
            userDAO.deleteUser(targetUserId);
        }
        response.sendRedirect("AdminServlet?action=dashboard&message=User+deleted");
    }

    private void updateRequestStatus(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String requestIdStr = request.getParameter("requestId");
        String status = request.getParameter("status");

        if (requestIdStr != null && status != null) {
            int requestId = Integer.parseInt(requestIdStr);
            requestDAO.updateStatus(requestId, status);
        }
        response.sendRedirect("AdminServlet?action=dashboard&message=Request+updated");
    }
}
