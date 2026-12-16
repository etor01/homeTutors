package com.hometutors.domain;

import com.hometutors.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingTest {

    private static final LocalDate DATE = LocalDate.of(2027, 1, 11);
    private static final LocalTime FOUR_PM = LocalTime.of(16, 0);

    private static Booking confirmedBooking(LocalTime startTime) {
        return new Booking(1, 2, 3, 4, Subject.MATHS, DATE, startTime,
                new BigDecimal("150"), BookingStatus.CONFIRMED);
    }

    @Test
    void sessionLastsOneHour() {
        assertEquals(LocalTime.of(17, 0), confirmedBooking(FOUR_PM).endTime());
    }

    @Test
    void rejectsStartTimeNotOnTheHour() {
        assertThrows(ValidationException.class, () -> confirmedBooking(LocalTime.of(16, 30)));
    }

    @Test
    void cancelReturnsInactiveCopyAndLeavesOriginalUnchanged() {
        Booking original = confirmedBooking(FOUR_PM);

        Booking cancelled = original.cancel();

        assertTrue(original.isActive());
        assertFalse(cancelled.isActive());
        assertEquals(original.id(), cancelled.id());
    }

    @Test
    void occupiesTeacherSlotOnlyWhenActiveAndSameTeacherDateAndTime() {
        Booking booking = confirmedBooking(FOUR_PM);

        assertTrue(booking.occupiesTeacherSlot(4, DATE, FOUR_PM));
        assertFalse(booking.occupiesTeacherSlot(5, DATE, FOUR_PM));
        assertFalse(booking.occupiesTeacherSlot(4, DATE.plusDays(1), FOUR_PM));
        assertFalse(booking.occupiesTeacherSlot(4, DATE, FOUR_PM.plusHours(1)));
        assertFalse(booking.cancel().occupiesTeacherSlot(4, DATE, FOUR_PM));
    }

    @Test
    void occupiesWardSlotOnlyWhenActiveAndSameWardDateAndTime() {
        Booking booking = confirmedBooking(FOUR_PM);

        assertTrue(booking.occupiesWardSlot(3, DATE, FOUR_PM));
        assertFalse(booking.occupiesWardSlot(9, DATE, FOUR_PM));
        assertFalse(booking.occupiesWardSlot(3, DATE, FOUR_PM.plusHours(1)));
        assertFalse(booking.cancel().occupiesWardSlot(3, DATE, FOUR_PM));
    }

    @Test
    void startDateTimeCombinesDateAndStartTime() {
        assertEquals(DATE.atTime(FOUR_PM), confirmedBooking(FOUR_PM).startDateTime());
    }
}
