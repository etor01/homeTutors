package com.hometutors.domain;

import com.hometutors.exception.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

/**
 * Shared guard clauses for domain records. Keeps invariant checks in one place
 * instead of repeating them in every constructor.
 */
final class DomainValidation {

    static final int MONEY_SCALE = 2;

    /** Ghanaian local mobile format: a leading 0 followed by nine digits, e.g. 0240000001. */
    private static final Pattern PHONE_PATTERN = Pattern.compile("0\\d{9}");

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
        String normalised = requireNonBlank(phoneNumber, "Phone number").replaceAll("[\\s-]", "");
        if (!PHONE_PATTERN.matcher(normalised).matches()) {
            throw new ValidationException("Phone number must be 10 digits starting with 0, e.g. 0240000001");
        }
        return normalised;
    }

    static BigDecimal requirePositiveAmount(BigDecimal amount, String fieldName) {
        requireNonNull(amount, fieldName);
        if (amount.signum() <= 0) {
            throw new ValidationException(fieldName + " must be greater than zero");
        }
        return amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
