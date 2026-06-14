<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.blooddonation.model.*, java.util.List" %>
<%
    User user = (User) request.getAttribute("user");
    Recipient recipient = (Recipient) request.getAttribute("recipient");
    List<Donor> searchResults = (List<Donor>) request.getAttribute("searchResults");
    List<BloodRequest> myRequests = (List<BloodRequest>) request.getAttribute("myRequests");
    List<Notification> notifications = (List<Notification>) request.getAttribute("notifications");
    Integer unreadCount = (Integer) request.getAttribute("unreadCount");
    String searchBG = (String) request.getAttribute("searchBloodGroup");
    String searchLoc = (String) request.getAttribute("searchLocation");
    if (user == null) { response.sendRedirect("login.html"); return; }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Recipient Dashboard - BloodConnect</title>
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
                <h3>🏥 Recipient Panel</h3>
                <p><%= user.getEmail() %></p>
            </div>
            <nav class="sidebar-nav">
                <a href="#" class="active" onclick="switchTab('search')">🔍 Find Donors</a>
                <a href="#" onclick="switchTab('myrequests')">📋 My Requests
                    <% if (myRequests != null && !myRequests.isEmpty()) { %><span class="notif-badge"><%= myRequests.size() %></span><% } %>
                </a>
                <a href="#" onclick="switchTab('profile')">👤 My Profile</a>
                <a href="#" onclick="switchTab('notifications')">🔔 Notifications
                    <% if (unreadCount != null && unreadCount > 0) { %><span class="notif-badge"><%= unreadCount %></span><% } %>
                </a>
            </nav>
        </aside>

        <main class="main-content">
            <!-- Search Tab -->
            <div id="tab-search" class="tab-content active">
                <h2>Find Blood Donors</h2>
                <div class="card" style="margin-bottom:24px;">
                    <form action="RecipientServlet" method="GET" class="search-bar">
                        <input type="hidden" name="action" value="search">
                        <div class="form-group">
                            <label>Blood Group</label>
                            <select name="bloodGroup">
                                <option value="">All Groups</option>
                                <% String[] groups = {"A+","A-","B+","B-","AB+","AB-","O+","O-"};
                                   for (String g : groups) { %>
                                <option value="<%= g %>" <%= g.equals(searchBG) ? "selected" : "" %>><%= g %></option>
                                <% } %>
                            </select>
                        </div>
                        <div class="form-group">
                            <label>Location</label>
                            <input type="text" name="location" placeholder="Enter city..." value="<%= searchLoc != null ? searchLoc : "" %>">
                        </div>
                        <button type="submit" class="btn btn-primary" style="height:fit-content;">🔍 Search</button>
                    </form>
                </div>

                <% if (searchResults != null) { %>
                <p style="margin-bottom:16px;color:var(--text-light);font-weight:500;"><%= searchResults.size() %> donor(s) found</p>
                <div class="donor-grid">
                    <% for (Donor d : searchResults) { %>
                    <div class="donor-card">
                        <div class="donor-header">
                            <span class="donor-name"><%= d.getName() %></span>
                            <span class="blood-badge"><%= d.getBloodGroup() %></span>
                        </div>
                        <div class="donor-info">
                            <span>📍 <%= d.getLocation() %></span>
                            <span>💉 <%= d.getTotalDonations() %> donations</span>
                            <span>✅ <%= d.getAvailability().replace("_"," ") %></span>
                        </div>
                        <button class="btn btn-primary btn-sm" style="width:100%;justify-content:center;"
                                onclick="openRequestModal(<%= d.getId() %>, '<%= d.getBloodGroup() %>', '<%= d.getName() %>')">
                            📨 Request Blood
                        </button>
                    </div>
                    <% } %>
                </div>
                <% if (searchResults.isEmpty()) { %>
                <div class="card" style="text-align:center;padding:40px;color:var(--text-light);">
                    <p style="font-size:2rem;margin-bottom:12px;">🔍</p>
                    <p>No donors found matching your criteria. Try different filters.</p>
                </div>
                <% } %>
                <% } else { %>
                <div class="card" style="text-align:center;padding:40px;color:var(--text-light);">
                    <p style="font-size:2rem;margin-bottom:12px;">🔍</p>
                    <p>Use the search filters above to find blood donors near you.</p>
                </div>
                <% } %>
            </div>

            <!-- My Requests Tab -->
            <div id="tab-myrequests" class="tab-content">
                <h2>My Blood Requests</h2>
                <div class="card">
                    <div class="table-wrapper">
                        <table>
                            <thead><tr><th>ID</th><th>Donor</th><th>Blood Group</th><th>Units</th><th>Date</th><th>Status</th></tr></thead>
                            <tbody>
                            <% if (myRequests != null && !myRequests.isEmpty()) {
                                for (BloodRequest br : myRequests) { %>
                                <tr>
                                    <td>#<%= br.getId() %></td>
                                    <td><%= br.getDonorName() %></td>
                                    <td><span class="blood-badge" style="padding:3px 8px;font-size:0.75rem;border-radius:20px;background:var(--primary);color:white;"><%= br.getBloodGroup() %></span></td>
                                    <td><%= br.getUnits() %></td>
                                    <td><%= br.getRequestDate() != null ? br.getRequestDate().toString().substring(0,10) : "-" %></td>
                                    <td><span class="badge badge-<%= br.getStatus() %>"><%= br.getStatus() %></span></td>
                                </tr>
                            <% } } else { %>
                                <tr><td colspan="6" style="text-align:center;padding:30px;color:var(--text-light);">No requests yet</td></tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <!-- Profile Tab -->
            <div id="tab-profile" class="tab-content">
                <h2>My Profile</h2>
                <div class="card">
                    <form action="RecipientServlet" method="POST">
                        <input type="hidden" name="action" value="updateProfile">
                        <div class="form-row">
                            <div class="form-group">
                                <label>Full Name</label>
                                <input type="text" name="name" value="<%= user.getName() %>" required>
                            </div>
                            <div class="form-group">
                                <label>Phone</label>
                                <input type="tel" name="phone" value="<%= user.getPhone() != null ? user.getPhone() : "" %>">
                            </div>
                        </div>
                        <div class="form-row">
                            <div class="form-group">
                                <label>Blood Group</label>
                                <select name="bloodGroup">
                                    <% for (String g : groups) { %>
                                    <option value="<%= g %>" <%= recipient != null && g.equals(recipient.getBloodGroup()) ? "selected" : "" %>><%= g %></option>
                                    <% } %>
                                </select>
                            </div>
                            <div class="form-group">
                                <label>Location</label>
                                <input type="text" name="location" value="<%= recipient != null ? recipient.getLocation() : "" %>" required>
                            </div>
                        </div>
                        <div class="form-group">
                            <label>Hospital</label>
                            <input type="text" name="hospital" value="<%= recipient != null && recipient.getHospital() != null ? recipient.getHospital() : "" %>">
                        </div>
                        <button type="submit" class="btn btn-primary">Update Profile</button>
                    </form>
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

    <!-- Request Blood Modal -->
    <div class="modal-overlay" id="requestModal">
        <div class="modal">
            <h3>📨 Request Blood</h3>
            <form action="RequestServlet" method="POST" onsubmit="return validateRequest()">
                <input type="hidden" name="action" value="create">
                <input type="hidden" name="donorId" id="modalDonorId">
                <input type="hidden" name="bloodGroup" id="modalBloodGroup">
                <p style="margin-bottom:16px;">Requesting from: <strong id="modalDonorName"></strong></p>
                <div class="form-group">
                    <label for="units">Units Required</label>
                    <input type="number" id="units" name="units" value="1" min="1" max="10" required>
                </div>
                <div class="form-group">
                    <label>Message (optional)</label>
                    <textarea name="message" rows="3" placeholder="Add a message to the donor..."></textarea>
                </div>
                <div style="display:flex;gap:12px;">
                    <button type="submit" class="btn btn-primary">Send Request</button>
                    <button type="button" class="btn btn-outline" onclick="closeModal('requestModal')">Cancel</button>
                </div>
            </form>
        </div>
    </div>

    <script src="js/validation.js"></script>
    <script>
        function openRequestModal(donorId, bloodGroup, donorName) {
            document.getElementById('modalDonorId').value = donorId;
            document.getElementById('modalBloodGroup').value = bloodGroup;
            document.getElementById('modalDonorName').textContent = donorName + ' (' + bloodGroup + ')';
            openModal('requestModal');
        }
    </script>
</body>
</html>
