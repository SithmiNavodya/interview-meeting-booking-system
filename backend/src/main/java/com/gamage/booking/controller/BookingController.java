package com.gamage.booking.controller;

import com.gamage.booking.dto.BookingResponse;
import com.gamage.booking.dto.CreateBookingRequest;
import com.gamage.booking.route.BookingRoutes;
import com.gamage.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * REST endpoints for viewing the daily schedule and creating interview/meeting bookings.
 */
@RestController
@RequestMapping(BookingRoutes.BOOKINGS_BASE)
public class BookingController {

    private final BookingService bookingService;
    private final Clock appClock;

    public BookingController(BookingService bookingService, Clock appClock) {
        this.bookingService = bookingService;
        this.appClock = appClock;
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> getDailySchedule(
            @RequestParam(name = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now(appClock);
        return ResponseEntity.ok(bookingService.getBookingsByDate(targetDate));
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody CreateBookingRequest request) {
        BookingResponse created = bookingService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
