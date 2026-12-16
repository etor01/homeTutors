package com.hometutors.ui.console;

import java.io.PrintStream;

/**
 * Presentation layer entry point. Talks to the user through the console and,
 * once implemented, delegates every action to the service layer.
 */
public final class ConsoleApp {

    private static final String BANNER = """
            ==========================================
                       HOME TUTORS BOOKING
            ==========================================""";

    private final PrintStream out;

    public ConsoleApp(PrintStream out) {
        this.out = out;
    }

    public void run() {
        out.println(BANNER);
        out.println("Menu coming soon: browse teachers, register clients and wards, book sessions.");
    }
}
