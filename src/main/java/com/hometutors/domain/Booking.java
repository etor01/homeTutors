package com.hometutors.domain;

import com.hometutors.exception.ValidationException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * A one-hour tutoring session for a ward with a teacher.
 * Sessions always start on the hour, so two bookings clash exactly when
 * they share the same date and start time and the same teacher or the same ward.
 *
 * @param id        unique identifier
 * @param clientId  id of the client who made the booking
 * @param wardId    id of the ward being tutored
 * @param teacherId id of the booked teacher
 * @param subject   the subject of the session
 * @param date      the session date
 * @param startTime the session start time, on the hour (e.g. 16:00)
 * @param fee       amount charged in Ghana cedis (GHS), the teacher's rate when booked
 * @param status    whether the booking is confirmed or cancelled
 */
public record Booking(
        long id,
        long clientId,
        long wardId,
        long teacherId,
        Subject subject,
        LocalDate date,
        LocalTime startTime,
        BigDecimal fee,
        BookingStatus status) implements Identifiable {

    public static final Duration SESSION_DURATION = Duration.ofHours(1);

    public Booking {
        DomainValidation.requirePositiveId(id, "Booking id");
        DomainValidation.requirePositiveId(clientId, "Client id");
        DomainValidation.requirePositiveId(wardId, "Ward id");
        DomainValidation.requirePositiveId(teacherId, "Teacher id");
        DomainValidation.requireNonNull(subject, "Subject");
        DomainValidation.requireNonNull(date, "Date");
        requireStartOnTheHour(DomainValidation.requireNonNull(startTime, "Start time"));
        fee = DomainValidation.requirePositiveAmount(fee, "Fee");
        DomainValidation.requireNonNull(status, "Status");
    }

    public LocalTime endTime() {
        return startTime.plus(SESSION_DURATION);
    }

    public boolean isActive() {
        return status == BookingStatus.CONFIRMED;
    }

    /** Returns a cancelled copy of this booking; records are immutable. */
    public Booking cancel() {
        return new Booking(id, clientId, wardId, teacherId, subject, date, startTime, fee, BookingStatus.CANCELLED);
    }

    /** True when this booking is active and holds the given teacher's slot. */
    public boolean occupiesTeacherSlot(long otherTeacherId, LocalDate otherDate, LocalTime otherStartTime) {
        return teacherId == otherTeacherId && occupiesSlot(otherDate, otherStartTime);
    }

    /** True when this booking is active and holds the given ward's slot. */
    public boolean occupiesWardSlot(long otherWardId, LocalDate otherDate, LocalTime otherStartTime) {
        return wardId == otherWardId && occupiesSlot(otherDate, otherStartTime);
    }

    /** The moment the session starts, used for "has it started yet?" checks. */
    public LocalDateTime startDateTime() {
        return LocalDateTime.of(date, startTime);
    }

    private boolean occupiesSlot(LocalDate otherDate, LocalTime otherStartTime) {
        return isActive() && date.equals(otherDate) && startTime.equals(otherStartTime);
    }

    private static void requireStartOnTheHour(LocalTime startTime) {
        if (startTime.getMinute() != 0 || startTime.getSecond() != 0 || startTime.getNano() != 0) {
            throw new ValidationException("Sessions must start on the hour, e.g. 16:00");
        }
    }
}
