package com.hometutors.service.impl;

import com.hometutors.domain.Subject;
import com.hometutors.domain.Teacher;
import com.hometutors.repository.TeacherRepository;
import com.hometutors.service.TeacherService;

import java.util.List;
import java.util.Objects;

/**
 * Boilerplate: dependencies are wired; the business logic comes in the next iteration.
 */
public final class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;

    public TeacherServiceImpl(TeacherRepository teacherRepository) {
        this.teacherRepository = Objects.requireNonNull(teacherRepository);
    }

    @Override
    public List<Teacher> listAll() {
        throw NotYetImplemented.forOperation("TeacherService.listAll");
    }

    @Override
    public List<Teacher> findBySubject(Subject subject) {
        throw NotYetImplemented.forOperation("TeacherService.findBySubject");
    }

    @Override
    public Teacher getById(long teacherId) {
        throw NotYetImplemented.forOperation("TeacherService.getById");
    }
}
