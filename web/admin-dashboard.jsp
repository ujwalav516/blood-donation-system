<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.blooddonation.model.*, java.util.List" %>
<%
    Integer totalDonors = (Integer) request.getAttribute("totalDonors");
    Integer totalRecipients = (Integer) request.getAttribute("totalRecipients");
    Integer pendingUsers = (Integer) request.getAttribute("pendingUsers");
    Integer totalRequests = (Integer) request.getAttribute("totalRequests");
    Integer pendingRequests = (Integer) request.getAttribute("pendingRequests");
    Integer approvedRequests = (Integer) request.getAttribute("approvedRequests");
    Integer availableDonors = (Integer) request.getAttribute("availableDonors");
    List<User> allUsers = (List<User>) request.getAttribute("allUsers");
    List<BloodRequest> allRequests = (List<BloodRequest>) request.getAttribute("allRequests");
    List<Notification> notifications = (List<Notification>) request.getAttribute("notifications");
    Integer unreadCount = (Integer) request.getAttribute("unreadCount");
    String userName = (String) session.getAttribute("userName");
    if (userName == null) { response.sendRedirect("login.html"); return; }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - BloodConnect</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <nav class="navbar">
        <a href="index.html" class="navbar-brand"><span class="logo-icon">🩸</span><span>BloodConnect</span></a>
        <div class="navbar-links">
            <span style="color:rgba(255,255,255,0.7);">Admin: <strong style="color:white;"><%= userName %></strong></span>
            <a href="LogoutServlet" class="btn-logout">Logout</a>
        </div>
    </nav>

    <div class="dashboard">
        <aside class="sidebar">
            <div class="sidebar-header">
                <h3>⚙️ Admin Panel</h3>
                <p>System Management</p>
            </div>
            <nav class="sidebar-nav">
                <a href="#" class="active" onclick="switchTab('overview')">📊 Dashboard</a>
                <a href="#" onclick="switchTab('users')">👥 Manage Users
                    <% if (pendingUsers != null && pendingUsers > 0) { %><span class="notif-badge"><%= pendingUsers %></span><% } %>
                </a>
                <a href="#" onclick="switchTab('requests')">📋 Manage Requests</a>
                <a href="#" onclick="switchTab('notifications')">🔔 Notifications
                    <% if (unreadCount != null && unreadCount > 0) { %><span class="notif-badge"><%= unreadCount %></span><% } %>
                </a>
            </nav>
        </aside>

        <main class="main-content">
            <!-- Overview Tab -->
            <div id="tab-overview" class="tab-content active">
                <h2>System Overview</h2>
                <div class="stats-grid">
                    <div class="stat-card">
                        <div class="stat-icon red">🩸</div>
                        <div class="stat-info">
                            <h3><%= totalDonors != null ? totalDonors : 0 %></h3>
                            <p>Total Donors</p>
                        </div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-icon blue">🏥</div>
                        <div class="stat-info">
                            <h3><%= totalRecipients != null ? totalRecipients : 0 %></h3>
                            <p>Total Recipients</p>
                        </div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-icon green">✅</div>
                        <div class="stat-info">
                            <h3><%= availableDonors != null ? availableDonors : 0 %></h3>
                            <p>Available Donors</p>
                        </div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-icon yellow">📨</div>
                        <div class="stat-info">
                            <h3><%= totalRequests != null ? totalRequests : 0 %></h3>
                            <p>Total Requests</p>
                        </div>
                    </div>
                </div>
                <div class="stats-grid" style="grid-template-columns:repeat(auto-fit,minmax(200px,1fr));">
                    <div class="stat-card">
                        <div class="stat-icon yellow">⏳</div>
                        <div class="stat-info">
                            <h3><%= pendingUsers != null ? pendingUsers : 0 %></h3>
                            <p>Pending Approvals</p>
                        </div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-icon blue">📋</div>
                        <div class="stat-info">
                            <h3><%= pendingRequests != null ? pendingRequests : 0 %></h3>
                            <p>Pending Requests</p>
                        </div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-icon green">✔️</div>
                        <div class="stat-info">
                            <h3><%= approvedRequests != null ? approvedRequests : 0 %></h3>
                            <p>Approved Requests</p>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Users Tab -->
            <div id="tab-users" class="tab-content">
                <h2>Manage Users</h2>
                <div class="card">
                    <div class="table-wrapper">
                        <table>
                            <thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th>Joined</th><th>Actions</th></tr></thead>
                            <tbody>
                            <% if (allUsers != null) { for (User u : allUsers) {
                                if ("admin".equals(u.getRole())) continue; %>
                                <tr>
                                    <td>#<%= u.getId() %></td>
                                    <td><strong><%= u.getName() %></strong></td>
                                    <td><%= u.getEmail() %></td>
                                    <td><span class="badge" style="background:#eff6ff;color:#1e40af;"><%= u.getRole() %></span></td>
                                    <td><span class="badge badge-<%= u.getStatus() %>"><%= u.getStatus() %></span></td>
                                    <td><%= u.getCreatedAt() != null ? u.getCreatedAt().toString().substring(0,10) : "-" %></td>
                                    <td style="display:flex;gap:4px;flex-wrap:wrap;">
                                        <% if ("pending".equals(u.getStatus())) { %>
                                        <form action="AdminServlet" method="POST" style="display:inline;">
                                            <input type="hidden" name="action" value="approveUser">
                                            <input type="hidden" name="userId" value="<%= u.getId() %>">
                                            <button type="submit" class="btn btn-success btn-sm">Approve</button>
                                        </form>
                                        <form action="AdminServlet" method="POST" style="display:inline;">
                                            <input type="hidden" name="action" value="rejectUser">
                                            <input type="hidden" name="userId" value="<%= u.getId() %>">
                                            <button type="submit" class="btn btn-warning btn-sm">Reject</button>
                                        </form>
                                        <% } %>
                                        <form action="AdminServlet" method="POST" style="display:inline;" onsubmit="return confirm('Delete this user?');">
                                            <input type="hidden" name="action" value="deleteUser">
                                            <input type="hidden" name="userId" value="<%= u.getId() %>">
                                            <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                        </form>
                                    </td>
                                </tr>
                            <% } } %>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <!-- Requests Tab -->
            <div id="tab-requests" class="tab-content">
                <h2>All Blood Requests</h2>
                <div class="card">
                    <div class="table-wrapper">
                        <table>
                            <thead><tr><th>ID</th><th>Donor</th><th>Recipient</th><th>Blood</th><th>Units</th><th>Date</th><th>Status</th></tr></thead>
                            <tbody>
                            <% if (allRequests != null && !allRequests.isEmpty()) {
                                for (BloodRequest br : allRequests) { %>
                                <tr>
                                    <td>#<%= br.getId() %></td>
                                    <td><%= br.getDonorName() %></td>
                                    <td><%= br.getRecipientName() %></td>
                                    <td><span class="blood-badge" style="padding:3px 8px;font-size:0.75rem;border-radius:20px;background:var(--primary);color:white;"><%= br.getBloodGroup() %></span></td>
                                    <td><%= br.getUnits() %></td>
                                    <td><%= br.getRequestDate() != null ? br.getRequestDate().toString().substring(0,10) : "-" %></td>
                                    <td><span class="badge badge-<%= br.getStatus() %>"><%= br.getStatus() %></span></td>
                                </tr>
                            <% } } else { %>
                                <tr><td colspan="7" style="text-align:center;padding:30px;color:var(--text-light);">No requests found</td></tr>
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
                            <div class="notif-dot"></div>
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
