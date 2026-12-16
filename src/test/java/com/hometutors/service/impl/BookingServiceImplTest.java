package com.hometutors.service.impl;

import com.hometutors.domain.Booking;
import com.hometutors.domain.BookingStatus;
import com.hometutors.domain.Client;
import com.hometutors.domain.Subject;
import com.hometutors.domain.Teacher;
import com.hometutors.domain.Ward;
import com.hometutors.exception.BookingConflictException;
import com.hometutors.exception.NotFoundException;
import com.hometutors.exception.ValidationException;
import com.hometutors.repository.inmemory.InMemoryBookingRepository;
import com.hometutors.repository.inmemory.InMemoryClientRepository;
import com.hometutors.repository.inmemory.InMemoryTeacherRepository;
import com.hometutors.repository.inmemory.InMemoryWardRepository;
import com.hometutors.repository.seed.TeacherSeedData;
import com.hometutors.service.BookingPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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

class BookingServiceImplTest {

    /** "Now" is 2027-01-11 10:00 in Accra (UTC+0). */
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2027-01-11T10:00:00Z"), ZoneId.of("Africa/Accra"));
    private static final LocalDate TOMORROW = LocalDate.of(2027, 1, 12);
    private static final LocalTime FOUR_PM = LocalTime.of(16, 0);
    private static final long UNKNOWN_ID = 999;

    private InMemoryTeacherRepository teacherRepository;
    private InMemoryBookingRepository bookingRepository;
    private ClientServiceImpl clientService;
    private BookingServiceImpl bookingService;

    private Client client;
    private Ward ward;
    private Teacher mathsTeacher;
    private Teacher englishTeacher;

    @BeforeEach
    void setUp() {
        teacherRepository = new InMemoryTeacherRepository();
        TeacherSeedData.seed(teacherRepository);
        InMemoryClientRepository clientRepository = new InMemoryClientRepository();
        InMemoryWardRepository wardRepository = new InMemoryWardRepository();
        bookingRepository = new InMemoryBookingRepository();

        clientService = new ClientServiceImpl(clientRepository, wardRepository);
        bookingService = new BookingServiceImpl(bookingRepository, clientRepository, wardRepository,
                teacherRepository, new BookingPolicy(CLOCK));

        client = clientService.registerClient("Esi Quaye", "0550000001", "East Legon, Accra");
        ward = clientService.registerWard(client.id(), "Ama Quaye", "JHS 2");
        mathsTeacher = teacherRepository.findBySubject(Subject.MATHS).getFirst();
        englishTeacher = teacherRepository.findBySubject(Subject.ENGLISH).getFirst();
    }

    private Booking bookMaths(LocalDate date, LocalTime startTime) {
        return bookingService.book(client.id(), ward.id(), mathsTeacher.id(), date, startTime);
    }

    @Test
    void bookCreatesConfirmedBookingWithTeachersSubjectAndRate() {
        Booking booking = bookMaths(TOMORROW, FOUR_PM);

        assertEquals(BookingStatus.CONFIRMED, booking.status());
        assertEquals(Subject.MATHS, booking.subject());
        assertEquals(mathsTeacher.ratePerSession(), booking.fee());
        assertEquals(booking, bookingRepository.findById(booking.id()).orElseThrow());
    }

    @Test
    void bookedFeeIsNotChangedByALaterRateChange() {
        Booking booking = bookMaths(TOMORROW, FOUR_PM);
        teacherRepository.save(new Teacher(mathsTeacher.id(), mathsTeacher.fullName(), mathsTeacher.phoneNumber(),
                mathsTeacher.subject(), mathsTeacher.specialisation(), new BigDecimal("999")));

        assertEquals(mathsTeacher.ratePerSession(), bookingRepository.findById(booking.id()).orElseThrow().fee());
    }

    @Test
    void bookRejectsUnknownClientWardOrTeacher() {
        assertThrows(NotFoundException.class,
                () -> bookingService.book(UNKNOWN_ID, ward.id(), mathsTeacher.id(), TOMORROW, FOUR_PM));
        assertThrows(NotFoundException.class,
                () -> bookingService.book(client.id(), UNKNOWN_ID, mathsTeacher.id(), TOMORROW, FOUR_PM));
        assertThrows(NotFoundException.class,
                () -> bookingService.book(client.id(), ward.id(), UNKNOWN_ID, TOMORROW, FOUR_PM));
    }

    @Test
    void bookRejectsWardOfAnotherClient() {
        Client otherClient = clientService.registerClient("Kweku Tetteh", "0550000002", "Kumasi");

        assertThrows(ValidationException.class,
                () -> bookingService.book(otherClient.id(), ward.id(), mathsTeacher.id(), TOMORROW, FOUR_PM));
    }

    @Test
    void bookAppliesThePolicyRules() {
        assertThrows(ValidationException.class, () -> bookMaths(TOMORROW, LocalTime.of(20, 0)));
        assertThrows(ValidationException.class, () -> bookMaths(TOMORROW.minusDays(2), FOUR_PM));
        assertThrows(ValidationException.class, () -> bookMaths(TOMORROW, LocalTime.of(16, 30)));
        assertEquals(0, bookingRepository.count());
    }

    @Test
    void bookRejectsTeacherAlreadyBookedForTheSlot() {
        bookMaths(TOMORROW, FOUR_PM);
        Ward otherWard = clientService.registerWard(client.id(), "Kojo Quaye", "Primary 5");

        assertThrows(BookingConflictException.class,
                () -> bookingService.book(client.id(), otherWard.id(), mathsTeacher.id(), TOMORROW, FOUR_PM));
    }

