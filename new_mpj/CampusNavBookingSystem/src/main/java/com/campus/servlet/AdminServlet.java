package com.campus.servlet;

import com.campus.dao.BookingDAO;
import com.campus.dao.TimeSlotDAO;
import com.campus.model.Role;
import com.campus.model.User;
import com.campus.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class AdminServlet extends HttpServlet {
    private final BookingDAO bookingDAO = new BookingDAO();
    private final TimeSlotDAO timeSlotDAO = new TimeSlotDAO();
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user.getRole() != Role.ADMIN) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Only admin can view this page.");
            return;
        }
        try {
            request.setAttribute("bookings", bookingDAO.findAll());
            request.setAttribute("timeSlots", timeSlotDAO.findAll());
            request.setAttribute("users", authService.findAllUsers());
            request.getRequestDispatcher("/admin.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException("Unable to load admin page", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user.getRole() != Role.ADMIN) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Only admin can add users.");
            return;
        }

        try {
            boolean added = authService.addUser(
                    request.getParameter("name"),
                    request.getParameter("username"),
                    request.getParameter("password"),
                    request.getParameter("email"),
                    Role.valueOf(request.getParameter("role"))
            );
            request.setAttribute(added ? "success" : "error", added ? "User added successfully." : "All user fields are required.");
            doGet(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "Unable to add user. Check that username and email are unique.");
            doGet(request, response);
        }
    }
}
