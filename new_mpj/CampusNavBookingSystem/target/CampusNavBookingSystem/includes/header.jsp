<%@ page import="com.campus.model.User" %>
<%
    User loggedInUser = (User) session.getAttribute("user");
%>
<header class="topbar">
    <div class="topbar-glow"></div>
    <div>
        <a class="brand" href="<%= request.getContextPath() %>/dashboard">
            <span class="brand-mark">IC</span>
            <span>
                <strong>Intelligent Campus</strong>
            </span>
        </a>
    </div>
    <nav class="nav">
        <a href="<%= request.getContextPath() %>/dashboard"><span>Dashboard</span></a>
        <a href="<%= request.getContextPath() %>/navigation"><span>Navigation</span></a>
        <a href="<%= request.getContextPath() %>/booking"><span>Booking</span></a>
        <% if (loggedInUser != null && loggedInUser.canManageFacilities()) { %>
            <a href="<%= request.getContextPath() %>/admin"><span>Admin</span></a>
        <% } %>
        <a class="logout" href="<%= request.getContextPath() %>/logout"><span>Logout</span></a>
    </nav>
</header>
