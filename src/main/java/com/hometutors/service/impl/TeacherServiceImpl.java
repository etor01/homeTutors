package com.hometutors.service.impl;

import com.hometutors.domain.Subject;
import com.hometutors.domain.Teacher;
import com.hometutors.exception.NotFoundException;
import com.hometutors.exception.ValidationException;
import com.hometutors.repository.TeacherRepository;
import com.hometutors.service.TeacherService;

import java.util.List;
import java.util.Objects;

public final class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;

    public TeacherServiceImpl(TeacherRepository teacherRepository) {
        this.teacherRepository = Objects.requireNonNull(teacherRepository);
    }

    @Override
    public List<Teacher> listAll() {
        return teacherRepository.findAll();
    }

    @Override
    public List<Teacher> findBySubject(Subject subject) {
        if (subject == null) {
            throw new ValidationException("Subject is required");
        }
        return teacherRepository.findBySubject(subject);
    }

    @Override
    public Teacher getById(long teacherId) {
        return teacherRepository.findById(teacherId)
                .orElseThrow(() -> new NotFoundException("Teacher", teacherId));
    }
}
