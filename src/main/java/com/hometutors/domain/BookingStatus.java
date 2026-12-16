package com.hometutors.domain;

/**
 * Lifecycle state of a booking. Only CONFIRMED bookings occupy a teacher's time slot.
 */
public enum BookingStatus {
    CONFIRMED,
    CANCELLED
}
