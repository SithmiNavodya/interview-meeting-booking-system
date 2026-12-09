package com.gamage.booking.service;

import com.gamage.booking.dto.BookingResponse;
import com.gamage.booking.dto.CreateBookingRequest;
import com.gamage.booking.exception.BookingConflictException;
import com.gamage.booking.exception.InvalidBookingException;
import com.gamage.booking.model.Booking;
import com.gamage.booking.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Business logic for viewing daily schedules and creating non-overlapping bookings atomically.
 */
@Service
public class BookingService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final BookingRepository bookingRepository;
    private final TransactionTemplate transactionTemplate;
    private final ConcurrentHashMap<LocalDate, ReentrantLock> dateLocks = new ConcurrentHashMap<>();

    public BookingService(BookingRepository bookingRepository, TransactionTemplate transactionTemplate) {
        this.bookingRepository = bookingRepository;
        this.transactionTemplate = transactionTemplate;
    }

    /**
     * Returns all bookings for the given date ordered by start time ascending.
     */
    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByDate(LocalDate date) {
        if (date == null) {
            throw new InvalidBookingException("Date is required.");
        }
        return bookingRepository.findByBookingDateOrderByStartTimeAsc(date)
                .stream()
                .map(BookingResponse::from)
                .toList();
    }

    /**
     * Validates and creates a booking atomically so simultaneous requests on the same date cannot double-book.
     */
    public BookingResponse createBooking(CreateBookingRequest request) {
        validateRequest(request);

        LocalDate date = request.getDate();
        LocalTime startTime = request.getStartTime();
        LocalTime endTime = request.getEndTime();
        String trimmedTitle = request.getTitle().trim();

        // Acquire per-date lock outside the transaction so the DB commit completes before the next thread checks.
        ReentrantLock lock = dateLocks.computeIfAbsent(date, ignored -> new ReentrantLock());
        lock.lock();
        try {
            return transactionTemplate.execute(status -> {
                List<Booking> conflicts = bookingRepository.findOverlappingBookingsForUpdate(date, startTime, endTime);
                if (!conflicts.isEmpty()) {
                    Booking existing = conflicts.get(0);
                    throw new BookingConflictException(String.format(
                            "Time slot %s-%s overlaps with existing %s '%s' (%s-%s) on %s.",
                            startTime.format(TIME_FORMATTER),
                            endTime.format(TIME_FORMATTER),
                            existing.getType().getDisplayName(),
                            existing.getTitle(),
                            existing.getStartTime().format(TIME_FORMATTER),
                            existing.getEndTime().format(TIME_FORMATTER),
                            date
                    ));
                }

                Booking booking = new Booking(trimmedTitle, request.getType(), date, startTime, endTime);
                Booking saved = bookingRepository.save(booking);
                return BookingResponse.from(saved);
            });
        } finally {
            lock.unlock();
        }
    }

    private void validateRequest(CreateBookingRequest request) {
        if (request == null) {
            throw new InvalidBookingException("Booking request body is required.");
        }
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new InvalidBookingException("Title is required.");
        }
        if (request.getType() == null) {
            throw new InvalidBookingException("Booking type is required (Interview or Meeting).");
        }
        if (request.getDate() == null) {
            throw new InvalidBookingException("Date is required.");
        }
        if (request.getStartTime() == null || request.getEndTime() == null) {
            throw new InvalidBookingException("Start time and end time are required.");
        }
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new InvalidBookingException("End time must be later than start time on the same date.");
        }
    }
}
