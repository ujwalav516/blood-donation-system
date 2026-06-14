<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.blooddonation.model.*, java.util.List" %>
<%
    User user = (User) request.getAttribute("user");
    Donor donor = (Donor) request.getAttribute("donor");
    List<BloodRequest> requests = (List<BloodRequest>) request.getAttribute("requests");
    List<Notification> notifications = (List<Notification>) request.getAttribute("notifications");
    Integer unreadCount = (Integer) request.getAttribute("unreadCount");
    if (user == null) { response.sendRedirect("login.html"); return; }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Donor Dashboard - BloodConnect</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <nav class="navbar">
        <a href="index.html" class="navbar-brand"><span class="logo-icon">🩸</span><span>BloodConnect</span></a>
        <div class="navbar-links">
            <span style="color:rgba(255,255,255,0.7);">Welcome, <strong style="color:white;"><%= user.getName() %></strong></span>
            <a href="LogoutServlet" class="btn-logout">Logout</a>
        </div>
    </nav>

    <div class="dashboard">
        <aside class="sidebar">
            <div class="sidebar-header">
                <h3>🩸 Donor Panel</h3>
                <p><%= user.getEmail() %></p>
            </div>
            <nav class="sidebar-nav">
                <a href="#" class="active" onclick="switchTab('overview')">📊 Overview</a>
                <a href="#" onclick="switchTab('profile')">👤 My Profile</a>
                <a href="#" onclick="switchTab('requests')">📨 Blood Requests
                    <% if (requests != null) { long pending = requests.stream().filter(r -> "pending".equals(r.getStatus())).count();
                        if (pending > 0) { %><span class="notif-badge"><%= pending %></span><% } } %>
                </a>
                <a href="#" onclick="switchTab('notifications')">🔔 Notifications
                    <% if (unreadCount != null && unreadCount > 0) { %><span class="notif-badge"><%= unreadCount %></span><% } %>
                </a>
            </nav>
        </aside>

        <main class="main-content">
            <!-- Overview Tab -->
            <div id="tab-overview" class="tab-content active">
                <h2>Dashboard Overview</h2>
                <div class="stats-grid">
                    <div class="stat-card">
                        <div class="stat-icon red">🩸</div>
                        <div class="stat-info">
                            <h3><%= donor != null ? donor.getBloodGroup() : "N/A" %></h3>
                            <p>Blood Group</p>
                        </div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-icon green">✅</div>
                        <div class="stat-info">
                            <h3><%= donor != null ? donor.getAvailability().replace("_", " ") : "N/A" %></h3>
                            <p>Status</p>
                        </div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-icon blue">💉</div>
                        <div class="stat-info">
                            <h3><%= donor != null ? donor.getTotalDonations() : 0 %></h3>
                            <p>Total Donations</p>
                        </div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-icon yellow">📨</div>
                        <div class="stat-info">
                            <h3><%= requests != null ? requests.size() : 0 %></h3>
                            <p>Total Requests</p>
                        </div>
                    </div>
                </div>

                <!-- Toggle Availability -->
                <div class="card" style="margin-bottom:20px;">
                    <div class="card-header"><h3>Availability Status</h3></div>
                    <p style="margin-bottom:16px;">Current: <span class="badge badge-<%= donor != null ? donor.getAvailability() : "" %>"><%= donor != null ? donor.getAvailability().replace("_", " ") : "N/A" %></span></p>
                    <form action="DonorServlet" method="POST" style="display:inline;">
                        <input type="hidden" name="action" value="toggleAvailability">
                        <button type="submit" class="btn btn-sm <%= donor != null && "available".equals(donor.getAvailability()) ? "btn-warning" : "btn-success" %>">
                            <%= donor != null && "available".equals(donor.getAvailability()) ? "Set Unavailable" : "Set Available" %>
                        </button>
                    </form>
                </div>
            </div>

            <!-- Profile Tab -->
            <div id="tab-profile" class="tab-content">
                <h2>My Profile</h2>
                <div class="card">
                    <form action="DonorServlet" method="POST" onsubmit="return validateProfile()">
                        <input type="hidden" name="action" value="updateProfile">
                        <div class="form-row">
                            <div class="form-group">
                                <label for="profileName">Full Name</label>
                                <input type="text" id="profileName" name="name" value="<%= user.getName() %>" required>
                            </div>
                            <div class="form-group">
                                <label for="profilePhone">Phone</label>
                                <input type="tel" id="profilePhone" name="phone" value="<%= user.getPhone() != null ? user.getPhone() : "" %>">
                            </div>
                        </div>
                        <div class="form-row">
                            <div class="form-group">
                                <label>Blood Group</label>
                                <select name="bloodGroup">
                                    <% String[] groups = {"A+","A-","B+","B-","AB+","AB-","O+","O-"};
                                       for (String g : groups) { %>
                                    <option value="<%= g %>" <%= donor != null && g.equals(donor.getBloodGroup()) ? "selected" : "" %>><%= g %></option>
                                    <% } %>
                                </select>
                            </div>
                            <div class="form-group">
                                <label>Location</label>
                                <input type="text" name="location" value="<%= donor != null ? donor.getLocation() : "" %>" required>
                            </div>
                        </div>
                        <div class="form-group">
                            <label>Age</label>
                            <input type="number" name="age" value="<%= donor != null ? donor.getAge() : "" %>" min="18" max="65">
                        </div>
                        <button type="submit" class="btn btn-primary">Update Profile</button>
                    </form>
                </div>
            </div>

            <!-- Requests Tab -->
            <div id="tab-requests" class="tab-content">
                <h2>Blood Requests</h2>
                <div class="card">
                    <div class="table-wrapper">
                        <table>
                            <thead><tr><th>ID</th><th>Recipient</th><th>Blood Group</th><th>Units</th><th>Message</th><th>Date</th><th>Status</th><th>Action</th></tr></thead>
                            <tbody>
                            <% if (requests != null && !requests.isEmpty()) {
                                for (BloodRequest br : requests) { %>
                                <tr>
                                    <td>#<%= br.getId() %></td>
                                    <td><%= br.getRecipientName() %></td>
                                    <td><span class="blood-badge" style="padding:3px 8px;font-size:0.75rem;border-radius:20px;background:var(--primary);color:white;"><%= br.getBloodGroup() %></span></td>
                                    <td><%= br.getUnits() %></td>
                                    <td><%= br.getMessage() != null ? br.getMessage() : "-" %></td>
                                    <td><%= br.getRequestDate() != null ? br.getRequestDate().toString().substring(0,10) : "-" %></td>
                                    <td><span class="badge badge-<%= br.getStatus() %>"><%= br.getStatus() %></span></td>
                                    <td>
                                        <% if ("pending".equals(br.getStatus())) { %>
                                        <form action="DonorServlet" method="POST" style="display:inline;">
                                            <input type="hidden" name="action" value="respondRequest">
                                            <input type="hidden" name="requestId" value="<%= br.getId() %>">
                                            <button type="submit" name="status" value="approved" class="btn btn-success btn-sm">Approve</button>
                                            <button type="submit" name="status" value="rejected" class="btn btn-danger btn-sm">Reject</button>
                                        </form>
                                        <% } else { %>-<% } %>
                                    </td>
                                </tr>
                            <% } } else { %>
                                <tr><td colspan="8" style="text-align:center;padding:30px;color:var(--text-light);">No requests yet</td></tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <!-- Notifications Tab -->
            <div id="tab-notifications" class="tab-content">
                <h2>Notifications</h2>
                <div class="card">
                    <div class="notif-list">
                    <% if (notifications != null && !notifications.isEmpty()) {
                        for (Notification n : notifications) { %>
                        <div class="notif-item <%= !n.isRead() ? "unread" : "" %>">
                            <div class="notif-dot" style="background:<%= "success".equals(n.getType()) ? "var(--success)" : "warning".equals(n.getType()) ? "var(--warning)" : "var(--info)" %>;"></div>
                            <div>
                                <div class="notif-text"><%= n.getMessage() %></div>
                                <div class="notif-time"><%= n.getCreatedAt() != null ? n.getCreatedAt().toString().substring(0,16) : "" %></div>
                            </div>
                        </div>
                    <% } } else { %>
                        <p style="padding:20px;text-align:center;color:var(--text-light);">No notifications</p>
                    <% } %>
                    </div>
                </div>
            </div>
        </main>
    </div>
    <script src="js/validation.js"></script>
</body>
</html>
