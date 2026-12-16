package com.hometutors.repository.inmemory;

import com.hometutors.domain.Subject;
import com.hometutors.domain.Teacher;
import com.hometutors.repository.TeacherRepository;

import java.util.List;

public final class InMemoryTeacherRepository extends InMemoryCrudRepository<Teacher> implements TeacherRepository {

    @Override
    public List<Teacher> findBySubject(Subject subject) {
        return findWhere(teacher -> teacher.subject() == subject);
    }
}
