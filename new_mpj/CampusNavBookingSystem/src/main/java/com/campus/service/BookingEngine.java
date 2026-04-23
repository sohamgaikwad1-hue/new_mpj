package com.campus.service;

import com.campus.dao.BookingDAO;
import com.campus.dao.DBConnection;
import com.campus.dao.FacilityDAO;
import com.campus.model.Booking;
import com.campus.model.BookingStatus;
import com.campus.model.Facility;
import com.campus.model.Role;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class BookingEngine {
    private static final Map<String, Object> LOCKS = new ConcurrentHashMap<>();

    private final BookingDAO bookingDAO = new BookingDAO();
    private final FacilityDAO facilityDAO = new FacilityDAO();
    private final PriorityScheduler priorityScheduler = new PriorityScheduler();

    public BookingResult bookFacility(BookingRequest request) throws SQLException {
        String lockKey = buildLockKey(request.getFacilityId(), request.getBookingDate(), request.getSlotId());
        Object lock = LOCKS.computeIfAbsent(lockKey, key -> new Object());

        // This synchronized block prevents two Java threads in the same Tomcat app from booking the same slot at once.
        synchronized (lock) {
            return bookInsideTransaction(request);
        }
    }

    private BookingResult bookInsideTransaction(BookingRequest request) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Booking existing = bookingDAO.findConfirmedConflict(
                        connection,
                        request.getFacilityId(),
                        request.getBookingDate(),
                        request.getSlotId()
                );
                Facility facility = facilityDAO.findById(request.getFacilityId());
                if (facility == null) {
                    connection.rollback();
                    return new BookingResult(false, "Facility not found.", 0);
                }

                int allowedCapacity = allowedCapacityForRole(request.getRequesterRole(), facility.getCapacity());
                if (request.getCapacityRequested() < 1) {
                    connection.rollback();
                    return new BookingResult(false, "Capacity requested must be at least 1.", 0);
                }
                if (request.getCapacityRequested() > allowedCapacity) {
                    connection.rollback();
                    return new BookingResult(false,
                            request.getRequesterRole() + " users can book up to " + allowedCapacity
                                    + " seats for this room. Requested: " + request.getCapacityRequested() + ".",
                            0);
                }

                int usedCapacity = bookingDAO.getUsedCapacity(connection, request.getFacilityId(), request.getBookingDate(), request.getSlotId());
                if (usedCapacity + request.getCapacityRequested() <= facility.getCapacity()) {
                    int bookingId = insertConfirmedBooking(connection, request, "Capacity available. Booking confirmed.");
                    connection.commit();
                    int remaining = facility.getCapacity() - usedCapacity - request.getCapacityRequested();
                    return new BookingResult(true,
                            "Booking confirmed successfully. Booking ID: " + bookingId + ". Remaining capacity: " + remaining + ".",
                            bookingId);
                }

                if (existing == null) {
                    connection.rollback();
                    return new BookingResult(false, "Not enough room capacity is available for that slot.", 0);
                }

                if (priorityScheduler.newRequestWins(request.getPriority(), existing.getPriority())) {
                    String moveNote = resolveLowerPriorityBooking(connection, existing, request);
                    int bookingId = insertConfirmedBooking(
                            connection,
                            request,
                            "Higher priority booking approved. " + moveNote
                    );
                    connection.commit();
                    return new BookingResult(true,
                            "Higher priority booking confirmed. Existing lower priority booking was handled. Booking ID: " + bookingId,
                            bookingId);
                }

                Booking rejected = buildBooking(request, BookingStatus.REJECTED,
                        "Rejected because existing booking has equal or higher priority: " + existing.getPriority().getDisplayName());
                int rejectedId = bookingDAO.insert(connection, rejected);
                connection.commit();
                return new BookingResult(false,
                        "Conflict found. Request rejected because " + existing.getPriority().getDisplayName()
                                + " has equal or higher priority. Rejected record ID: " + rejectedId,
                        rejectedId);
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private int insertConfirmedBooking(Connection connection, BookingRequest request, String note) throws SQLException {
        Booking booking = buildBooking(request, BookingStatus.CONFIRMED, note);
        return bookingDAO.insert(connection, booking);
    }

    private Booking buildBooking(BookingRequest request, BookingStatus status, String note) {
        Booking booking = new Booking();
        booking.setUserId(request.getUserId());
        booking.setFacilityId(request.getFacilityId());
        booking.setSlotId(request.getSlotId());
        booking.setBookingDate(request.getBookingDate());
        booking.setPurpose(request.getPurpose());
        booking.setPriority(request.getPriority());
        booking.setStatus(status);
        booking.setResolutionNote(note);
        booking.setCapacityRequested(request.getCapacityRequested());
        return booking;
    }

    private int allowedCapacityForRole(Role role, int roomCapacity) {
        if (role == Role.ADMIN || role == Role.FACULTY) {
            return roomCapacity;
        }
        return Math.max(1, roomCapacity / 2);
    }

    private String resolveLowerPriorityBooking(Connection connection, Booking existing, BookingRequest request) throws SQLException {
        Integer nextSlotId = bookingDAO.findNextAvailableSlot(
                connection,
                existing.getFacilityId(),
                existing.getBookingDate(),
                existing.getSlotId()
        );

        if (nextSlotId != null) {
            bookingDAO.moveBooking(connection, existing.getBookingId(), nextSlotId,
                    "Moved because a higher priority " + request.getPriority().getDisplayName() + " booking was received.");
            return "Lower priority booking ID " + existing.getBookingId() + " moved to next available slot.";
        }

        bookingDAO.cancelBooking(connection, existing.getBookingId(),
                "Cancelled because a higher priority " + request.getPriority().getDisplayName()
                        + " booking was received and no next slot was available.");
        return "Lower priority booking ID " + existing.getBookingId() + " cancelled because no later slot was free.";
    }

    private String buildLockKey(int facilityId, LocalDate date, int slotId) {
        return facilityId + "-" + date + "-" + slotId;
    }
}
