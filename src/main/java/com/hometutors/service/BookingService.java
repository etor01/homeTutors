package com.hometutors.service;

import com.hometutors.domain.Booking;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Business operations for booking and cancelling one-hour tutoring sessions.
 */
public interface BookingService {

    /**
     * Books a session with the teacher's subject and current rate.
     *
     * @throws com.hometutors.exception.NotFoundException        if the client, ward or teacher does not exist
     * @throws com.hometutors.exception.ValidationException      if the ward does not belong to the client
     * @throws com.hometutors.exception.BookingConflictException if the teacher is already booked for that slot
     */
    Booking book(long clientId, long wardId, long teacherId, LocalDate date, LocalTime startTime);

    /** @throws com.hometutors.exception.NotFoundException if the booking does not exist */
    Booking cancel(long bookingId);

    List<Booking> bookingsForClient(long clientId);
}