    @Test
    void bookRejectsWardAlreadyBookedForTheSlot() {
        bookMaths(TOMORROW, FOUR_PM);

        assertThrows(BookingConflictException.class,
                () -> bookingService.book(client.id(), ward.id(), englishTeacher.id(), TOMORROW, FOUR_PM));
    }

    @Test
    void cancelMarksBookingCancelledAndFreesTheSlot() {
        Booking booking = bookMaths(TOMORROW, FOUR_PM);

        Booking cancelled = bookingService.cancel(booking.id());

        assertFalse(cancelled.isActive());
        assertFalse(bookingRepository.findById(booking.id()).orElseThrow().isActive());
        assertDoesNotThrow(() -> bookMaths(TOMORROW, FOUR_PM));
    }

    @Test
    void cancelRejectsUnknownOrAlreadyCancelledBooking() {
        Booking booking = bookMaths(TOMORROW, FOUR_PM);
        bookingService.cancel(booking.id());

        assertThrows(NotFoundException.class, () -> bookingService.cancel(UNKNOWN_ID));
        assertThrows(ValidationException.class, () -> bookingService.cancel(booking.id()));
    }

    @Test
    void cancelRejectsSessionThatHasAlreadyStarted() {
        Booking started = bookingRepository.save(new Booking(bookingRepository.nextId(), client.id(), ward.id(),
                mathsTeacher.id(), Subject.MATHS, LocalDate.of(2027, 1, 11), LocalTime.of(9, 0),
                mathsTeacher.ratePerSession(), BookingStatus.CONFIRMED));

        assertThrows(ValidationException.class, () -> bookingService.cancel(started.id()));
        assertTrue(bookingRepository.findById(started.id()).orElseThrow().isActive());
    }

    @Test
    void availableSlotsListsEveryHourOnAFreeFutureDay() {
        List<LocalTime> slots = bookingService.availableSlots(mathsTeacher.id(), TOMORROW);

        assertEquals(13, slots.size());
        assertEquals(LocalTime.of(7, 0), slots.getFirst());
        assertEquals(LocalTime.of(19, 0), slots.getLast());
    }

    @Test
    void availableSlotsExcludesBookedAndPastTimes() {
        bookMaths(TOMORROW, FOUR_PM);
        LocalDate today = LocalDate.of(2027, 1, 11);

        assertFalse(bookingService.availableSlots(mathsTeacher.id(), TOMORROW).contains(FOUR_PM));
        assertTrue(bookingService.availableSlots(englishTeacher.id(), TOMORROW).contains(FOUR_PM));
        // "Now" is 10:00 today, so the first free slot is 11:00.
        assertEquals(LocalTime.of(11, 0), bookingService.availableSlots(mathsTeacher.id(), today).getFirst());
        assertTrue(bookingService.availableSlots(mathsTeacher.id(), today.minusDays(1)).isEmpty());
    }

    @Test
    void availableSlotsRejectsUnknownTeacherOrMissingDate() {
        assertThrows(NotFoundException.class, () -> bookingService.availableSlots(UNKNOWN_ID, TOMORROW));
        assertThrows(ValidationException.class, () -> bookingService.availableSlots(mathsTeacher.id(), null));
    }

    @Test
    void upcomingFeesTotalSumsOnlyConfirmedFutureSessions() {
        bookMaths(TOMORROW, FOUR_PM);
        bookingService.book(client.id(), ward.id(), englishTeacher.id(), TOMORROW, FOUR_PM.plusHours(1));
        Booking cancelled = bookMaths(TOMORROW, FOUR_PM.plusHours(2));
        bookingService.cancel(cancelled.id());
        bookingRepository.save(new Booking(bookingRepository.nextId(), client.id(), ward.id(), mathsTeacher.id(),
                Subject.MATHS, LocalDate.of(2027, 1, 10), FOUR_PM, mathsTeacher.ratePerSession(),
                BookingStatus.CONFIRMED));

        BigDecimal expected = mathsTeacher.ratePerSession().add(englishTeacher.ratePerSession());
        assertEquals(expected, bookingService.upcomingFeesTotal(client.id()));
    }

    @Test
    void upcomingBookingsForClientExcludesCancelledAndStartedSessions() {
        Booking upcoming = bookMaths(TOMORROW, FOUR_PM);
        bookingService.cancel(bookMaths(TOMORROW, FOUR_PM.plusHours(1)).id());
        bookingRepository.save(new Booking(bookingRepository.nextId(), client.id(), ward.id(), mathsTeacher.id(),
                Subject.MATHS, LocalDate.of(2027, 1, 11), LocalTime.of(9, 0), mathsTeacher.ratePerSession(),
                BookingStatus.CONFIRMED));

        assertEquals(List.of(upcoming), bookingService.upcomingBookingsForClient(client.id()));
    }

    @Test
    void upcomingFeesTotalIsZeroWithoutBookingsAndRejectsUnknownClient() {
        assertEquals(new BigDecimal("0.00"), bookingService.upcomingFeesTotal(client.id()));
        assertThrows(NotFoundException.class, () -> bookingService.upcomingFeesTotal(UNKNOWN_ID));
    }

    @Test
    void bookingsForClientReturnsOnlyThatClientsBookings() {
        Booking first = bookMaths(TOMORROW, FOUR_PM);
        Booking second = bookMaths(TOMORROW, FOUR_PM.plusHours(1));
        Client otherClient = clientService.registerClient("Kweku Tetteh", "0550000002", "Kumasi");

        assertEquals(List.of(first, second), bookingService.bookingsForClient(client.id()));
        assertTrue(bookingService.bookingsForClient(otherClient.id()).isEmpty());
        assertThrows(NotFoundException.class, () -> bookingService.bookingsForClient(UNKNOWN_ID));
    }
}
