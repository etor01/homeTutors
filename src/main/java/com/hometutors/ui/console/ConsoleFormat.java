package com.hometutors.ui.console;

import com.hometutors.domain.Booking;
import com.hometutors.domain.Teacher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

/**
 * How dates, times, money, teachers and bookings are shown and entered on screen.
 * Kept in one place so every screen looks the same.
 */
final class ConsoleFormat {

    static final String DATE_PATTERN = "dd/MM/yyyy";

    /** Strict, so impossible dates such as 31/02/2027 are rejected instead of adjusted. */
    static final DateTimeFormatter DATE_INPUT = DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.UK)
            .withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter DATE_DISPLAY = DateTimeFormatter.ofPattern("EEE dd/MM/uuuu", Locale.UK);
    private static final DateTimeFormatter TIME_DISPLAY = DateTimeFormatter.ofPattern("HH:mm", Locale.UK);

    private ConsoleFormat() {
    }

    static String money(BigDecimal amount) {
        return "GHS " + amount.toPlainString();
    }

    static String date(LocalDate date) {
        return DATE_DISPLAY.format(date);
    }

    /** A one-hour session window, e.g. "16:00-17:00". */
    static String slot(LocalTime startTime) {
        return TIME_DISPLAY.format(startTime) + "-" + TIME_DISPLAY.format(startTime.plus(Booking.SESSION_DURATION));
    }

    static String teacher(Teacher teacher) {
        return "%-16s %-18s %-32s %s per session".formatted(
                teacher.fullName(),
                teacher.subject().displayName(),
                "(" + teacher.specialisation() + ")",
                money(teacher.ratePerSession()));
    }

    static String booking(Booking booking, String wardName, String teacherName) {
        return "%s %s | %s | %s with %s | %s | %s".formatted(
                date(booking.date()),
                slot(booking.startTime()),
                wardName,
                booking.subject().displayName(),
                teacherName,
                money(booking.fee()),
                booking.status());
    }
}
