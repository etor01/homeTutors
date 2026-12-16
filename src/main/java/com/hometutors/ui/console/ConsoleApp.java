package com.hometutors.ui.console;

import com.hometutors.service.BookingService;
import com.hometutors.service.ClientService;
import com.hometutors.service.TeacherService;

import java.io.PrintStream;
import java.util.Objects;

/**
 * Presentation layer entry point. Talks to the user through the console and
 * delegates every action to the service layer. It never touches repositories directly.
 */
public final class ConsoleApp {

    private static final String BANNER = """
            ==========================================
                       HOME TUTORS BOOKING
            ==========================================""";

    private final PrintStream out;
    private final TeacherService teacherService;
    private final ClientService clientService;
    private final BookingService bookingService;

    public ConsoleApp(PrintStream out,
                      TeacherService teacherService,
                      ClientService clientService,
                      BookingService bookingService) {
        this.out = Objects.requireNonNull(out);
        this.teacherService = Objects.requireNonNull(teacherService);
        this.clientService = Objects.requireNonNull(clientService);
        this.bookingService = Objects.requireNonNull(bookingService);
    }

    public void run() {
        out.println(BANNER);
        out.println("Menu coming soon: browse teachers, register clients and wards, book sessions.");
    }
}
