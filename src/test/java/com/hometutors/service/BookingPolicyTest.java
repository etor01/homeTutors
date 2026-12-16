package com.hometutors.service;

import com.hometutors.domain.Booking;
import com.hometutors.domain.BookingStatus;
import com.hometutors.domain.Subject;
import com.hometutors.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingPolicyTest {

    /** "Now" is 2027-01-11 10:00 in Accra (UTC+0). */
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2027-01-11T10:00:00Z"), ZoneId.of("Africa/Accra"));
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 11);
    private static final LocalDate TOMORROW = TODAY.plusDays(1);

    private final BookingPolicy policy = new BookingPolicy(CLOCK);

    private static Booking booking(LocalDate date, LocalTime startTime) {
        return new Booking(1, 1, 1, 1, Subject.MATHS, date, startTime, BigDecimal.TEN, BookingStatus.CONFIRMED);
    }

    @ParameterizedTest
    @ValueSource(ints = {7, 12, 19})
    void allowsStartTimesWithinTutoringHours(int hour) {
        assertDoesNotThrow(() -> policy.checkCanBook(TOMORROW, LocalTime.of(hour, 0)));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 6, 20, 23})
    void rejectsStartTimesOutsideTutoringHours(int hour) {
        assertThrows(ValidationException.class, () -> policy.checkCanBook(TOMORROW, LocalTime.of(hour, 0)));
    }

    @Test
    void allowsLaterTodayButRejectsNowAndThePast() {
        assertDoesNotThrow(() -> policy.checkCanBook(TODAY, LocalTime.of(11, 0)));
        assertThrows(ValidationException.class, () -> policy.checkCanBook(TODAY, LocalTime.of(10, 0)));
        assertThrows(ValidationException.class, () -> policy.checkCanBook(TODAY, LocalTime.of(9, 0)));
        assertThrows(ValidationException.class, () -> policy.checkCanBook(TODAY.minusDays(1), LocalTime.of(16, 0)));
    }

    @Test
    void sessionStartTimesRunHourlyFromSevenToNineteen() {
        List<LocalTime> times = policy.sessionStartTimes();

        assertEquals(13, times.size());
        assertEquals(LocalTime.of(7, 0), times.getFirst());
        assertEquals(LocalTime.of(19, 0), times.getLast());
    }

    @Test
    void isUpcomingOnlyForConfirmedSessionsThatHaveNotStarted() {
        assertTrue(policy.isUpcoming(booking(TOMORROW, LocalTime.of(16, 0))));
        assertFalse(policy.isUpcoming(booking(TOMORROW, LocalTime.of(16, 0)).cancel()));
        assertFalse(policy.isUpcoming(booking(TODAY, LocalTime.of(9, 0))));
    }

    @Test
    void rejectsMissingDateOrTime() {
        assertThrows(ValidationException.class, () -> policy.checkCanBook(null, LocalTime.of(16, 0)));
        assertThrows(ValidationException.class, () -> policy.checkCanBook(TOMORROW, null));
    }

    @Test
    void allowsCancellingASessionThatHasNotStarted() {
        assertDoesNotThrow(() -> policy.checkCanCancel(booking(TODAY, LocalTime.of(11, 0))));
    }

    @Test
    void rejectsCancellingASessionThatHasStartedOrPassed() {
        assertThrows(ValidationException.class, () -> policy.checkCanCancel(booking(TODAY, LocalTime.of(10, 0))));
        assertThrows(ValidationException.class, () -> policy.checkCanCancel(booking(TODAY, LocalTime.of(8, 0))));
    }

    @Test
    void rejectsCancellingAnAlreadyCancelledBooking() {
        Booking cancelled = booking(TOMORROW, LocalTime.of(16, 0)).cancel();

        assertThrows(ValidationException.class, () -> policy.checkCanCancel(cancelled));
    }
}
