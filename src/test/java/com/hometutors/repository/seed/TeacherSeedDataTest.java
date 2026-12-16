package com.hometutors.repository.seed;

import com.hometutors.domain.Subject;
import com.hometutors.domain.Teacher;
import com.hometutors.repository.inmemory.InMemoryTeacherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TeacherSeedDataTest {

    private InMemoryTeacherRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTeacherRepository();
    }

    @Test
    void seedsExactlyOneTeacherForEverySubject() {
        TeacherSeedData.seed(repository);

        assertEquals(Subject.values().length, repository.count());
        Arrays.stream(Subject.values())
                .forEach(subject -> assertEquals(1, repository.findBySubject(subject).size(),
                        () -> "Expected one teacher for " + subject));
    }

    @Test
    void ghanaianLanguageTeacherTeachesTwi() {
        TeacherSeedData.seed(repository);

        Teacher teacher = repository.findBySubject(Subject.GHANAIAN_LANGUAGE).getFirst();
        assertEquals("Twi", teacher.specialisation());
    }

    @Test
    void seedingTwiceDoesNotCreateDuplicates() {
        TeacherSeedData.seed(repository);
        TeacherSeedData.seed(repository);

        assertEquals(Subject.values().length, repository.count());
    }

    @Test
    void seededTeachersHaveUniquePhoneNumbers() {
        TeacherSeedData.seed(repository);

        Set<String> phoneNumbers = repository.findAll().stream()
                .map(Teacher::phoneNumber)
                .collect(Collectors.toSet());
        assertEquals(repository.count(), phoneNumbers.size());
    }
}
