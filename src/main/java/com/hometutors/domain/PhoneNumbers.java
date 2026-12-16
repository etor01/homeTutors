package com.hometutors.domain;

/**
 * Single source of truth for how phone numbers are normalised, so that stored
 * numbers and numbers typed in for a lookup are always compared the same way.
 */
public final class PhoneNumbers {

    private static final String SEPARATORS = "[\\s-]";

    private PhoneNumbers() {
    }

    /** Removes spaces and dashes, e.g. "024 000-0001" becomes "0240000001". */
    public static String normalise(String phoneNumber) {
        return phoneNumber.replaceAll(SEPARATORS, "");
    }
}
