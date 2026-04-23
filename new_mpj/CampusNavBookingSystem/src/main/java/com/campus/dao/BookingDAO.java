package com.campus.dao;

import com.campus.model.Booking;
import com.campus.model.BookingPriority;
import com.campus.model.BookingStatus;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookingDAO {
    private final TimeSlotDAO timeSlotDAO = new TimeSlotDAO();

    public Booking findConfirmedConflict(Connection connection, int facilityId, LocalDate date, int slotId) throws SQLException {
        ensureCapacityColumn(connection);
        String sql = "SELECT b.*, r.room_name AS facility_name, f.floor_name AS building_name " +
                "FROM bookings b " +
                "JOIN rooms r ON b.room_id = r.room_id " +
                "JOIN floors f ON r.floor_id = f.floor_id " +
                "WHERE b.room_id = ? AND b.date = ? AND b.time_slot = ? " +
                "ORDER BY b.priority ASC LIMIT 1 FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, facilityId);
            statement.setDate(2, Date.valueOf(date));
            statement.setString(3, slotLabel(slotId));
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapBooking(rs);
                }
            }
        }
        return null;
    }

    public int insert(Connection connection, Booking booking) throws SQLException {
        ensureCapacityColumn(connection);
        String sql = "INSERT INTO bookings (room_id, purpose, date, time_slot, priority, capacity_requested) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, booking.getFacilityId());
            statement.setString(2, trimPurpose(booking.getPurpose()));
            statement.setDate(3, Date.valueOf(booking.getBookingDate()));
            statement.setString(4, slotLabel(booking.getSlotId()));
            statement.setInt(5, toPriorityValue(booking.getPriority()));
            statement.setInt(6, booking.getCapacityRequested());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    public Integer findNextAvailableSlot(Connection connection, int facilityId, LocalDate date, int currentSlotId) throws SQLException {
        ensureCapacityColumn(connection);
        List<String> labels = orderedSlotLabels();
        int currentIndex = Math.max(0, labels.indexOf(slotLabel(currentSlotId)));
        for (int i = currentIndex + 1; i < labels.size(); i++) {
            if (!isSlotBooked(connection, facilityId, date, labels.get(i))) {
                return i + 1;
            }
        }
        return null;
    }

    public void moveBooking(Connection connection, int bookingId, int newSlotId, String note) throws SQLException {
        ensureCapacityColumn(connection);
        String sql = "UPDATE bookings SET time_slot = ? WHERE booking_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, slotLabel(newSlotId));
            statement.setInt(2, bookingId);
            statement.executeUpdate();
        }
    }

    public void cancelBooking(Connection connection, int bookingId, String note) throws SQLException {
        ensureCapacityColumn(connection);
        String sql = "DELETE FROM bookings WHERE booking_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            statement.executeUpdate();
        }
    }

    public List<Booking> findByUser(int userId) throws SQLException {
        // campusbooking schema has no user reference in bookings. Return all for display compatibility.
        return findAll();
    }

    public List<Booking> findAll() throws SQLException {
        String sql = "SELECT b.*, r.room_name AS facility_name, f.floor_name AS building_name " +
                "FROM bookings b " +
                "JOIN rooms r ON b.room_id = r.room_id " +
                "JOIN floors f ON r.floor_id = f.floor_id " +
                "ORDER BY b.date DESC, b.booking_id DESC";
        List<Booking> bookings = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection()) {
            ensureCapacityColumn(connection);
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapBooking(rs));
                }
            }
        }
        return bookings;
    }

    public int getUsedCapacity(Connection connection, int facilityId, LocalDate date, int slotId) throws SQLException {
        ensureCapacityColumn(connection);
        String sql = "SELECT COALESCE(SUM(capacity_requested), 0) AS used_capacity FROM bookings " +
                "WHERE room_id = ? AND date = ? AND time_slot = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, facilityId);
            statement.setDate(2, Date.valueOf(date));
            statement.setString(3, slotLabel(slotId));
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt("used_capacity") : 0;
            }
        }
    }

    public Map<Integer, Integer> findUsedCapacityByFacility(LocalDate date, int slotId) throws SQLException {
        String sql = "SELECT room_id, COALESCE(SUM(capacity_requested), 0) AS used_capacity FROM bookings " +
                "WHERE date = ? AND (? = '' OR time_slot = ?) GROUP BY room_id";
        Map<Integer, Integer> used = new HashMap<>();
        try (Connection connection = DBConnection.getConnection()) {
            ensureCapacityColumn(connection);
            String slotLabel = slotId <= 0 ? "" : slotLabel(slotId);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setDate(1, Date.valueOf(date));
                statement.setString(2, slotLabel);
                statement.setString(3, slotLabel);
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next()) {
                        used.put(rs.getInt("room_id"), rs.getInt("used_capacity"));
                    }
                }
            }
        }
        return used;
    }

    private boolean isSlotBooked(Connection connection, int facilityId, LocalDate date, String timeSlot) throws SQLException {
        ensureCapacityColumn(connection);
        String sql = "SELECT 1 FROM bookings WHERE room_id = ? AND date = ? AND time_slot = ? LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, facilityId);
            statement.setDate(2, Date.valueOf(date));
            statement.setString(3, timeSlot);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Booking mapBooking(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingId(rs.getInt("booking_id"));
        booking.setUserId(0);
        booking.setUserName("Campus User");
        booking.setFacilityId(rs.getInt("room_id"));
        booking.setFacilityName(rs.getString("facility_name"));
        booking.setBookingDate(rs.getDate("date").toLocalDate());
        booking.setSlotName(rs.getString("time_slot"));
        booking.setSlotId(slotIdFromLabel(rs.getString("time_slot")));
        booking.setPriority(priorityFromValue(rs.getInt("priority")));
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setPurpose(rs.getString("purpose"));
        booking.setResolutionNote("Stored in campusdb.bookings");
        booking.setCapacityRequested(rs.getInt("capacity_requested"));
        return booking;
    }

    private String slotLabel(int slotId) {
        return timeSlotDAO.findLabelById(slotId);
    }

    private List<String> orderedSlotLabels() {
        List<String> labels = new ArrayList<>();
        timeSlotDAO.findAll().forEach(slot -> labels.add(slot.getSlotName()));
        return labels;
    }

    private int slotIdFromLabel(String label) {
        List<String> labels = orderedSlotLabels();
        int idx = labels.indexOf(label);
        return idx >= 0 ? idx + 1 : 1;
    }

    private int toPriorityValue(BookingPriority priority) {
        if (priority == BookingPriority.EXAMINATION) {
            return 1;
        }
        if (priority == BookingPriority.FACULTY_LECTURE) {
            return 2;
        }
        return 3;
    }

    private BookingPriority priorityFromValue(int value) {
        if (value == 1) {
            return BookingPriority.EXAMINATION;
        }
        if (value == 2) {
            return BookingPriority.FACULTY_LECTURE;
        }
        return BookingPriority.CLUB_ACTIVITY;
    }

    private String trimPurpose(String purpose) {
        if (purpose == null || purpose.isBlank()) {
            return "Facility booking";
        }
        return purpose.length() > 50 ? purpose.substring(0, 50) : purpose;
    }

    private void ensureCapacityColumn(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("ALTER TABLE bookings ADD COLUMN capacity_requested INT NOT NULL DEFAULT 1");
        } catch (SQLException e) {
            String message = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
            if (!message.contains("duplicate") && !message.contains("exists")) {
                throw e;
            }
        }
    }
}
