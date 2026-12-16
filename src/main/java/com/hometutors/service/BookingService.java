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
     * Books a session with the teacher's subject, charging the teacher's current rate.
     *
     * @throws com.hometutors.exception.NotFoundException        if the client, ward or teacher does not exist
     * @throws com.hometutors.exception.ValidationException      if the ward does not belong to the client, or the
     *                                                           slot is outside 07:00–19:00, not on the hour or not
     *                                                           in the future
     * @throws com.hometutors.exception.BookingConflictException if the teacher or the ward is already booked for
     *                                                           that slot
     */
    Booking book(long clientId, long wardId, long teacherId, LocalDate date, LocalTime startTime);

    /**
     * Cancels a booking that has not started yet, freeing its slot.
     *
     * @throws com.hometutors.exception.NotFoundException   if the booking does not exist
     * @throws com.hometutors.exception.ValidationException if it is already cancelled or has already started
     */
    Booking cancel(long bookingId);

    /** @throws com.hometutors.exception.NotFoundException if the client does not exist */
    List<Booking> bookingsForClient(long clientId);
}
