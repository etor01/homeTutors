package com.hometutors.repository;

import com.hometutors.domain.Client;

import java.util.Optional;

/**
 * Stores clients. Phone numbers are unique: saving a second client with a
 * phone number that is already registered throws a DuplicateEntityException.
 */
public interface ClientRepository extends CrudRepository<Client> {

    /** Looks up a client by phone number; spaces and dashes in the input are ignored. */
    Optional<Client> findByPhoneNumber(String phoneNumber);
}
