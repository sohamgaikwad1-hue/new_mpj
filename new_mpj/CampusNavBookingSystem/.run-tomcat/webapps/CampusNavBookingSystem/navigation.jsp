<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.campus.model.Facility" %>
<%@ page import="com.campus.service.NavigationService" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    List<Facility> facilities = (List<Facility>) request.getAttribute("facilities");
    List<Facility> allFacilities = (List<Facility>) request.getAttribute("allFacilities");
    Map<Integer, String> shortestRoutes = (Map<Integer, String>) request.getAttribute("shortestRoutes");
    Facility sourceFacility = (Facility) request.getAttribute("sourceFacility");
    NavigationService navigationService = (NavigationService) request.getAttribute("navigationService");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Campus Navigation</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
</head>
<body>
<%@ include file="includes/header.jsp" %>
<main class="container">
    <section class="page-heading nav-hero">
        <p class="eyebrow">Campus Navigation Module</p>
        <h1>Find Facilities</h1>
        <p>Search by room name, room type, floor, and run shortest path navigation from a selected source room using Dijkstra's algorithm.</p>
        <div class="type-chip-row">
            <button type="button" data-fill-type="">All</button>
            <button type="button" data-fill-type="Lab">Lab</button>
            <button type="button" data-fill-type="Lecture Hall">Lecture Hall</button>
        </div>
    </section>

    <form class="search-panel" method="get" action="<%= request.getContextPath() %>/navigation">
        <input name="keyword" value="<%= request.getParameter("keyword") == null ? "" : request.getParameter("keyword") %>" placeholder="Facility name">
        <input id="typeInput" name="type" value="<%= request.getParameter("type") == null ? "" : request.getParameter("type") %>" placeholder="Type: Lab or Lecture Hall">
        <input name="building" value="<%= request.getParameter("building") == null ? "" : request.getParameter("building") %>" placeholder="Floor name">
        <input name="floor" value="<%= request.getParameter("floor") == null ? "" : request.getParameter("floor") %>" placeholder="Floor number">
        <select name="sourceRoom">
            <option value="">Source Room (Optional)</option>
            <% if (allFacilities != null) {
                for (Facility option : allFacilities) { %>
                    <option value="<%= option.getFacilityId() %>" <%= (request.getParameter("sourceRoom") != null && request.getParameter("sourceRoom").equals(String.valueOf(option.getFacilityId()))) ? "selected" : "" %> >
                        <%= option.getRoomNo() %> - <%= option.getBuilding() %>
                    </option>
            <%  }
            } %>
        </select>
        <button type="submit">Search</button>
    </form>
    <% if (sourceFacility != null) { %>
        <div class="alert success">Source room selected: <strong><%= sourceFacility.getRoomNo() %></strong> (<%= sourceFacility.getBuilding() %>)</div>
    <% } %>

    <section class="facility-grid">
        <% if (facilities != null && !facilities.isEmpty()) {
            for (Facility facility : facilities) { %>
            <article class="facility-card">
                <div class="facility-card-head">
                    <h2><%= facility.getName() %></h2>
                    <span><%= facility.getType() %></span>
                </div>
                <div class="facility-location"><%= facility.getBuilding() %> / Floor <%= facility.getFloorNo() %> / Room <%= facility.getRoomNo() %></div>
                <p><strong>Building:</strong> <%= facility.getBuilding() %></p>
                <p><strong>Floor:</strong> <%= facility.getFloorNo() %> | <strong>Room:</strong> <%= facility.getRoomNo() %></p>
                <p><strong>Capacity:</strong> <%= facility.getCapacity() %></p>
                <p><strong>Description:</strong> <%= facility.getAmenities() %></p>
                <div class="direction"><%= navigationService.buildDirectionText(facility) %></div>
                <% if (shortestRoutes != null && shortestRoutes.get(facility.getFacilityId()) != null && !shortestRoutes.get(facility.getFacilityId()).isEmpty()) { %>
                    <div class="direction"><strong>Dijkstra Route:</strong> <%= shortestRoutes.get(facility.getFacilityId()) %></div>
                <% } %>
            </article>
        <% }
        } else { %>
            <div class="empty-state">No facilities found. Try another search term.</div>
        <% } %>
    </section>
</main>
<%@ include file="includes/footer.jsp" %>
</body>
</html>
