package com.hometutors.repository.seed;

import com.hometutors.domain.Subject;
import com.hometutors.domain.Teacher;
import com.hometutors.repository.TeacherRepository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Loads the starting list of teachers: one per subject, with rates in GHS per
 * one-hour session. All names and phone numbers are made up.
 */
public final class TeacherSeedData {

    private record SeedTeacher(String fullName, String phoneNumber, Subject subject,
                               String specialisation, String ratePerSession) {
    }

    private static final List<SeedTeacher> TEACHERS = List.of(
            new SeedTeacher("Kwame Asante", "0240000001", Subject.MATHS, "Core Mathematics", "150.00"),
            new SeedTeacher("Abena Owusu", "0240000002", Subject.ENGLISH, "English Language & Literature", "130.00"),
            new SeedTeacher("Kofi Mensah", "0240000003", Subject.SCIENCE, "Integrated Science", "140.00"),
            new SeedTeacher("Efua Boateng", "0240000004", Subject.SOCIAL_STUDIES, "Social Studies", "110.00"),
            new SeedTeacher("Yaw Darko", "0240000005", Subject.CREATIVE_ARTS, "Creative Arts & Design", "100.00"),
            new SeedTeacher("Akosua Frimpong", "0240000006", Subject.GHANAIAN_LANGUAGE, "Twi", "100.00"),
            new SeedTeacher("Selorm Agbeko", "0240000007", Subject.COMPUTING, "Computing & ICT", "160.00"));

    private TeacherSeedData() {
    }

    /**
     * Adds the seed teachers when the repository is empty. Does nothing if
     * teachers already exist, so calling it twice never creates duplicates.
     */
    public static void seed(TeacherRepository repository) {
        if (repository.count() > 0) {
            return;
        }
        TEACHERS.forEach(seed -> repository.save(new Teacher(
                repository.nextId(),
                seed.fullName(),
                seed.phoneNumber(),
                seed.subject(),
                seed.specialisation(),
                new BigDecimal(seed.ratePerSession()))));
    }
}
