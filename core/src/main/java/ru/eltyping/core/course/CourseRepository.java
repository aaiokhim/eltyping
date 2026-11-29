package ru.eltyping.core.course;

import java.util.List;
import java.util.Optional;

public interface CourseRepository {

    List<Lesson> findAll();

    Optional<Lesson> findById(String id);
}
