<%@ page import="java.time.LocalDate" %>
<%@ page import="java.util.List" %>
<%@ page import="com.campus.model.Facility" %>
<%@ page import="com.campus.model.TimeSlot" %>
<%@ page import="com.campus.model.Booking" %>
<%@ page import="com.campus.model.BookingPriority" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    List<Facility> facilities = (List<Facility>) request.getAttribute("facilities");
    List<TimeSlot> timeSlots = (List<TimeSlot>) request.getAttribute("timeSlots");
    List<Booking> bookings = (List<Booking>) request.getAttribute("bookings");
    LocalDate capacityDate = (LocalDate) request.getAttribute("capacityDate");
    Integer capacitySlotId = (Integer) request.getAttribute("capacitySlotId");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Facility Booking</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
</head>
<body>
<%@ include file="includes/header.jsp" %>
<main class="container">
    <section class="page-heading booking-hero">
        <p class="eyebrow">Facility Booking Module</p>
        <h1>Book a Facility</h1>
        <p>The booking engine checks availability, applies priority rules, and prevents race conditions.</p>
        <div class="priority-strip dark">
            <span>Examination</span>
            <span>Faculty Lecture</span>
            <span>Club Activity</span>
            <span>Student Practice</span>
        </div>
    </section>

    <% if (request.getAttribute("success") != null) { %>
        <div class="alert success"><%= request.getAttribute("success") %></div>
    <% } %>
    <% if (request.getAttribute("error") != null) { %>
        <div class="alert error"><%= request.getAttribute("error") %></div>
    <% } %>

    <section class="content-grid">
        <form class="panel booking-form premium-form" method="post" action="<%= request.getContextPath() %>/booking">
            <div class="panel-title">
                <h2>Booking Details</h2>
                <p>Choose facility, slot, and priority purpose.</p>
            </div>
            <label>Facility</label>
            <select name="facilityId" required>
                <% for (Facility facility : facilities) { %>
                    <option value="<%= facility.getFacilityId() %>"><%= facility.getName() %> - <%= facility.getBuilding() %> <%= facility.getRoomNo() %> | Capacity <%= facility.getCapacity() %> | Available <%= facility.getAvailableCapacity() %></option>
                <% } %>
            </select>

            <label>Date</label>
            <input type="date" name="bookingDate" min="<%= LocalDate.now() %>" value="<%= LocalDate.now() %>" required>

            <label>Time Slot</label>
            <select name="slotId" required>
                <% for (TimeSlot slot : timeSlots) { %>
                    <option value="<%= slot.getSlotId() %>"><%= slot.getSlotName() %></option>
                <% } %>
            </select>

            <label>Purpose Priority</label>
            <select name="priorityType" required>
                <option value="<%= BookingPriority.EXAMINATION.name() %>">Examination</option>
                <option value="<%= BookingPriority.FACULTY_LECTURE.name() %>">Faculty Lecture</option>
                <option value="<%= BookingPriority.CLUB_ACTIVITY.name() %>">Club Activity</option>
                <option value="<%= BookingPriority.STUDENT_PRACTICE.name() %>">Student Practice</option>
            </select>

            <label>Purpose</label>
            <textarea name="purpose" rows="4" required placeholder="Example: Java practical exam or faculty lecture"></textarea>
            <label>Capacity Needed</label>
            <input type="number" name="capacityRequested" min="1" required placeholder="Number of seats needed">
            <button type="submit">Confirm Smart Booking</button>
        </form>

        <div class="panel history-panel">
            <div class="panel-title">
                <h2>My Booking History</h2>
                <p>Track confirmations, conflicts, moves, and rejections.</p>
            </div>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>Facility</th>
                        <th>Date</th>
                        <th>Slot</th>
                        <th>Priority</th>
                        <th>Capacity</th>
                        <th>Status</th>
                    </tr>
                    </thead>
                    <tbody>
                    <% if (bookings != null && !bookings.isEmpty()) {
                        for (Booking booking : bookings) { %>
                            <tr>
                                <td><%= booking.getBookingId() %></td>
                                <td><%= booking.getFacilityName() %></td>
                                <td><%= booking.getBookingDate() %></td>
                                <td><%= booking.getSlotName() %></td>
                                <td><%= booking.getPriority().getDisplayName() %></td>
                                <td><%= booking.getCapacityRequested() %></td>
                                <td><span class="status <%= booking.getStatus().name().toLowerCase() %>"><%= booking.getStatus() %></span></td>
                            </tr>
                    <% }
                    } else { %>
                        <tr><td colspan="7">No booking history yet.</td></tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </section>

    <section class="panel capacity-panel">
        <div class="panel-title">
            <h2>Updated Capacity</h2>
            <p>Availability below is calculated for the selected date and slot.</p>
        </div>
        <form class="inline-filter" method="get" action="<%= request.getContextPath() %>/booking">
            <input type="date" name="capacityDate" value="<%= capacityDate == null ? LocalDate.now() : capacityDate %>">
            <select name="capacitySlotId">
                <% for (TimeSlot slot : timeSlots) { %>
                    <option value="<%= slot.getSlotId() %>" <%= capacitySlotId != null && capacitySlotId == slot.getSlotId() ? "selected" : "" %>><%= slot.getSlotName() %></option>
                <% } %>
            </select>
            <button type="submit">Refresh Capacity</button>
        </form>
        <div class="capacity-grid">
            <% for (Facility facility : facilities) { %>
                <div class="capacity-tile">
                    <strong><%= facility.getName() %></strong>
                    <span><%= facility.getAvailableCapacity() %> / <%= facility.getCapacity() %> available</span>
                </div>
            <% } %>
        </div>
    </section>
</main>
<%@ include file="includes/footer.jsp" %>
</body>
</html>
