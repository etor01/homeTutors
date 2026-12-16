package com.hometutors.domain;

import com.hometutors.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TeacherTest {

    @Test
    void normalisesPhoneNumberNameAndRate() {
        Teacher teacher = new Teacher(1, "  Kwame Asante ", "024 000 0001", Subject.MATHS,
                "Core Mathematics", new BigDecimal("150"));

        assertEquals("Kwame Asante", teacher.fullName());
        assertEquals("0240000001", teacher.phoneNumber());
        assertEquals(new BigDecimal("150.00"), teacher.ratePerSession());
    }

    @Test
    void rejectsNonPositiveRate() {
        assertThrows(ValidationException.class, () -> new Teacher(1, "Kwame Asante", "0240000001",
                Subject.MATHS, "Core Mathematics", BigDecimal.ZERO));
    }

    @Test
    void rejectsInvalidPhoneNumber() {
        assertThrows(ValidationException.class, () -> new Teacher(1, "Kwame Asante", "12345",
                Subject.MATHS, "Core Mathematics", BigDecimal.TEN));
    }

    @Test
    void rejectsBlankNameAndMissingSubject() {
        assertThrows(ValidationException.class, () -> new Teacher(1, " ", "0240000001",
                Subject.MATHS, "Core Mathematics", BigDecimal.TEN));
        assertThrows(ValidationException.class, () -> new Teacher(1, "Kwame Asante", "0240000001",
                null, "Core Mathematics", BigDecimal.TEN));
    }

    @Test
    void rejectsNonPositiveId() {
        assertThrows(ValidationException.class, () -> new Teacher(0, "Kwame Asante", "0240000001",
                Subject.MATHS, "Core Mathematics", BigDecimal.TEN));
    }
}
