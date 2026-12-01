package ru.eltyping.core.course;

import java.util.List;
import java.util.Optional;

/** Курсы и уроки. Экраны «Мои курсы», «Курс: список уроков», «Перед упражнением». */
public interface CourseRepository {

    /** Все курсы. */
    List<Course> findCourses();

    Optional<Course> findCourseById(String courseId);

    /** Уроки курса в порядке {@link Lesson#order()}. Пустой список, если курса нет. */
    List<Lesson> findLessons(String courseId);

    Optional<Lesson> findLessonById(String lessonId);
}
