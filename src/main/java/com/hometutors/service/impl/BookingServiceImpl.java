package com.hometutors.service.impl;

import com.hometutors.domain.Booking;
import com.hometutors.repository.BookingRepository;
import com.hometutors.repository.ClientRepository;
import com.hometutors.repository.TeacherRepository;
import com.hometutors.repository.WardRepository;
import com.hometutors.service.BookingService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

/**
 * Boilerplate: dependencies are wired; the business logic comes in the next iteration.
 */
public final class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final ClientRepository clientRepository;
    private final WardRepository wardRepository;
    private final TeacherRepository teacherRepository;

    public BookingServiceImpl(BookingRepository bookingRepository,
                              ClientRepository clientRepository,
                              WardRepository wardRepository,
                              TeacherRepository teacherRepository) {
        this.bookingRepository = Objects.requireNonNull(bookingRepository);
        this.clientRepository = Objects.requireNonNull(clientRepository);
        this.wardRepository = Objects.requireNonNull(wardRepository);
        this.teacherRepository = Objects.requireNonNull(teacherRepository);
    }

    @Override
    public Booking book(long clientId, long wardId, long teacherId, LocalDate date, LocalTime startTime) {
        throw NotYetImplemented.forOperation("BookingService.book");
    }

    @Override
    public Booking cancel(long bookingId) {
        throw NotYetImplemented.forOperation("BookingService.cancel");
    }

    @Override
    public List<Booking> bookingsForClient(long clientId) {
        throw NotYetImplemented.forOperation("BookingService.bookingsForClient");
    }
}
