package com.hometutors.domain;

import com.hometutors.exception.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Shared guard clauses for domain records. Keeps invariant checks in one place
 * instead of repeating them in every constructor.
 */
final class DomainValidation {

    static final int MONEY_SCALE = 2;

    private DomainValidation() {
    }

    static long requirePositiveId(long id, String fieldName) {
        if (id <= 0) {
            throw new ValidationException(fieldName + " must be a positive number");
        }
        return id;
    }

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " must not be blank");
        }
        return value.strip();
    }

    static <T> T requireNonNull(T value, String fieldName) {
        if (value == null) {
            throw new ValidationException(fieldName + " is required");
        }
        return value;
    }

    /** Accepts spaces or dashes for readability and stores the digits only. */
    static String requireValidPhone(String phoneNumber) {
        String nonBlank = requireNonBlank(phoneNumber, "Phone number");
        if (!PhoneNumbers.isValid(nonBlank)) {
            throw new ValidationException("Phone number must be " + PhoneNumbers.FORMAT_HINT);
        }
        return PhoneNumbers.normalise(nonBlank);
    }

    static BigDecimal requirePositiveAmount(BigDecimal amount, String fieldName) {
        requireNonNull(amount, fieldName);
        if (amount.signum() <= 0) {
            throw new ValidationException(fieldName + " must be greater than zero");
        }
        return amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
