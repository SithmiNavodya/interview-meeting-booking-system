package com.gamage.booking.repository;

import com.gamage.booking.model.Booking;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Data access layer for Booking entities.
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByBookingDateOrderByStartTimeAsc(LocalDate bookingDate);

    /**
     * Finds any booking on the given date that overlaps [startTime, endTime].
     * Overlap condition: existing.startTime < newEndTime AND existing.endTime > newStartTime.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT b FROM Booking b
            WHERE b.bookingDate = :date
              AND b.startTime < :endTime
              AND b.endTime > :startTime
            ORDER BY b.startTime ASC
            """)
    List<Booking> findOverlappingBookingsForUpdate(
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );
}
