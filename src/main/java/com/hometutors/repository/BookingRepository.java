package com.hometutors.repository;

import com.hometutors.domain.Booking;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Stores bookings. A teacher, and likewise a ward, can hold at most one active
 * booking per date and start time: {@link #save(Booking)} checks this and stores
 * the booking in a single atomic step, throwing BookingConflictException if the
 * slot is taken.
 */
public interface BookingRepository extends CrudRepository<Booking> {

    List<Booking> findByTeacherId(long teacherId);

    List<Booking> findByClientId(long clientId);

    List<Booking> findByWardId(long wardId);

    boolean existsActiveForTeacherAt(long teacherId, LocalDate date, LocalTime startTime);
}
