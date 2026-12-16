package com.hometutors.ui.console;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleIOTest {

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    private ConsoleIO ioWithInput(String... lines) {
        String input = String.join(System.lineSeparator(), lines) + System.lineSeparator();
        return new ConsoleIO(new BufferedReader(new StringReader(input)),
                new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    private String output() {
        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    void readNumberRepromptsUntilInRange() {
        ConsoleIO io = ioWithInput("abc", "9", "2");

        assertEquals(2, io.readNumber("Pick: ", 0, 3));
        assertTrue(output().contains("Please enter a number between 0 and 3."));
    }

    @Test
    void readNonBlankRepromptsOnEmptyInput() {
        ConsoleIO io = ioWithInput("", "   ", "  Ama Quaye  ");

        assertEquals("Ama Quaye", io.readNonBlank("Name: "));
        assertTrue(output().contains("This field cannot be empty."));
    }

    @Test
    void confirmAcceptsYesAndNoInEitherCase() {
        ConsoleIO io = ioWithInput("maybe", "Y", "no");

        assertTrue(io.confirm("Continue"));
        assertFalse(io.confirm("Continue"));
        assertTrue(output().contains("Please answer y or n."));
    }

    @Test
    void readDateParsesDayMonthYearAndRejectsImpossibleDates() {
        ConsoleIO io = ioWithInput("2027-01-12", "31/02/2027", "12/01/2027");

        assertEquals(Optional.of(LocalDate.of(2027, 1, 12)), io.readDateOrBack("Date"));
        assertTrue(output().contains("Please enter a valid date as dd/MM/yyyy"));
    }

    @Test
    void readDateReturnsEmptyWhenUserGoesBack() {
        assertTrue(ioWithInput("0").readDateOrBack("Date").isEmpty());
    }

    @Test
    void chooseOrBackReturnsTheChosenItemOrEmpty() {
        ConsoleIO io = ioWithInput("2", "0");
        List<String> items = List.of("Maths", "English");

        assertEquals(Optional.of("English"), io.chooseOrBack("Subjects:", items, item -> item));
        assertTrue(io.chooseOrBack("Subjects:", items, item -> item).isEmpty());
        assertTrue(output().contains("  2. English"));
    }

    @Test
    void readLineThrowsWhenInputHasEnded() {
        ConsoleIO io = new ConsoleIO(new BufferedReader(new StringReader("")),
                new PrintStream(output, true, StandardCharsets.UTF_8));

        assertThrows(InputClosedException.class, () -> io.readLine("Anything: "));
    }
}
