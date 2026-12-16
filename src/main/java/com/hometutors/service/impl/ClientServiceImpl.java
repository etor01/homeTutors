package com.hometutors.service.impl;

import com.hometutors.domain.Client;
import com.hometutors.domain.Ward;
import com.hometutors.exception.NotFoundException;
import com.hometutors.repository.ClientRepository;
import com.hometutors.repository.WardRepository;
import com.hometutors.service.ClientService;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final WardRepository wardRepository;

    public ClientServiceImpl(ClientRepository clientRepository, WardRepository wardRepository) {
        this.clientRepository = Objects.requireNonNull(clientRepository);
        this.wardRepository = Objects.requireNonNull(wardRepository);
    }

    /** The repository enforces unique phone numbers atomically, so no separate check is needed here. */
    @Override
    public Client registerClient(String fullName, String phoneNumber, String address) {
        return clientRepository.save(new Client(clientRepository.nextId(), fullName, phoneNumber, address));
    }

    @Override
    public Optional<Client> findByPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            return Optional.empty();
        }
        return clientRepository.findByPhoneNumber(phoneNumber);
    }

    @Override
    public Ward registerWard(long clientId, String fullName, String classGrade) {
        requireClientExists(clientId);
        return wardRepository.save(new Ward(wardRepository.nextId(), clientId, fullName, classGrade));
    }

    @Override
    public List<Ward> wardsOf(long clientId) {
        requireClientExists(clientId);
        return wardRepository.findByClientId(clientId);
    }

    private void requireClientExists(long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new NotFoundException("Client", clientId);
        }
    }
}
