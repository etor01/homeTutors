package com.hometutors.ui.console;

import com.hometutors.service.BookingService;
import com.hometutors.service.ClientService;
import com.hometutors.service.TeacherService;

import java.util.Objects;

/**
 * Presentation layer entry point. Builds the screens and runs the main menu.
 * Screens talk only to the service layer, never to repositories.
 */
public final class ConsoleApp {

    private static final String BANNER = """
            ==========================================
                       HOME TUTORS BOOKING
            ==========================================""";

    private final ConsoleIO io;
    private final MainMenu mainMenu;

    public ConsoleApp(ConsoleIO io,
                      TeacherService teacherService,
                      ClientService clientService,
                      BookingService bookingService) {
        this.io = Objects.requireNonNull(io);
        BookingFlow bookingFlow = new BookingFlow(io, clientService, teacherService, bookingService);
        ClientMenu clientMenu = new ClientMenu(io, clientService, teacherService, bookingService, bookingFlow);
        SignInFlow signInFlow = new SignInFlow(io, clientService);
        this.mainMenu = new MainMenu(io, teacherService, bookingService, signInFlow, clientMenu);
    }

    public void run() {
        io.println(BANNER);
        try {
            mainMenu.run();
        } catch (InputClosedException e) {
            io.println();
        }
        io.println("Thank you for using Home Tutors. Goodbye!");
    }
}
