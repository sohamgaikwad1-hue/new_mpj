package com.campus.service;

public class BookingResult {
    private final boolean success;
    private final String message;
    private final int bookingId;

    public BookingResult(boolean success, String message, int bookingId) {
        this.success = success;
        this.message = message;
        this.bookingId = bookingId;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public int getBookingId() {
        return bookingId;
    }
}
