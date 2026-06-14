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
 * RequestServlet - Handles blood request operations.
 * Actions: create, viewStatus
 */
@WebServlet("/RequestServlet")
public class RequestServlet extends HttpServlet {

    private RequestDAO requestDAO = new RequestDAO();
    private DonorDAO donorDAO = new DonorDAO();
    private RecipientDAO recipientDAO = new RecipientDAO();
    private NotificationDAO notifDAO = new NotificationDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionUtil.isLoggedIn(request)) {
            response.sendRedirect("login.html?error=Please+login+first");
            return;
        }

        String action = request.getParameter("action");

        try {
            switch (action) {
                case "create":
                    createRequest(request, response);
                    break;
                default:
                    response.sendRedirect("RecipientServlet?action=dashboard");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("RecipientServlet?action=dashboard&error=Server+error");
        }
    }

    private void createRequest(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        int userId = SessionUtil.getUserId(request);
        String donorIdStr = request.getParameter("donorId");
        String bloodGroup = request.getParameter("bloodGroup");
        String unitsStr = request.getParameter("units");
        String message = request.getParameter("message");

        if (donorIdStr == null || donorIdStr.isEmpty()) {
            response.sendRedirect("RecipientServlet?action=dashboard&error=Invalid+donor");
            return;
        }

        int donorId = Integer.parseInt(donorIdStr);
        int units = (unitsStr != null && !unitsStr.isEmpty()) ? Integer.parseInt(unitsStr) : 1;

        // Get recipient record
        Recipient recipient = recipientDAO.findByUserId(userId);
        if (recipient == null) {
            response.sendRedirect("RecipientServlet?action=dashboard&error=Recipient+profile+not+found");
            return;
        }

        // Get donor info for notification
        Donor donor = donorDAO.findById(donorId);

        // Create the blood request
        BloodRequest br = new BloodRequest(donorId, recipient.getId(),
                bloodGroup != null ? bloodGroup : recipient.getBloodGroup(),
                units, message != null ? message.trim() : "");

        if (requestDAO.createRequest(br)) {
            // Notify the donor
            if (donor != null) {
                notifDAO.createNotification(donor.getUserId(),
                        "New blood request from " + SessionUtil.getUserName(request) +
                        " (" + bloodGroup + ", " + units + " unit(s))", "warning");
            }
            response.sendRedirect("RecipientServlet?action=dashboard&message=Request+sent+successfully!");
        } else {
            response.sendRedirect("RecipientServlet?action=dashboard&error=Failed+to+send+request");
        }
    }
}
