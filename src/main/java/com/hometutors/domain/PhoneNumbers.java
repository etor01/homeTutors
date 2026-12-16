package com.hometutors.domain;

import java.util.regex.Pattern;

/**
 * Single source of truth for phone number rules, so that stored numbers,
 * lookups and input checks in any layer always agree.
 */
public final class PhoneNumbers {

    private static final String SEPARATORS = "[\\s-]";

    /** Ghanaian local mobile format: a leading 0 followed by nine digits, e.g. 0240000001. */
    private static final Pattern VALID_FORMAT = Pattern.compile("0\\d{9}");

    public static final String FORMAT_HINT = "10 digits starting with 0, e.g. 0240000001";

    private PhoneNumbers() {
    }

    /** Removes spaces and dashes, e.g. "024 000-0001" becomes "0240000001". */
    public static String normalise(String phoneNumber) {
        return phoneNumber.replaceAll(SEPARATORS, "");
    }

    /** True when the number, ignoring spaces and dashes, is in the valid format. */
    public static boolean isValid(String phoneNumber) {
        return phoneNumber != null && VALID_FORMAT.matcher(normalise(phoneNumber)).matches();
    }
}
