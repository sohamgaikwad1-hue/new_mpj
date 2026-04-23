<%@ page import="java.util.List" %>
<%@ page import="com.campus.model.User" %>
<%@ page import="com.campus.model.Facility" %>
<%@ page import="com.campus.model.Booking" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    User user = (User) session.getAttribute("user");
    List<Facility> facilities = (List<Facility>) request.getAttribute("facilities");
    List<Booking> bookings = (List<Booking>) request.getAttribute("bookings");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Dashboard | Intelligent Campus</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
</head>
<body>
<%@ include file="includes/header.jsp" %>
<main class="container">
    <section class="page-hero compact dashboard-hero">
        <div>
            <p class="eyebrow"><%= user.getRole() %> ACCESS</p>
            <h1><%= user.getDashboardTitle() %></h1>
            <p>Welcome, <%= user.getName() %>. Use the system to locate campus resources and create conflict-safe bookings.</p>
        </div>
        <div class="hero-orbit">
            <span>JSP</span>
            <span>JDBC</span>
            <span>Threads</span>
        </div>
    </section>

    <section class="stats-grid">
        <article class="stat-card stat-blue">
            <div class="stat-icon">F</div>
            <span><%= facilities == null ? 0 : facilities.size() %></span>
            <p>Total Facilities</p>
        </article>
        <article class="stat-card stat-green">
            <div class="stat-icon">B</div>
            <span><%= bookings == null ? 0 : bookings.size() %></span>
            <p><%= user.canManageFacilities() ? "All Bookings" : "My Bookings" %></p>
        </article>
        <article class="stat-card stat-gold">
            <div class="stat-icon">P</div>
            <span>4</span>
            <p>Priority Levels</p>
        </article>
    </section>

    <section class="content-grid">
        <div class="panel">
            <div class="panel-title">
                <h2>Quick Actions</h2>
                <p>Jump into the main workflows for your role.</p>
            </div>
            <div class="action-grid">
                <a href="<%= request.getContextPath() %>/navigation">Search Facilities</a>
                <a href="<%= request.getContextPath() %>/booking">Create Booking</a>
                <% if (user.canManageFacilities()) { %>
                    <a href="<%= request.getContextPath() %>/admin">View All Bookings</a>
                <% } %>
            </div>
        </div>
        <div class="panel">
            <div class="panel-title">
                <h2>Priority Rule</h2>
            </div>
            <ol class="priority-list">
                <li>Examination</li>
                <li>Faculty Lecture</li>
                <li>Club Activity</li>
                <li>Student Practice</li>
            </ol>
        </div>
    </section>
</main>
<%@ include file="includes/footer.jsp" %>
</body>
</html>
