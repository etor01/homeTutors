package com.hometutors.ui.console;

import com.hometutors.domain.Booking;
import com.hometutors.domain.BookingStatus;
import com.hometutors.domain.Client;
import com.hometutors.domain.Subject;
import com.hometutors.domain.Ward;
import com.hometutors.repository.inmemory.InMemoryBookingRepository;
import com.hometutors.repository.inmemory.InMemoryClientRepository;
import com.hometutors.repository.inmemory.InMemoryTeacherRepository;
import com.hometutors.repository.inmemory.InMemoryWardRepository;
import com.hometutors.repository.seed.TeacherSeedData;
import com.hometutors.service.BookingPolicy;
import com.hometutors.service.impl.BookingServiceImpl;
import com.hometutors.service.impl.ClientServiceImpl;
import com.hometutors.service.impl.TeacherServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Drives the whole console app with scripted input against real services and
 * repositories. "Now" is fixed at Monday 2027-01-11 10:00 in Accra.
 */
class ConsoleAppTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2027-01-11T10:00:00Z"), ZoneId.of("Africa/Accra"));
    private static final String PHONE = "0550000001";

    // Main menu options
    private static final String BROWSE_TEACHERS = "1";
    private static final String CHECK_AVAILABILITY = "2";
    private static final String SIGN_IN = "3";
    private static final String EXIT = "0";

    // Client menu options
    private static final String VIEW_WARDS = "1";
    private static final String ADD_WARD = "2";
    private static final String BOOK = "3";
    private static final String VIEW_BOOKINGS = "4";
    private static final String CANCEL = "5";
    private static final String SIGN_OUT = "0";

    /** Kwame Asante (Maths) is the first seeded teacher; slot 10 is 16:00 (07:00 is slot 1). */
    private static final String MATHS_TEACHER = "1";
    private static final String FOUR_PM_SLOT = "10";

    private InMemoryClientRepository clientRepository;
    private InMemoryWardRepository wardRepository;
    private InMemoryBookingRepository bookingRepository;
    private ClientServiceImpl clientService;
    private TeacherServiceImpl teacherService;
    private BookingServiceImpl bookingService;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    @BeforeEach
    void setUp() {
        InMemoryTeacherRepository teacherRepository = new InMemoryTeacherRepository();
        TeacherSeedData.seed(teacherRepository);
        clientRepository = new InMemoryClientRepository();
        wardRepository = new InMemoryWardRepository();
        bookingRepository = new InMemoryBookingRepository();
        teacherService = new TeacherServiceImpl(teacherRepository);
        clientService = new ClientServiceImpl(clientRepository, wardRepository);
        bookingService = new BookingServiceImpl(bookingRepository, clientRepository, wardRepository,
                teacherRepository, new BookingPolicy(CLOCK));
    }

    private String run(String... inputLines) {
        String input = String.join(System.lineSeparator(), inputLines) + System.lineSeparator();
        ConsoleIO io = new ConsoleIO(new BufferedReader(new StringReader(input)),
                new PrintStream(output, true, StandardCharsets.UTF_8));
        new ConsoleApp(io, teacherService, clientService, bookingService).run();
        return output.toString(StandardCharsets.UTF_8);
    }

    private Ward registeredClientWithWard() {
        Client client = clientService.registerClient("Esi Quaye", PHONE, "East Legon, Accra");
        return clientService.registerWard(client.id(), "Ama Quaye", "JHS 2");
    }

    @Test
    void browseTeachersListsEverySubjectWithRates() {
        String output = run(BROWSE_TEACHERS, EXIT);

        assertTrue(output.contains("Kwame Asante"));
        assertTrue(output.contains("(Twi)"));
        assertTrue(output.contains("GHS 160.00 per session"));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void newClientRegistersAddsWardBooksViewsAndCancels() {
        String output = run(
                SIGN_IN, PHONE, "y", "Esi Quaye", "East Legon, Accra",
                ADD_WARD, "Ama Quaye", "JHS 2",
                VIEW_WARDS,
                BOOK, "1", MATHS_TEACHER, "12/01/2027", FOUR_PM_SLOT, "y",
                VIEW_BOOKINGS,
                CANCEL, "1", "y",
                SIGN_OUT, EXIT);

        assertTrue(output.contains("Registration complete. Welcome, Esi Quaye!"));
        assertTrue(output.contains("Added Ama Quaye (JHS 2)."));
        assertTrue(output.contains("Booked! Your booking reference is #1."));
        assertTrue(output.contains("Tue 12/01/2027 16:00-17:00 | Ama Quaye | Mathematics with Kwame Asante"));
        assertTrue(output.contains("Total for upcoming sessions: GHS 150.00"));
        assertTrue(output.contains("The session has been cancelled."));

        Booking booking = bookingRepository.findById(1).orElseThrow();
        assertEquals(BookingStatus.CANCELLED, booking.status());
        assertEquals(LocalTime.of(16, 0), booking.startTime());
    }

    @Test
    void returningClientIsWelcomedBack() {
        registeredClientWithWard();

        String output = run(SIGN_IN, "055 000 0001", SIGN_OUT, EXIT);

        assertTrue(output.contains("Welcome back, Esi Quaye!"));
        assertTrue(output.contains("You have signed out."));
    }

    @Test
    void declinedRegistrationReturnsToMainMenu() {
        String output = run(SIGN_IN, PHONE, "n", EXIT);

        assertTrue(output.contains("No account found for " + PHONE + "."));
        assertEquals(0, clientRepository.count());
    }

    @Test
    void invalidPhoneNumberIsRejectedBeforeLookup() {
        String output = run(SIGN_IN, "12345", "0", EXIT);

        assertTrue(output.contains("Phone number must be 10 digits starting with 0"));
    }

    @Test
    void availabilityHidesPastAndBookedSlots() {
        Ward ward = registeredClientWithWard();
        bookingService.book(ward.clientId(), ward.id(), 1, LocalDate.of(2027, 1, 11), LocalTime.of(16, 0));

        String output = run(CHECK_AVAILABILITY, MATHS_TEACHER, "11/01/2027", EXIT);

        assertTrue(output.contains("Free slots for Kwame Asante on Mon 11/01/2027:"));
        assertTrue(output.contains("11:00-12:00"));
        assertFalse(output.contains("  10:00-11:00"));
        assertFalse(output.contains("  16:00-17:00"));
        assertTrue(output.contains("19:00-20:00"));
    }

    @Test
    void availabilityForAPastDateSaysThereAreNoSlots() {
        String output = run(CHECK_AVAILABILITY, MATHS_TEACHER, "10/01/2027", EXIT);

        assertTrue(output.contains("Kwame Asante has no free slots on Sun 10/01/2027."));
    }

    @Test
    void bookingWithoutWardsAsksToAddOneFirst() {
        clientService.registerClient("Esi Quaye", PHONE, "East Legon, Accra");

        String output = run(SIGN_IN, PHONE, BOOK, SIGN_OUT, EXIT);

        assertTrue(output.contains("You have no wards yet. Please add a ward first."));
    }

    @Test
    void wardClashIsReportedAndClientCanPickAnotherSlot() {
        Ward ward = registeredClientWithWard();
        LocalDate tomorrow = LocalDate.of(2027, 1, 12);
        // The ward already has English at 16:00, so Maths at 16:00 clashes; 17:00 (slot 11) is fine.
        bookingService.book(ward.clientId(), ward.id(), 2, tomorrow, LocalTime.of(16, 0));

        String output = run(SIGN_IN, PHONE,
                BOOK, "1", MATHS_TEACHER, "12/01/2027", FOUR_PM_SLOT, "y", "12/01/2027", "11", "y",
                SIGN_OUT, EXIT);

        assertTrue(output.contains("already has a session on 2027-01-12 at 16:00. Please choose another"));
        List<Booking> bookings = bookingService.bookingsForClient(ward.clientId());
        assertEquals(2, bookings.size());
        assertEquals(Subject.MATHS, bookings.getLast().subject());
        assertEquals(LocalTime.of(17, 0), bookings.getLast().startTime());
    }

    @Test
    void declinedConfirmationMakesNoBooking() {
        registeredClientWithWard();

        String output = run(SIGN_IN, PHONE, BOOK, "1", MATHS_TEACHER, "12/01/2027", FOUR_PM_SLOT, "n",
                SIGN_OUT, EXIT);

        assertTrue(output.contains("No booking was made."));
        assertEquals(0, bookingRepository.count());
    }

    @Test
    void cancelWithNothingUpcomingSaysSo() {
        registeredClientWithWard();

        String output = run(SIGN_IN, PHONE, CANCEL, SIGN_OUT, EXIT);

        assertTrue(output.contains("You have no upcoming sessions to cancel."));
    }

    @Test
    void invalidMenuChoiceIsRepromptedAndAppKeepsRunning() {
        String output = run("9", "abc", EXIT);

        assertTrue(output.contains("Please enter a number between 0 and 3."));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void endOfInputExitsCleanly() {
        String output = run(SIGN_IN);

        assertTrue(output.contains("Goodbye!"));
    }
}
