package com.hometutors.service;

import com.hometutors.domain.Subject;
import com.hometutors.domain.Teacher;

import java.util.List;

/**
 * Business operations for browsing the available tutors.
 */
public interface TeacherService {

    List<Teacher> listAll();

    List<Teacher> findBySubject(Subject subject);

    /** @throws com.hometutors.exception.NotFoundException if no teacher has this id */
    Teacher getById(long teacherId);
}
