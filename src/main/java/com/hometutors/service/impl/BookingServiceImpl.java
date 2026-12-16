package com.hometutors.service.impl;

import com.hometutors.domain.Booking;
import com.hometutors.domain.BookingStatus;
import com.hometutors.domain.Teacher;
import com.hometutors.domain.Ward;
import com.hometutors.exception.NotFoundException;
import com.hometutors.exception.ValidationException;
import com.hometutors.repository.BookingRepository;
import com.hometutors.repository.ClientRepository;
import com.hometutors.repository.TeacherRepository;
import com.hometutors.repository.WardRepository;
import com.hometutors.service.BookingPolicy;
import com.hometutors.service.BookingService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

public final class BookingServiceImpl implements BookingService {

    private static final BigDecimal ZERO_GHS = new BigDecimal("0.00");

    private final BookingRepository bookingRepository;
    private final ClientRepository clientRepository;
    private final WardRepository wardRepository;
    private final TeacherRepository teacherRepository;
    private final BookingPolicy bookingPolicy;

    public BookingServiceImpl(BookingRepository bookingRepository,
                              ClientRepository clientRepository,
                              WardRepository wardRepository,
                              TeacherRepository teacherRepository,
                              BookingPolicy bookingPolicy) {
        this.bookingRepository = Objects.requireNonNull(bookingRepository);
        this.clientRepository = Objects.requireNonNull(clientRepository);
        this.wardRepository = Objects.requireNonNull(wardRepository);
        this.teacherRepository = Objects.requireNonNull(teacherRepository);
        this.bookingPolicy = Objects.requireNonNull(bookingPolicy);
    }

    /**
     * The subject and fee come from the teacher, so a client can't book a subject
     * the teacher doesn't teach, and later rate changes don't alter this booking.
     * Teacher and ward clashes are rejected atomically by the repository on save.
     */
    @Override
    public Booking book(long clientId, long wardId, long teacherId, LocalDate date, LocalTime startTime) {
        requireClientExists(clientId);
        Ward ward = wardRepository.findById(wardId)
                .orElseThrow(() -> new NotFoundException("Ward", wardId));
        if (ward.clientId() != clientId) {
            throw new ValidationException(
                    "Ward %d is not registered under client %d".formatted(wardId, clientId));
        }
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new NotFoundException("Teacher", teacherId));
        bookingPolicy.checkCanBook(date, startTime);

        Booking booking = new Booking(bookingRepository.nextId(), clientId, wardId, teacherId,
                teacher.subject(), date, startTime, teacher.ratePerSession(), BookingStatus.CONFIRMED);
        return bookingRepository.save(booking);
    }

    @Override
    public Booking cancel(long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking", bookingId));
        bookingPolicy.checkCanCancel(booking);
        return bookingRepository.save(booking.cancel());
    }

    @Override
    public List<Booking> bookingsForClient(long clientId) {
        requireClientExists(clientId);
        return bookingRepository.findByClientId(clientId);
    }

    @Override
    public List<LocalTime> availableSlots(long teacherId, LocalDate date) {
        if (!teacherRepository.existsById(teacherId)) {
            throw new NotFoundException("Teacher", teacherId);
        }
        if (date == null) {
            throw new ValidationException("Date is required");
        }
        return bookingPolicy.sessionStartTimes().stream()
                .filter(startTime -> bookingPolicy.hasNotStarted(date, startTime))
                .filter(startTime -> !bookingRepository.existsActiveForTeacherAt(teacherId, date, startTime))
                .toList();
    }

    @Override
    public List<Booking> upcomingBookingsForClient(long clientId) {
        return bookingsForClient(clientId).stream()
                .filter(bookingPolicy::isUpcoming)
                .toList();
    }

    @Override
    public BigDecimal upcomingFeesTotal(long clientId) {
        return upcomingBookingsForClient(clientId).stream()
                .map(Booking::fee)
                .reduce(ZERO_GHS, BigDecimal::add);
    }

    private void requireClientExists(long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new NotFoundException("Client", clientId);
        }
    }
}
