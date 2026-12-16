package com.hometutors.service;

import com.hometutors.domain.Client;
import com.hometutors.domain.Ward;

import java.util.List;
import java.util.Optional;

/**
 * Business operations for registering clients and their wards.
 */
public interface ClientService {

    /**
     * @throws com.hometutors.exception.ValidationException      if any detail is missing or invalid
     * @throws com.hometutors.exception.DuplicateEntityException if the phone number is already registered
     */
    Client registerClient(String fullName, String phoneNumber, String address);

    /** Returns empty when no client has this number, or when the number is blank. */
    Optional<Client> findByPhoneNumber(String phoneNumber);

    /**
     * @throws com.hometutors.exception.NotFoundException   if the client does not exist
     * @throws com.hometutors.exception.ValidationException if any detail is missing
     */
    Ward registerWard(long clientId, String fullName, String classGrade);

    /** @throws com.hometutors.exception.NotFoundException if the client does not exist */
    List<Ward> wardsOf(long clientId);
}
