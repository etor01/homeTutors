package com.hometutors.service;

import com.hometutors.domain.Booking;
import com.hometutors.exception.ValidationException;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * The time-based business rules for booking and cancelling sessions.
 * The clock is injected so the rules can be tested against a fixed "now".
 */
public final class BookingPolicy {

    public static final LocalTime FIRST_SESSION_START = LocalTime.of(7, 0);
    public static final LocalTime LAST_SESSION_START = LocalTime.of(19, 0);

    /** Every bookable start time in a day, on the hour, earliest first. */
    private static final List<LocalTime> SESSION_START_TIMES = Stream
            .iterate(FIRST_SESSION_START, time -> !time.isAfter(LAST_SESSION_START),
                    time -> time.plus(Booking.SESSION_DURATION))
            .toList();

    private final Clock clock;

    public BookingPolicy(Clock clock) {
        this.clock = Objects.requireNonNull(clock);
    }

    public List<LocalTime> sessionStartTimes() {
        return SESSION_START_TIMES;
    }

    /** True when a session at this date and time would start after "now". */
    public boolean hasNotStarted(LocalDate date, LocalTime startTime) {
        return LocalDateTime.of(date, startTime).isAfter(now());
    }

    /** True when the booking is confirmed and has not started yet. */
    public boolean isUpcoming(Booking booking) {
        return booking.isActive() && hasNotStarted(booking.date(), booking.startTime());
    }

    /**
     * @throws ValidationException if the slot is outside tutoring hours or not in the future
     */
    public void checkCanBook(LocalDate date, LocalTime startTime) {
        if (date == null || startTime == null) {
            throw new ValidationException("Date and start time are required");
        }
        if (startTime.isBefore(FIRST_SESSION_START) || startTime.isAfter(LAST_SESSION_START)) {
            throw new ValidationException("Sessions can only start between %s and %s"
                    .formatted(FIRST_SESSION_START, LAST_SESSION_START));
        }
        if (!hasNotStarted(date, startTime)) {
            throw new ValidationException("Sessions must be booked for a future date and time");
        }
    }

    /**
     * @throws ValidationException if the booking is already cancelled or has already started
     */
    public void checkCanCancel(Booking booking) {
        if (!booking.isActive()) {
            throw new ValidationException("Booking %d is already cancelled".formatted(booking.id()));
        }
        if (!hasNotStarted(booking.date(), booking.startTime())) {
            throw new ValidationException(
                    "Booking %d has already started and can no longer be cancelled".formatted(booking.id()));
        }
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
