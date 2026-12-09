package com.gamage.booking.exception;

/**
 * Thrown when a booking request fails domain validation (e.g. end time not after start time).
 */
public class InvalidBookingException extends RuntimeException {

    public InvalidBookingException(String message) {
        super(message);
    }
}
