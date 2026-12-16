package com.hometutors.service.impl;

import com.hometutors.domain.Client;
import com.hometutors.domain.Ward;
import com.hometutors.exception.DuplicateEntityException;
import com.hometutors.exception.NotFoundException;
import com.hometutors.exception.ValidationException;
import com.hometutors.repository.inmemory.InMemoryClientRepository;
import com.hometutors.repository.inmemory.InMemoryWardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientServiceImplTest {

    private static final String PHONE = "0550000001";
    private static final long UNKNOWN_CLIENT_ID = 999;

    private ClientServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ClientServiceImpl(new InMemoryClientRepository(), new InMemoryWardRepository());
    }

    private Client registerEsi() {
        return service.registerClient("Esi Quaye", PHONE, "East Legon, Accra");
    }

    @Test
    void registerClientStoresClientWithNewId() {
        Client client = registerEsi();

        assertTrue(client.id() > 0);
        assertEquals(client, service.findByPhoneNumber("055 000 0001").orElseThrow());
    }

    @Test
    void registerClientRejectsDuplicatePhoneNumber() {
        registerEsi();

        assertThrows(DuplicateEntityException.class,
                () -> service.registerClient("Another Person", "055-000-0001", "Tema"));
    }

    @Test
    void registerClientRejectsInvalidDetails() {
        assertThrows(ValidationException.class, () -> service.registerClient(" ", PHONE, "Accra"));
        assertThrows(ValidationException.class, () -> service.registerClient("Esi Quaye", "123", "Accra"));
    }

    @Test
    void findByPhoneNumberReturnsEmptyForBlankOrUnknownNumber() {
        registerEsi();

        assertTrue(service.findByPhoneNumber(null).isEmpty());
        assertTrue(service.findByPhoneNumber("  ").isEmpty());
        assertTrue(service.findByPhoneNumber("0559999999").isEmpty());
    }

    @Test
    void registerWardLinksWardToClient() {
        Client client = registerEsi();

        Ward ama = service.registerWard(client.id(), "Ama Quaye", "JHS 2");
        Ward kojo = service.registerWard(client.id(), "Kojo Quaye", "Primary 5");

        assertEquals(client.id(), ama.clientId());
        assertEquals(List.of(ama, kojo), service.wardsOf(client.id()));
    }

    @Test
    void wardOperationsRejectUnknownClient() {
        assertThrows(NotFoundException.class, () -> service.registerWard(UNKNOWN_CLIENT_ID, "Ama Quaye", "JHS 2"));
        assertThrows(NotFoundException.class, () -> service.wardsOf(UNKNOWN_CLIENT_ID));
    }

    @Test
    void registerWardRejectsMissingClassGrade() {
        Client client = registerEsi();

        assertThrows(ValidationException.class, () -> service.registerWard(client.id(), "Ama Quaye", ""));
    }
}
