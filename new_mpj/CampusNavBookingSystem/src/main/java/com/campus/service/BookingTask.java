package com.campus.service;

public class BookingTask implements Runnable {
    private final BookingEngine bookingEngine;
    private final BookingRequest bookingRequest;
    private BookingResult bookingResult;
    private Exception exception;

    public BookingTask(BookingEngine bookingEngine, BookingRequest bookingRequest) {
        this.bookingEngine = bookingEngine;
        this.bookingRequest = bookingRequest;
    }

    @Override
    public void run() {
        try {
            bookingResult = bookingEngine.bookFacility(bookingRequest);
        } catch (Exception e) {
            exception = e;
        }
    }

    public BookingResult getBookingResult() {
        return bookingResult;
    }

    public Exception getException() {
        return exception;
    }
}
