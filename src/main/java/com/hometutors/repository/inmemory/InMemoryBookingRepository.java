package com.hometutors.repository.inmemory;

import com.hometutors.domain.Booking;
import com.hometutors.exception.BookingConflictException;
import com.hometutors.repository.BookingRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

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
        return anyMatch(booking -> booking.occupiesSlot(teacherId, date, startTime));
    }

    /** Runs under the write lock, so the slot check and the save are one atomic step. */
    @Override
    protected void checkConstraints(Booking booking) {
        if (!booking.isActive()) {
            return;
        }
        boolean slotTakenByAnother = anyMatch(other -> other.id() != booking.id()
                && other.occupiesSlot(booking.teacherId(), booking.date(), booking.startTime()));
        if (slotTakenByAnother) {
            throw new BookingConflictException(booking.teacherId(), booking.date(), booking.startTime());
        }
    }
}
