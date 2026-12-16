package com.hometutors.service;

import com.hometutors.domain.Client;
import com.hometutors.domain.Ward;

import java.util.List;
import java.util.Optional;

/**
 * Business operations for registering clients and their wards.
 */
public interface ClientService {

    /** @throws com.hometutors.exception.DuplicateEntityException if the phone number is already registered */
    Client registerClient(String fullName, String phoneNumber, String address);

    Optional<Client> findByPhoneNumber(String phoneNumber);

    /** @throws com.hometutors.exception.NotFoundException if the client does not exist */
    Ward registerWard(long clientId, String fullName, String classGrade);

    List<Ward> wardsOf(long clientId);
}
