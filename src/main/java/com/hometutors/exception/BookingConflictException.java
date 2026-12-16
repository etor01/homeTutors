package com.hometutors.exception;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Thrown when a teacher already has an active booking in the requested time slot.
 */
public class BookingConflictException extends HomeTutorsException {

    private static final long serialVersionUID = 1L;

    public BookingConflictException(long teacherId, LocalDate date, LocalTime startTime) {
        super("Teacher %d is already booked on %s at %s".formatted(teacherId, date, startTime));
    }
}
