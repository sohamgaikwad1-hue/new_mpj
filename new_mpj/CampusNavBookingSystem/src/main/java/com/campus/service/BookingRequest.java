package com.campus.service;

import com.campus.model.BookingPriority;
import com.campus.model.Role;

import java.time.LocalDate;

public class BookingRequest {
    private final int userId;
    private final int facilityId;
    private final int slotId;
    private final LocalDate bookingDate;
    private final String purpose;
    private final BookingPriority priority;
    private final int capacityRequested;
    private final Role requesterRole;

    public BookingRequest(int userId, int facilityId, int slotId, LocalDate bookingDate, String purpose, BookingPriority priority, int capacityRequested, Role requesterRole) {
        this.userId = userId;
        this.facilityId = facilityId;
        this.slotId = slotId;
        this.bookingDate = bookingDate;
        this.purpose = purpose;
        this.priority = priority;
        this.capacityRequested = capacityRequested;
        this.requesterRole = requesterRole;
    }

    public int getUserId() {
        return userId;
    }

    public int getFacilityId() {
        return facilityId;
    }

    public int getSlotId() {
        return slotId;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public String getPurpose() {
        return purpose;
    }

    public BookingPriority getPriority() {
        return priority;
    }

    public int getCapacityRequested() {
        return capacityRequested;
    }

    public Role getRequesterRole() {
        return requesterRole;
    }
}
