package com.gamage.booking.service;

import com.gamage.booking.dto.CreateBookingRequest;
import com.gamage.booking.exception.BookingConflictException;
import com.gamage.booking.model.BookingType;
import com.gamage.booking.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class BookingServiceConcurrencyTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
    }

    @Test
    @DisplayName("Concurrent identical slot requests allow only 1 booking and reject all others")
    void simultaneousRequestsCannotDoubleBook() throws Exception {
        int threads = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch readyLatch = new CountDownLatch(threads);
        CountDownLatch startLatch = new CountDownLatch(1);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);
        List<Future<?>> futures = new ArrayList<>();

        LocalDate date = LocalDate.of(2026, 12, 14);

        for (int i = 0; i < threads; i++) {
            final int index = i;
            futures.add(executor.submit(() -> {
                readyLatch.countDown();
                startLatch.await();
                CreateBookingRequest req = new CreateBookingRequest(
                        "Concurrent Interview #" + index,
                        BookingType.INTERVIEW,
                        date,
                        LocalTime.of(15, 0),
                        LocalTime.of(15, 30)
                );
                try {
                    bookingService.createBooking(req);
                    successCount.incrementAndGet();
                } catch (BookingConflictException ex) {
                    conflictCount.incrementAndGet();
                }
                return null;
            }));
        }

        readyLatch.await();
        startLatch.countDown();

        for (Future<?> future : futures) {
            future.get();
        }
        executor.shutdown();

        assertEquals(1, successCount.get(), "Exactly one concurrent booking should succeed");
        assertEquals(threads - 1, conflictCount.get(), "All other concurrent bookings should be rejected");
        assertEquals(1, bookingRepository.findByBookingDateOrderByStartTimeAsc(date).size());
    }
}
