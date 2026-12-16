package com.hometutors.exception;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Thrown when a session would clash with an active booking that already holds
 * the same time slot, either for the teacher or for the ward.
 */
public class BookingConflictException extends HomeTutorsException {

    private static final long serialVersionUID = 1L;

    private BookingConflictException(String message) {
        super(message);
    }

    public static BookingConflictException teacherAlreadyBooked(long teacherId, LocalDate date, LocalTime startTime) {
        return new BookingConflictException(
                "Teacher %d is already booked on %s at %s".formatted(teacherId, date, startTime));
    }

    public static BookingConflictException wardAlreadyBooked(long wardId, LocalDate date, LocalTime startTime) {
        return new BookingConflictException(
                "Ward %d already has a session on %s at %s".formatted(wardId, date, startTime));
    }
}
