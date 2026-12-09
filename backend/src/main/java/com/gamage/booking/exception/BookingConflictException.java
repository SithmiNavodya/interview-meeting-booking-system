package com.gamage.booking.exception;

/**
 * Thrown when a requested booking slot overlaps an existing booking on the same date.
 */
public class BookingConflictException extends RuntimeException {

    public BookingConflictException(String message) {
        super(message);
    }
}
