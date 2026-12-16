package com.hometutors.service.impl;

import com.hometutors.domain.Client;
import com.hometutors.domain.Ward;
import com.hometutors.repository.ClientRepository;
import com.hometutors.repository.WardRepository;
import com.hometutors.service.ClientService;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Boilerplate: dependencies are wired; the business logic comes in the next iteration.
 */
public final class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final WardRepository wardRepository;

    public ClientServiceImpl(ClientRepository clientRepository, WardRepository wardRepository) {
        this.clientRepository = Objects.requireNonNull(clientRepository);
        this.wardRepository = Objects.requireNonNull(wardRepository);
    }

    @Override
    public Client registerClient(String fullName, String phoneNumber, String address) {
        throw NotYetImplemented.forOperation("ClientService.registerClient");
    }

    @Override
    public Optional<Client> findByPhoneNumber(String phoneNumber) {
        throw NotYetImplemented.forOperation("ClientService.findByPhoneNumber");
    }

    @Override
    public Ward registerWard(long clientId, String fullName, String classGrade) {
        throw NotYetImplemented.forOperation("ClientService.registerWard");
    }

    @Override
    public List<Ward> wardsOf(long clientId) {
        throw NotYetImplemented.forOperation("ClientService.wardsOf");
    }
}
