package ru.eltyping.core;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import ru.eltyping.core.course.Course;
import ru.eltyping.core.course.InMemoryCourseRepository;
import ru.eltyping.core.course.Lesson;
import ru.eltyping.core.course.LessonType;
import ru.eltyping.core.model.ExerciseResult;
import ru.eltyping.core.model.ExerciseState;
import ru.eltyping.core.model.ExerciseStatus;
import ru.eltyping.core.model.KeyInput;
import ru.eltyping.core.model.Modifier;

/** Общие данные для тестов ядра. */
public final class TestData {

    private TestData() {
    }

    public static Course course(String id) {
        return new Course(id, "Курс " + id, "ru", "ЙЦУКЕН", "");
    }

    public static Lesson lesson(String id, String courseId, int order, String... lines) {
        return new Lesson(id, 1, courseId, order, "Урок " + id, "ru", "ЙЦУКЕН", LessonType.LETTERS,
            List.of(), null, new Lesson.Instructions("Для ребёнка", "Для взрослого"), List.of(lines));
    }

    public static InMemoryCourseRepository repository(Lesson... lessons) {
        return new InMemoryCourseRepository(List.of(course("course-1")), List.of(lessons));
    }

    public static ExerciseState state(int position, int errors, ExerciseStatus status) {
        return new ExerciseState(UUID.randomUUID(), "lesson-1", 1, 0, 1, "фыва олдж",
            position, position, 9, errors, 0, status);
    }

    public static ExerciseResult result(String lessonId, int correct, int errors, long millis, Instant at) {
        return new ExerciseResult(UUID.randomUUID(), lessonId, 1, "course-1", correct, errors, millis, at, List.of());
    }

    public static KeyInput key(String key, String character, long timeNanos, Modifier... modifiers) {
        return new KeyInput(key, character, Set.of(modifiers), false, timeNanos);
    }
}
