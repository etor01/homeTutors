package com.hometutors.repository.inmemory;

import com.hometutors.domain.Booking;
import com.hometutors.exception.BookingConflictException;
import com.hometutors.repository.BookingRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Predicate;

public final class InMemoryBookingRepository extends InMemoryCrudRepository<Booking> implements BookingRepository {

    @Override
    public List<Booking> findByTeacherId(long teacherId) {
        return findWhere(booking -> booking.teacherId() == teacherId);
    }

    @Override
    public List<Booking> findByClientId(long clientId) {
        return findWhere(booking -> booking.clientId() == clientId);
    }

    @Override
    public List<Booking> findByWardId(long wardId) {
        return findWhere(booking -> booking.wardId() == wardId);
    }

    @Override
    public boolean existsActiveForTeacherAt(long teacherId, LocalDate date, LocalTime startTime) {
        return anyMatch(booking -> booking.occupiesTeacherSlot(teacherId, date, startTime));
    }

    /** Runs under the write lock, so the slot checks and the save are one atomic step. */
    @Override
    protected void checkConstraints(Booking booking) {
        if (!booking.isActive()) {
            return;
        }
        LocalDate date = booking.date();
        LocalTime startTime = booking.startTime();
        if (anyOtherMatch(booking, other -> other.occupiesTeacherSlot(booking.teacherId(), date, startTime))) {
            throw BookingConflictException.teacherAlreadyBooked(booking.teacherId(), date, startTime);
        }
        if (anyOtherMatch(booking, other -> other.occupiesWardSlot(booking.wardId(), date, startTime))) {
            throw BookingConflictException.wardAlreadyBooked(booking.wardId(), date, startTime);
        }
    }

    private boolean anyOtherMatch(Booking booking, Predicate<Booking> condition) {
        return anyMatch(other -> other.id() != booking.id() && condition.test(other));
    }
}
