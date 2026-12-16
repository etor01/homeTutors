package com.hometutors.ui.console;

import com.hometutors.domain.Booking;
import com.hometutors.domain.Client;
import com.hometutors.domain.Teacher;
import com.hometutors.domain.Ward;
import com.hometutors.service.BookingService;
import com.hometutors.service.ClientService;
import com.hometutors.service.TeacherService;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Everything a signed-in client can do: manage wards and book, view or cancel sessions.
 */
final class ClientMenu {

    private static final Comparator<Booking> CHRONOLOGICAL = Comparator.comparing(Booking::startDateTime);

    private final ConsoleIO io;
    private final ClientService clientService;
    private final TeacherService teacherService;
    private final BookingService bookingService;
    private final BookingFlow bookingFlow;

    ClientMenu(ConsoleIO io, ClientService clientService, TeacherService teacherService,
               BookingService bookingService, BookingFlow bookingFlow) {
        this.io = Objects.requireNonNull(io);
        this.clientService = Objects.requireNonNull(clientService);
        this.teacherService = Objects.requireNonNull(teacherService);
        this.bookingService = Objects.requireNonNull(bookingService);
        this.bookingFlow = Objects.requireNonNull(bookingFlow);
    }

    void run(Client client) {
        new Menu("Signed in as " + client.fullName(), "Sign out", List.of(
                new Menu.Option("View my wards", () -> showWards(client)),
                new Menu.Option("Add a ward", () -> addWard(client)),
                new Menu.Option("Book a session", () -> bookingFlow.run(client)),
                new Menu.Option("View my bookings", () -> showBookings(client)),
                new Menu.Option("Cancel a booking", () -> cancelBooking(client))))
                .run(io);
        io.println("You have signed out.");
    }

    private void showWards(Client client) {
        List<Ward> wards = clientService.wardsOf(client.id());
        if (wards.isEmpty()) {
            io.println("You have not added any wards yet.");
            return;
        }
        io.println("Your wards:");
        wards.forEach(ward -> io.println("  " + describe(ward)));
    }

    private void addWard(Client client) {
        String fullName = io.readNonBlank("Ward's full name: ");
        String classGrade = io.readNonBlank("Class/grade (e.g. JHS 2): ");
        Ward ward = clientService.registerWard(client.id(), fullName, classGrade);
        io.println("Added %s.".formatted(describe(ward)));
    }

    private void showBookings(Client client) {
        List<Booking> bookings = bookingService.bookingsForClient(client.id()).stream()
                .sorted(CHRONOLOGICAL)
                .toList();
        if (bookings.isEmpty()) {
            io.println("You have no bookings yet.");
            return;
        }
        Function<Booking, String> describer = bookingDescriber(client);
        io.println("Your bookings:");
        bookings.forEach(booking -> io.println("  " + describer.apply(booking)));
        io.println("Total for upcoming sessions: "
                + ConsoleFormat.money(bookingService.upcomingFeesTotal(client.id())));
    }

    private void cancelBooking(Client client) {
        List<Booking> upcoming = bookingService.upcomingBookingsForClient(client.id()).stream()
                .sorted(CHRONOLOGICAL)
                .toList();
        if (upcoming.isEmpty()) {
            io.println("You have no upcoming sessions to cancel.");
            return;
        }
        Optional<Booking> chosen = io.chooseOrBack(
                "Which session would you like to cancel?", upcoming, bookingDescriber(client));
        if (chosen.isEmpty()) {
            return;
        }
        if (!io.confirm("Cancel this session")) {
            io.println("The session was not cancelled.");
            return;
        }
        bookingService.cancel(chosen.get().id());
        io.println("The session has been cancelled.");
    }

    /** Builds a booking description using names instead of ids, loading names once per screen. */
    private Function<Booking, String> bookingDescriber(Client client) {
        Map<Long, String> wardNames = clientService.wardsOf(client.id()).stream()
                .collect(Collectors.toMap(Ward::id, Ward::fullName));
        Map<Long, String> teacherNames = teacherService.listAll().stream()
                .collect(Collectors.toMap(Teacher::id, Teacher::fullName));
        return booking -> ConsoleFormat.booking(booking,
                wardNames.getOrDefault(booking.wardId(), "Unknown ward"),
                teacherNames.getOrDefault(booking.teacherId(), "Unknown teacher"));
    }

    private static String describe(Ward ward) {
        return "%s (%s)".formatted(ward.fullName(), ward.classGrade());
    }
}
