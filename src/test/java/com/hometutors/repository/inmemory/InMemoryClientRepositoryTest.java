package com.hometutors.repository.inmemory;

import com.hometutors.domain.Client;
import com.hometutors.exception.DuplicateEntityException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryClientRepositoryTest {

    private static final String PHONE = "0550000001";

    private InMemoryClientRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryClientRepository();
    }

    private Client newClient(String phoneNumber) {
        return new Client(repository.nextId(), "Esi Quaye", phoneNumber, "East Legon, Accra");
    }

    @Test
    void findByPhoneNumberIgnoresSpacesAndDashes() {
        Client saved = repository.save(newClient(PHONE));

        assertEquals(saved, repository.findByPhoneNumber("055 000-0001").orElseThrow());
    }

    @Test
    void findByPhoneNumberReturnsEmptyWhenUnknown() {
        assertTrue(repository.findByPhoneNumber("0559999999").isEmpty());
    }

    @Test
    void rejectsSecondClientWithSamePhoneNumber() {
        repository.save(newClient(PHONE));

        assertThrows(DuplicateEntityException.class, () -> repository.save(newClient(PHONE)));
        assertEquals(1, repository.count());
    }

    @Test
    void updatingAClientKeepsItsOwnPhoneNumber() {
        Client saved = repository.save(newClient(PHONE));
        Client moved = new Client(saved.id(), saved.fullName(), saved.phoneNumber(), "Tema Community 25");

        assertDoesNotThrow(() -> repository.save(moved));
        assertEquals("Tema Community 25", repository.findById(saved.id()).orElseThrow().address());
    }
}
