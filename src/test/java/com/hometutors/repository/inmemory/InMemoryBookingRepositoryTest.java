package com.hometutors.repository.inmemory;

import com.hometutors.domain.Booking;
import com.hometutors.domain.BookingStatus;
import com.hometutors.domain.Subject;
import com.hometutors.exception.BookingConflictException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.LongFunction;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryBookingRepositoryTest {

    private static final long CLIENT_ID = 1;
    private static final long WARD_ID = 2;
    private static final long OTHER_WARD_ID = 20;
    private static final long TEACHER_ID = 3;
    private static final long OTHER_TEACHER_ID = 30;
    private static final LocalDate DATE = LocalDate.of(2027, 1, 11);
    private static final LocalTime FOUR_PM = LocalTime.of(16, 0);

    private InMemoryBookingRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryBookingRepository();
    }

    private Booking newBooking(long teacherId, long wardId, LocalDate date, LocalTime startTime) {
        return new Booking(repository.nextId(), CLIENT_ID, wardId, teacherId, Subject.MATHS,
                date, startTime, new BigDecimal("150"), BookingStatus.CONFIRMED);
    }

    private Booking newBooking(long teacherId, LocalDate date, LocalTime startTime) {
        return newBooking(teacherId, WARD_ID, date, startTime);
    }

    @Test
    void rejectsSecondActiveBookingForSameTeacherAndSlot() {
        repository.save(newBooking(TEACHER_ID, WARD_ID, DATE, FOUR_PM));

        BookingConflictException conflict = assertThrows(BookingConflictException.class,
                () -> repository.save(newBooking(TEACHER_ID, OTHER_WARD_ID, DATE, FOUR_PM)));
        assertTrue(conflict.getMessage().startsWith("Teacher"));
        assertEquals(1, repository.count());
    }

    @Test
    void rejectsSecondActiveBookingForSameWardAndSlot() {
        repository.save(newBooking(TEACHER_ID, WARD_ID, DATE, FOUR_PM));

        BookingConflictException conflict = assertThrows(BookingConflictException.class,
                () -> repository.save(newBooking(OTHER_TEACHER_ID, WARD_ID, DATE, FOUR_PM)));
        assertTrue(conflict.getMessage().startsWith("Ward"));
        assertEquals(1, repository.count());
    }

    @Test
    void allowsSameSlotForDifferentTeacherAndWard() {
        repository.save(newBooking(TEACHER_ID, WARD_ID, DATE, FOUR_PM));

        assertDoesNotThrow(() -> repository.save(newBooking(OTHER_TEACHER_ID, OTHER_WARD_ID, DATE, FOUR_PM)));
    }

    @Test
    void allowsSameTeacherAndWardAtDifferentTimeOrDate() {
        repository.save(newBooking(TEACHER_ID, DATE, FOUR_PM));

        assertDoesNotThrow(() -> repository.save(newBooking(TEACHER_ID, DATE, FOUR_PM.plusHours(1))));
        assertDoesNotThrow(() -> repository.save(newBooking(TEACHER_ID, DATE.plusDays(1), FOUR_PM)));
    }

    @Test
    void cancelledBookingFreesTheSlot() {
        Booking booking = repository.save(newBooking(TEACHER_ID, DATE, FOUR_PM));

        repository.save(booking.cancel());

        assertFalse(repository.existsActiveForTeacherAt(TEACHER_ID, DATE, FOUR_PM));
        assertDoesNotThrow(() -> repository.save(newBooking(TEACHER_ID, DATE, FOUR_PM)));
    }

    @Test
    void reSavingTheSameBookingIsNotAConflict() {
        Booking booking = repository.save(newBooking(TEACHER_ID, DATE, FOUR_PM));

        assertDoesNotThrow(() -> repository.save(booking));
    }

    @Test
    void existsActiveForTeacherAtReflectsStoredBookings() {
        repository.save(newBooking(TEACHER_ID, DATE, FOUR_PM));

        assertTrue(repository.existsActiveForTeacherAt(TEACHER_ID, DATE, FOUR_PM));
        assertFalse(repository.existsActiveForTeacherAt(TEACHER_ID, DATE, FOUR_PM.plusHours(1)));
    }

    @Test
    void findersFilterByTeacherClientAndWard() {
        Booking booking = repository.save(newBooking(TEACHER_ID, DATE, FOUR_PM));

        assertEquals(List.of(booking), repository.findByTeacherId(TEACHER_ID));
        assertEquals(List.of(booking), repository.findByClientId(CLIENT_ID));
        assertEquals(List.of(booking), repository.findByWardId(WARD_ID));
        assertTrue(repository.findByTeacherId(OTHER_TEACHER_ID).isEmpty());
    }

    @Test
    void concurrentBookingsOfOneTeacherSlotLetExactlyOneSucceed() throws InterruptedException {
        // Each attempt uses a different ward, so only the teacher rule can reject it.
        assertExactlyOneConcurrentSaveSucceeds(attempt -> newBooking(TEACHER_ID, WARD_ID + attempt, DATE, FOUR_PM));
    }

    @Test
    void concurrentBookingsOfOneWardSlotLetExactlyOneSucceed() throws InterruptedException {
        // Each attempt uses a different teacher, so only the ward rule can reject it.
        assertExactlyOneConcurrentSaveSucceeds(attempt -> newBooking(TEACHER_ID + attempt, WARD_ID, DATE, FOUR_PM));
    }

    private void assertExactlyOneConcurrentSaveSucceeds(LongFunction<Booking> bookingForAttempt)
            throws InterruptedException {
        int attempts = 20;
        List<Callable<Booking>> tasks = new ArrayList<>();
        for (long attempt = 0; attempt < attempts; attempt++) {
            Booking booking = bookingForAttempt.apply(attempt);
            tasks.add(() -> repository.save(booking));
        }

        int successes = 0;
        try (ExecutorService executor = Executors.newFixedThreadPool(8)) {
            for (Future<Booking> result : executor.invokeAll(tasks)) {
                try {
                    result.get();
                    successes++;
                } catch (ExecutionException e) {
                    assertInstanceOf(BookingConflictException.class, e.getCause());
                }
            }
        }

        assertEquals(1, successes);
        assertEquals(1, repository.count());
    }
}
