package com.hometutors.repository.inmemory;

import com.hometutors.domain.Ward;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryWardRepositoryTest {

    private InMemoryWardRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryWardRepository();
    }

    private Ward newWard(long clientId, String fullName) {
        return repository.save(new Ward(repository.nextId(), clientId, fullName, "JHS 2"));
    }

    @Test
    void findByClientIdReturnsOnlyThatClientsWards() {
        Ward ama = newWard(1, "Ama Quaye");
        Ward kojo = newWard(1, "Kojo Quaye");
        newWard(2, "Yaa Tetteh");

        assertEquals(List.of(ama, kojo), repository.findByClientId(1));
    }

    @Test
    void findByClientIdReturnsEmptyListForClientWithoutWards() {
        assertTrue(repository.findByClientId(42).isEmpty());
    }
}
