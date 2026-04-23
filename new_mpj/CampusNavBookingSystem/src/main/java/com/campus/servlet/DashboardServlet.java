package com.campus.servlet;

import com.campus.dao.BookingDAO;
import com.campus.dao.FacilityDAO;
import com.campus.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class DashboardServlet extends HttpServlet {
    private final FacilityDAO facilityDAO = new FacilityDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            User user = (User) request.getSession().getAttribute("user");
            request.setAttribute("facilities", facilityDAO.search("", "", "", ""));
            request.setAttribute("bookings", user.canManageFacilities() ? bookingDAO.findAll() : bookingDAO.findByUser(user.getUserId()));
            request.getRequestDispatcher("/dashboard.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException("Unable to load dashboard", e);
        }
    }
}
