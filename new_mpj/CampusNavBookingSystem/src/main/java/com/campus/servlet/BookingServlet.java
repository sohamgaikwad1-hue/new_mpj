package com.campus.servlet;

import com.campus.dao.BookingDAO;
import com.campus.dao.FacilityDAO;
import com.campus.dao.TimeSlotDAO;
import com.campus.model.BookingPriority;
import com.campus.model.User;
import com.campus.service.BookingEngine;
import com.campus.service.BookingRequest;
import com.campus.service.BookingResult;
import com.campus.service.BookingTask;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

public class BookingServlet extends HttpServlet {
    private final FacilityDAO facilityDAO = new FacilityDAO();
    private final TimeSlotDAO timeSlotDAO = new TimeSlotDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final BookingEngine bookingEngine = new BookingEngine();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        loadBookingPage(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        try {
            BookingRequest bookingRequest = new BookingRequest(
                    user.getUserId(),
                    Integer.parseInt(request.getParameter("facilityId")),
                    Integer.parseInt(request.getParameter("slotId")),
                    LocalDate.parse(request.getParameter("bookingDate")),
                    request.getParameter("purpose"),
                    BookingPriority.valueOf(request.getParameter("priorityType")),
                    Integer.parseInt(request.getParameter("capacityRequested")),
                    user.getRole()
            );

            // The Servlet creates a Runnable task to clearly demonstrate Java multithreading.
            BookingTask task = new BookingTask(bookingEngine, bookingRequest);
            Thread bookingThread = new Thread(task, "booking-request-" + user.getUserId());
            bookingThread.start();
            bookingThread.join();

            if (task.getException() != null) {
                throw task.getException();
            }

            BookingResult result = task.getBookingResult();
            request.setAttribute(result.isSuccess() ? "success" : "error", result.getMessage());
            loadBookingPage(request, response);
        } catch (Exception e) {
            throw new ServletException("Booking request failed", e);
        }
    }

    private void loadBookingPage(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            User user = (User) request.getSession().getAttribute("user");
            LocalDate capacityDate = parseDateOrToday(request.getParameter("capacityDate"));
            int capacitySlotId = parseIntOrDefault(request.getParameter("capacitySlotId"), 1);
            request.setAttribute("capacityDate", capacityDate);
            request.setAttribute("capacitySlotId", capacitySlotId);
            request.setAttribute("facilities", facilityDAO.findBookableFacilitiesWithAvailability(capacityDate, capacitySlotId, bookingDAO));
            request.setAttribute("timeSlots", timeSlotDAO.findAll());
            request.setAttribute("bookings", bookingDAO.findByUser(user.getUserId()));
            request.getRequestDispatcher("/booking.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException("Unable to load booking page", e);
        }
    }

    private LocalDate parseDateOrToday(String value) {
        if (value == null || value.isBlank()) {
            return LocalDate.now();
        }
        return LocalDate.parse(value);
    }

    private int parseIntOrDefault(String value, int fallback) {
        try {
            return value == null || value.isBlank() ? fallback : Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
