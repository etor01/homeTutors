package com.hometutors.repository;

import com.hometutors.domain.Subject;
import com.hometutors.domain.Teacher;

import java.util.List;

public interface TeacherRepository extends CrudRepository<Teacher> {

    List<Teacher> findBySubject(Subject subject);
}
