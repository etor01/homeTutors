package com.hometutors.ui.console;

import com.hometutors.domain.Booking;
import com.hometutors.domain.Client;
import com.hometutors.domain.Teacher;
import com.hometutors.domain.Ward;
import com.hometutors.exception.BookingConflictException;
import com.hometutors.service.BookingService;
import com.hometutors.service.ClientService;
import com.hometutors.service.TeacherService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Guides a client through booking: ward, teacher, date, free slot, then confirmation.
 * Entering 0 at any step goes back.
 */
final class BookingFlow {

    private final ConsoleIO io;
    private final ClientService clientService;
    private final TeacherService teacherService;
    private final BookingService bookingService;

    BookingFlow(ConsoleIO io, ClientService clientService, TeacherService teacherService,
                BookingService bookingService) {
        this.io = Objects.requireNonNull(io);
        this.clientService = Objects.requireNonNull(clientService);
        this.teacherService = Objects.requireNonNull(teacherService);
        this.bookingService = Objects.requireNonNull(bookingService);
    }

    void run(Client client) {
        List<Ward> wards = clientService.wardsOf(client.id());
        if (wards.isEmpty()) {
            io.println("You have no wards yet. Please add a ward first.");
            return;
        }
        Optional<Ward> ward = io.chooseOrBack("Which ward is the session for?", wards,
                w -> "%s (%s)".formatted(w.fullName(), w.classGrade()));
        if (ward.isEmpty()) {
            return;
        }
        Optional<Teacher> teacher = io.chooseOrBack(
                "Choose a teacher:", teacherService.listAll(), ConsoleFormat::teacher);
        if (teacher.isEmpty()) {
            return;
        }
        chooseSlotAndBook(client, ward.get(), teacher.get());
    }

    /** Keeps asking for a date and slot until a session is booked or the user goes back. */
    private void chooseSlotAndBook(Client client, Ward ward, Teacher teacher) {
        while (true) {
            Optional<LocalDate> date = io.readDateOrBack("Session date");
            if (date.isEmpty()) {
                return;
            }
            Optional<LocalTime> startTime = chooseFreeSlot(teacher, date.get());
            if (startTime.isEmpty()) {
                continue;
            }
            if (!confirm(ward, teacher, date.get(), startTime.get())) {
                io.println("No booking was made.");
                return;
            }
            try {
                Booking booking = bookingService.book(
                        client.id(), ward.id(), teacher.id(), date.get(), startTime.get());
                io.println("Booked! Your booking reference is #%d.".formatted(booking.id()));
                return;
            } catch (BookingConflictException e) {
                io.println(e.getMessage() + ". Please choose another date or time.");
            }
        }
    }

    private Optional<LocalTime> chooseFreeSlot(Teacher teacher, LocalDate date) {
        String when = ConsoleFormat.date(date);
        List<LocalTime> slots = bookingService.availableSlots(teacher.id(), date);
        if (slots.isEmpty()) {
            io.println("%s has no free slots on %s. Please try another date.".formatted(teacher.fullName(), when));
            return Optional.empty();
        }
        return io.chooseOrBack("Free slots for %s on %s:".formatted(teacher.fullName(), when),
                slots, ConsoleFormat::slot);
    }

    private boolean confirm(Ward ward, Teacher teacher, LocalDate date, LocalTime startTime) {
        io.println("Please confirm your booking:");
        io.println("  Ward:    %s (%s)".formatted(ward.fullName(), ward.classGrade()));
        io.println("  Teacher: %s, %s".formatted(teacher.fullName(), teacher.subject().displayName()));
        io.println("  When:    %s %s".formatted(ConsoleFormat.date(date), ConsoleFormat.slot(startTime)));
        io.println("  Fee:     " + ConsoleFormat.money(teacher.ratePerSession()));
        return io.confirm("Book this session");
    }
}
