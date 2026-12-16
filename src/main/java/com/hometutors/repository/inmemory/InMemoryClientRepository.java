package com.hometutors.repository.inmemory;

import com.hometutors.domain.Client;
import com.hometutors.domain.PhoneNumbers;
import com.hometutors.exception.DuplicateEntityException;
import com.hometutors.repository.ClientRepository;

import java.util.Optional;

public final class InMemoryClientRepository extends InMemoryCrudRepository<Client> implements ClientRepository {

    @Override
    public Optional<Client> findByPhoneNumber(String phoneNumber) {
        String normalised = PhoneNumbers.normalise(phoneNumber);
        return findWhere(client -> client.phoneNumber().equals(normalised)).stream().findFirst();
    }

    @Override
    protected void checkConstraints(Client client) {
        boolean phoneTakenByAnother = anyMatch(other ->
                other.id() != client.id() && other.phoneNumber().equals(client.phoneNumber()));
        if (phoneTakenByAnother) {
            throw new DuplicateEntityException(
                    "A client with phone number %s is already registered".formatted(client.phoneNumber()));
        }
    }
}
