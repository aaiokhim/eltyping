package ru.eltyping.core.course;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Курсы и уроки в памяти. Проверяет связи при создании: курс урока существует, id и порядок не повторяются. */
public final class InMemoryCourseRepository implements CourseRepository {

    private final Map<String, Course> courses = new LinkedHashMap<>();
    private final Map<String, Lesson> lessons = new LinkedHashMap<>();

    public InMemoryCourseRepository(Collection<Course> initialCourses, Collection<Lesson> initialLessons) {
        for (Course course : initialCourses) {
            if (courses.putIfAbsent(course.id(), course) != null) {
                throw new IllegalArgumentException("Duplicate course ID: " + course.id());
            }
        }
        Set<String> orders = new HashSet<>();
        for (Lesson lesson : initialLessons) {
            if (!courses.containsKey(lesson.courseId())) {
                throw new IllegalArgumentException(
                    "Lesson " + lesson.id() + " refers to unknown course " + lesson.courseId());
            }
            if (lessons.putIfAbsent(lesson.id(), lesson) != null) {
                throw new IllegalArgumentException("Duplicate lesson ID: " + lesson.id());
            }
            if (!orders.add(lesson.courseId() + "#" + lesson.order())) {
                throw new IllegalArgumentException(
                    "Duplicate order " + lesson.order() + " in course " + lesson.courseId());
            }
        }
    }

    @Override
    public List<Course> findCourses() {
        return List.copyOf(courses.values());
    }

    @Override
    public Optional<Course> findCourseById(String courseId) {
        Objects.requireNonNull(courseId, "courseId");
        return Optional.ofNullable(courses.get(courseId));
    }

    @Override
    public List<Lesson> findLessons(String courseId) {
        Objects.requireNonNull(courseId, "courseId");
        return lessons.values().stream()
            .filter(l -> l.courseId().equals(courseId))
            .sorted(Comparator.comparingInt(Lesson::order))
            .toList();
    }

    @Override
    public Optional<Lesson> findLessonById(String lessonId) {
        Objects.requireNonNull(lessonId, "lessonId");
        return Optional.ofNullable(lessons.get(lessonId));
    }
}
