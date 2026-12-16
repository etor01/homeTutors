package com.hometutors.ui.console;

import com.hometutors.exception.HomeTutorsException;

import java.util.List;
import java.util.Objects;

/**
 * A numbered menu that runs the chosen action and comes back, until the user
 * enters 0. Business errors from an action are shown as a message instead of
 * ending the program.
 */
final class Menu {

    record Option(String label, Runnable action) {
    }

    private final String title;
    private final String exitLabel;
    private final List<Option> options;

    Menu(String title, String exitLabel, List<Option> options) {
        this.title = Objects.requireNonNull(title);
        this.exitLabel = Objects.requireNonNull(exitLabel);
        this.options = List.copyOf(options);
    }

    void run(ConsoleIO io) {
        while (true) {
            io.println();
            io.println("--- " + title + " ---");
            for (int i = 0; i < options.size(); i++) {
                io.println("  %d. %s".formatted(i + 1, options.get(i).label()));
            }
            io.println("  0. " + exitLabel);

            int choice = io.readNumber("Choose an option: ", 0, options.size());
            if (choice == 0) {
                return;
            }
            try {
                options.get(choice - 1).action().run();
            } catch (HomeTutorsException e) {
                io.println("Sorry, that didn't work: " + e.getMessage());
            }
        }
    }
}
