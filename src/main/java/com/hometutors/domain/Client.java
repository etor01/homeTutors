package com.hometutors.domain;

/**
 * A parent or guardian who books tutors for one or more wards.
 *
 * @param id          unique identifier
 * @param fullName    client's full name
 * @param phoneNumber 10-digit Ghanaian phone number, stored without spaces; unique per client
 * @param address     where the tutoring sessions take place
 */
public record Client(long id, String fullName, String phoneNumber, String address) implements Identifiable {

    public Client {
        DomainValidation.requirePositiveId(id, "Client id");
        fullName = DomainValidation.requireNonBlank(fullName, "Client name");
        phoneNumber = DomainValidation.requireValidPhone(phoneNumber);
        address = DomainValidation.requireNonBlank(address, "Address");
    }
}
