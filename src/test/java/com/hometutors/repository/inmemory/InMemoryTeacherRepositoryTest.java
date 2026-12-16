package com.hometutors.repository.inmemory;

import com.hometutors.domain.Subject;
import com.hometutors.domain.Teacher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryTeacherRepositoryTest {

    private InMemoryTeacherRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTeacherRepository();
    }

    private Teacher newTeacher(Subject subject, String phoneNumber) {
        return new Teacher(repository.nextId(), "Test Teacher", phoneNumber, subject, "General", BigDecimal.TEN);
    }

    @Test
    void savedTeacherCanBeFoundById() {
        Teacher saved = repository.save(newTeacher(Subject.MATHS, "0200000001"));

        assertEquals(saved, repository.findById(saved.id()).orElseThrow());
        assertTrue(repository.existsById(saved.id()));
    }

    @Test
    void findByIdReturnsEmptyForUnknownId() {
        assertTrue(repository.findById(99).isEmpty());
    }

    @Test
    void saveWithExistingIdReplacesTheTeacher() {
        Teacher original = repository.save(newTeacher(Subject.MATHS, "0200000001"));
        Teacher updated = new Teacher(original.id(), "Renamed Teacher", original.phoneNumber(),
                original.subject(), original.specialisation(), new BigDecimal("200"));

        repository.save(updated);

        assertEquals(1, repository.count());
        assertEquals("Renamed Teacher", repository.findById(original.id()).orElseThrow().fullName());
    }

    @Test
    void findAllIsOrderedByIdAndUnmodifiable() {
        Teacher first = repository.save(newTeacher(Subject.MATHS, "0200000001"));
        Teacher second = repository.save(newTeacher(Subject.ENGLISH, "0200000002"));

        List<Teacher> all = repository.findAll();

        assertEquals(List.of(first, second), all);
        assertThrows(UnsupportedOperationException.class, () -> all.add(first));
    }

    @Test
    void findBySubjectReturnsOnlyMatchingTeachers() {
        Teacher maths = repository.save(newTeacher(Subject.MATHS, "0200000001"));
        repository.save(newTeacher(Subject.ENGLISH, "0200000002"));

        assertEquals(List.of(maths), repository.findBySubject(Subject.MATHS));
        assertTrue(repository.findBySubject(Subject.COMPUTING).isEmpty());
    }

    @Test
    void deleteByIdRemovesTeacherAndReportsWhetherAnythingWasRemoved() {
        Teacher saved = repository.save(newTeacher(Subject.MATHS, "0200000001"));

        assertTrue(repository.deleteById(saved.id()));
        assertFalse(repository.existsById(saved.id()));
        assertFalse(repository.deleteById(saved.id()));
    }

    @Test
    void nextIdNeverReusesAnIdSavedExplicitly() {
        repository.save(new Teacher(50, "Test Teacher", "0200000001", Subject.MATHS, "General", BigDecimal.TEN));

        assertTrue(repository.nextId() > 50);
    }
}
