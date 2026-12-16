package com.hometutors.ui.console;

import com.hometutors.domain.Teacher;
import com.hometutors.service.BookingService;
import com.hometutors.service.TeacherService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * The first screen: browse teachers and their availability, or sign in.
 */
final class MainMenu {

    private final ConsoleIO io;
    private final TeacherService teacherService;
    private final BookingService bookingService;
    private final SignInFlow signInFlow;
    private final ClientMenu clientMenu;

    MainMenu(ConsoleIO io, TeacherService teacherService, BookingService bookingService,
             SignInFlow signInFlow, ClientMenu clientMenu) {
        this.io = Objects.requireNonNull(io);
        this.teacherService = Objects.requireNonNull(teacherService);
        this.bookingService = Objects.requireNonNull(bookingService);
        this.signInFlow = Objects.requireNonNull(signInFlow);
        this.clientMenu = Objects.requireNonNull(clientMenu);
    }

    void run() {
        new Menu("Main menu", "Exit", List.of(
                new Menu.Option("Browse teachers", this::browseTeachers),
                new Menu.Option("Check a teacher's availability", this::checkAvailability),
                new Menu.Option("Sign in or register (clients)", this::signIn)))
                .run(io);
    }

    private void browseTeachers() {
        io.println("Our teachers (one-hour sessions, 07:00-20:00 daily):");
        teacherService.listAll().forEach(teacher -> io.println("  " + ConsoleFormat.teacher(teacher)));
    }

    private void checkAvailability() {
        Optional<Teacher> teacher = io.chooseOrBack(
                "Whose availability would you like to see?", teacherService.listAll(), ConsoleFormat::teacher);
        if (teacher.isEmpty()) {
            return;
        }
        Optional<LocalDate> date = io.readDateOrBack("Date");
        if (date.isEmpty()) {
            return;
        }
        String who = teacher.get().fullName();
        String when = ConsoleFormat.date(date.get());
        List<LocalTime> slots = bookingService.availableSlots(teacher.get().id(), date.get());
        if (slots.isEmpty()) {
            io.println("%s has no free slots on %s.".formatted(who, when));
            return;
        }
        io.println("Free slots for %s on %s:".formatted(who, when));
        slots.forEach(slot -> io.println("  " + ConsoleFormat.slot(slot)));
    }

    private void signIn() {
        signInFlow.run().ifPresent(clientMenu::run);
    }
}
