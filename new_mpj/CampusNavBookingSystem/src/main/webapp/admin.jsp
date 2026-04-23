<%@ page import="java.util.List" %>
<%@ page import="java.time.LocalDate" %>
<%@ page import="com.campus.model.Booking" %>
<%@ page import="com.campus.model.TimeSlot" %>
<%@ page import="com.campus.model.User" %>
<%@ page import="com.campus.model.Role" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    List<Booking> bookings = (List<Booking>) request.getAttribute("bookings");
    List<TimeSlot> timeSlots = (List<TimeSlot>) request.getAttribute("timeSlots");
    List<User> users = (List<User>) request.getAttribute("users");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Admin | All Bookings</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
</head>
<body>
<%@ include file="includes/header.jsp" %>
<main class="container">
    <section class="page-heading admin-hero">
        <p class="eyebrow">Administrator Module</p>
        <h1>All Facility Bookings</h1>
        <p>Admin can review confirmed, rejected, moved, and cancelled booking records.</p>
    </section>

    <% if (request.getAttribute("success") != null) { %>
        <div class="alert success"><%= request.getAttribute("success") %></div>
    <% } %>
    <% if (request.getAttribute("error") != null) { %>
        <div class="alert error"><%= request.getAttribute("error") %></div>
    <% } %>

    <section class="panel user-admin-panel">
        <div class="panel-title">
            <h2>Add User</h2>
            <p>Create login accounts with their email for verification and password reset.</p>
        </div>
        <form class="user-form" method="post" action="<%= request.getContextPath() %>/admin">
            <input name="name" required placeholder="Full name">
            <input name="username" required placeholder="Username">
            <input type="password" name="password" required placeholder="Temporary password">
            <input type="email" name="email" required placeholder="Email address">
            <select name="role" required>
                <option value="<%= Role.STUDENT.name() %>">Student</option>
                <option value="<%= Role.FACULTY.name() %>">Faculty</option>
                <option value="<%= Role.ADMIN.name() %>">Admin</option>
            </select>
            <button type="submit">Add User</button>
        </form>
        <div class="table-wrap user-table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Name</th>
                    <th>Username</th>
                    <th>Email</th>
                    <th>Role</th>
                </tr>
                </thead>
                <tbody>
                <% if (users != null && !users.isEmpty()) {
                    for (User account : users) { %>
                    <tr>
                        <td><%= account.getName() %></td>
                        <td><%= account.getUsername() %></td>
                        <td><%= account.getEmail() %></td>
                        <td><%= account.getRole() %></td>
                    </tr>
                <% }
                } else { %>
                    <tr><td colspan="4">No users available.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </section>

    <section class="panel report-panel">
        <div class="panel-title">
            <h2>Room Reports</h2>
            <p>Generate downloadable PDFs for available or unavailable rooms.</p>
        </div>
        <form class="inline-filter" method="get" action="<%= request.getContextPath() %>/room-report">
            <input type="date" name="date" value="<%= LocalDate.now() %>">
            <select name="slotId">
                <option value="">All slots</option>
                <% if (timeSlots != null) {
                    for (TimeSlot slot : timeSlots) { %>
                        <option value="<%= slot.getSlotId() %>"><%= slot.getSlotName() %></option>
                <%  }
                } %>
            </select>
            <button type="submit" name="type" value="available">Download Available Rooms PDF</button>
            <button type="submit" name="type" value="unavailable">Download Unavailable Rooms PDF</button>
        </form>
    </section>

    <section class="panel">
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>ID</th>
                    <th>User</th>
                    <th>Facility</th>
                    <th>Date</th>
                    <th>Slot</th>
                    <th>Priority</th>
                    <th>Capacity</th>
                    <th>Status</th>
                    <th>Resolution</th>
                </tr>
                </thead>
                <tbody>
                <% if (bookings != null && !bookings.isEmpty()) {
                    for (Booking booking : bookings) { %>
                    <tr>
                        <td><%= booking.getBookingId() %></td>
                        <td><%= booking.getUserName() %></td>
                        <td><%= booking.getFacilityName() %></td>
                        <td><%= booking.getBookingDate() %></td>
                        <td><%= booking.getSlotName() %></td>
                        <td><%= booking.getPriority().getDisplayName() %></td>
                        <td><%= booking.getCapacityRequested() %></td>
                        <td><span class="status <%= booking.getStatus().name().toLowerCase() %>"><%= booking.getStatus() %></span></td>
                        <td><%= booking.getResolutionNote() %></td>
                    </tr>
                <% }
                } else { %>
                    <tr><td colspan="9">No bookings available.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </section>
</main>
<%@ include file="includes/footer.jsp" %>
</body>
</html>
