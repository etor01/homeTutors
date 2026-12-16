package com.hometutors.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PhoneNumbersTest {

    @ParameterizedTest
    @ValueSource(strings = {"0240000001", "024 000 0001", "024-000-0001"})
    void acceptsTenDigitsStartingWithZeroIgnoringSeparators(String phoneNumber) {
        assertTrue(PhoneNumbers.isValid(phoneNumber));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "12345", "1240000001", "02400000012", "02400000ab"})
    void rejectsAnythingElse(String phoneNumber) {
        assertFalse(PhoneNumbers.isValid(phoneNumber));
    }
}
