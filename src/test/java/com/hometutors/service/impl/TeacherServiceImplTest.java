package com.hometutors.service.impl;

import com.hometutors.domain.Subject;
import com.hometutors.domain.Teacher;
import com.hometutors.exception.NotFoundException;
import com.hometutors.exception.ValidationException;
import com.hometutors.repository.inmemory.InMemoryTeacherRepository;
import com.hometutors.repository.seed.TeacherSeedData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TeacherServiceImplTest {

    private TeacherServiceImpl service;

    @BeforeEach
    void setUp() {
        InMemoryTeacherRepository repository = new InMemoryTeacherRepository();
        TeacherSeedData.seed(repository);
        service = new TeacherServiceImpl(repository);
    }

    @Test
    void listAllReturnsEverySeededTeacher() {
        assertEquals(Subject.values().length, service.listAll().size());
    }

    @Test
    void findBySubjectReturnsTheMatchingTeacher() {
        List<Teacher> computing = service.findBySubject(Subject.COMPUTING);

        assertEquals(1, computing.size());
        assertEquals(Subject.COMPUTING, computing.getFirst().subject());
    }

    @Test
    void findBySubjectRejectsMissingSubject() {
        assertThrows(ValidationException.class, () -> service.findBySubject(null));
    }

    @Test
    void getByIdReturnsTeacherOrThrowsNotFound() {
        Teacher first = service.listAll().getFirst();

        assertEquals(first, service.getById(first.id()));
        assertThrows(NotFoundException.class, () -> service.getById(999));
    }
}
