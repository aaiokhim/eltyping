package ru.eltyping.core.course;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryCourseRepository
    implements CourseRepository {

    private final Map<String, Lesson> lessons =
        new LinkedHashMap<>();

    public InMemoryCourseRepository(
        Collection<Lesson> initialLessons
    ) {
        for (Lesson lesson : initialLessons) {
            if (lessons.putIfAbsent(
                lesson.id(), lesson) != null) {
                throw new IllegalArgumentException(
                    "Duplicate lesson ID: " + lesson.id()
                );
            }
        }
    }

    @Override
    public List<Lesson> findAll() {
        return List.copyOf(lessons.values());
    }

    @Override
    public Optional<Lesson> findById(String id) {
        return Optional.ofNullable(lessons.get(id));
    }
}
