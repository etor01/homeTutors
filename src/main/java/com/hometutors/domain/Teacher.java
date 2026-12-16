package com.hometutors.domain;

import java.math.BigDecimal;

/**
 * A home tutor who teaches one subject for a flat fee per one-hour session.
 *
 * @param id             unique identifier
 * @param fullName       teacher's full name
 * @param phoneNumber    10-digit Ghanaian phone number, stored without spaces
 * @param subject        the subject taught
 * @param specialisation what exactly is taught within the subject, e.g. "Twi" for Ghanaian Language
 * @param ratePerSession fee in Ghana cedis (GHS) per session, rounded to 2 decimal places
 */
public record Teacher(
        long id,
        String fullName,
        String phoneNumber,
        Subject subject,
        String specialisation,
        BigDecimal ratePerSession) implements Identifiable {

    public Teacher {
        DomainValidation.requirePositiveId(id, "Teacher id");
        fullName = DomainValidation.requireNonBlank(fullName, "Teacher name");
        phoneNumber = DomainValidation.requireValidPhone(phoneNumber);
        DomainValidation.requireNonNull(subject, "Subject");
        specialisation = DomainValidation.requireNonBlank(specialisation, "Specialisation");
        ratePerSession = DomainValidation.requirePositiveAmount(ratePerSession, "Rate per session");
    }
}
