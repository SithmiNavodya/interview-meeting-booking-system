package com.gamage.booking.dto;

import com.gamage.booking.model.Booking;
import com.gamage.booking.model.BookingType;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Response payload representing a booked interview or meeting slot.
 */
public class BookingResponse {

    private Long id;
    private String title;
    private BookingType type;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private Instant createdAt;

    public BookingResponse() {
    }

    public BookingResponse(
            Long id,
            String title,
            BookingType type,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            Instant createdAt) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.createdAt = createdAt;
    }

    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getTitle(),
                booking.getType(),
                booking.getBookingDate(),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public BookingType getType() {
        return type;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
