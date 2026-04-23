<%@ page import="java.util.List" %>
<%@ page import="java.time.LocalDate" %>
<%@ page import="com.campus.model.Booking" %>
<%@ page import="com.campus.model.TimeSlot" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    List<Booking> bookings = (List<Booking>) request.getAttribute("bookings");
    List<TimeSlot> timeSlots = (List<TimeSlot>) request.getAttribute("timeSlots");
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
