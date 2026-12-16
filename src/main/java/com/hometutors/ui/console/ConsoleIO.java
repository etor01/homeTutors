package com.hometutors.ui.console;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * All console reading and writing goes through here. Every read keeps asking
 * until the input is usable, so screens never have to handle malformed input.
 * Entering 0 at a "go back" prompt returns {@link Optional#empty()}.
 */
public final class ConsoleIO {

    static final String BACK = "0";

    private final BufferedReader in;
    private final PrintStream out;

    public ConsoleIO(BufferedReader in, PrintStream out) {
        this.in = Objects.requireNonNull(in);
        this.out = Objects.requireNonNull(out);
    }

    void println(String text) {
        out.println(text);
    }

    void println() {
        out.println();
    }

    /** Reads one trimmed line. @throws InputClosedException when input has ended */
    String readLine(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            String line = in.readLine();
            if (line == null) {
                throw new InputClosedException();
            }
            return line.strip();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    String readNonBlank(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (!line.isEmpty()) {
                return line;
            }
            println("This field cannot be empty.");
        }
    }

    /** Reads a whole number between min and max inclusive. */
    int readNumber(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt);
            try {
                int number = Integer.parseInt(line);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // Not a number: fall through to the same hint as an out-of-range number.
            }
            println("Please enter a number between %d and %d.".formatted(min, max));
        }
    }

    boolean confirm(String prompt) {
        while (true) {
            String answer = readLine(prompt + " (y/n): ").toLowerCase();
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            println("Please answer y or n.");
        }
    }

    /** Reads a date as dd/MM/yyyy, or returns empty if the user enters 0. */
    Optional<LocalDate> readDateOrBack(String prompt) {
        while (true) {
            String line = readLine("%s (%s, 0 to go back): ".formatted(prompt, ConsoleFormat.DATE_PATTERN));
            if (line.equals(BACK)) {
                return Optional.empty();
            }
            try {
                return Optional.of(LocalDate.parse(line, ConsoleFormat.DATE_INPUT));
            } catch (DateTimeParseException e) {
                println("Please enter a valid date as %s, e.g. 12/01/2027.".formatted(ConsoleFormat.DATE_PATTERN));
            }
        }
    }

    /**
     * Shows the items as a numbered list and lets the user pick one,
     * or returns empty if the user enters 0 to go back.
     */
    <T> Optional<T> chooseOrBack(String title, List<T> items, Function<? super T, String> label) {
        println(title);
        for (int i = 0; i < items.size(); i++) {
            println("  %d. %s".formatted(i + 1, label.apply(items.get(i))));
        }
        println("  0. Back");
        int choice = readNumber("Choose: ", 0, items.size());
        return choice == 0 ? Optional.empty() : Optional.of(items.get(choice - 1));
    }
}
