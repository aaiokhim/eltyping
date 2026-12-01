package ru.eltyping.app.progress;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import ru.eltyping.core.course.InMemoryCourseRepository;
import ru.eltyping.core.course.Lesson;
import ru.eltyping.core.model.ExerciseResult;
import ru.eltyping.core.model.Keystroke;
import ru.eltyping.core.result.InMemoryResultRepository;
import ru.eltyping.core.stub.SampleCourses;

class ProgressTest {

    private final InMemoryCourseRepository courses = SampleCourses.repository();
    private final InMemoryResultRepository results = new InMemoryResultRepository();
    private final Progress progress = new Progress(courses, results);

    private Lesson lesson(String id) {
        return courses.findLessonById(id).orElseThrow();
    }

    private void pass(String lessonId, int correct, long millis, Instant at, List<Keystroke> keys) {
        Lesson l = lesson(lessonId);
        results.save(new ExerciseResult(UUID.randomUUID(), l.id(), l.version(), l.courseId(),
            correct, 0, millis, at, keys));
    }

    @Test
    void firstLessonIsOpenOthersLocked() {
        assertEquals(LessonStatus.AVAILABLE, progress.status(lesson("ru-01-fyva")));
        assertEquals(LessonStatus.LOCKED, progress.status(lesson("ru-02-oldzh")));
        assertEquals("ru-01-fyva", progress.nextToStudy(SampleCourses.RU_BASICS).orElseThrow().id());
    }

    @Test
    void passingOpensTheNextLesson() {
        pass("ru-01-fyva", 30, 20_000, Instant.parse("2026-11-10T10:00:00Z"), List.of());
        assertEquals(LessonStatus.PASSED, progress.status(lesson("ru-01-fyva")));
        assertEquals(LessonStatus.AVAILABLE, progress.status(lesson("ru-02-oldzh")));
        assertEquals(1, progress.passedCount(SampleCourses.RU_BASICS));
        assertFalse(progress.completed(SampleCourses.RU_BASICS));
        assertEquals("ru-02-oldzh", progress.next(lesson("ru-01-fyva")).orElseThrow().id());
    }

    @Test
    void currentCourseIsWhereTheLastAttemptWas() {
        assertEquals(SampleCourses.RU_BASICS, progress.currentCourse("ru").orElseThrow().id());
        assertEquals(SampleCourses.EN_HOME_ROW, progress.currentCourse("en").orElseThrow().id());
        pass("en-01-asdf", 10, 10_000, Instant.parse("2026-11-10T10:00:00Z"), List.of());
        // английский курс из одного урока завершён — возвращаемся к русскому
        assertTrue(progress.completed(SampleCourses.EN_HOME_ROW));
        assertEquals(SampleCourses.RU_BASICS, progress.currentCourse("en").orElseThrow().id());
    }

    @Test
    void summaryComparesFirstAndLastAndFindsErrorLetters() {
        Keystroke wrongP = new Keystroke("п", "G", "р", Set.of(), 1, false);
        Keystroke wrongSpace = new Keystroke(" ", "SPACE", "а", Set.of(), 2, false);
        pass("ru-01-fyva", 20, 60_000, Instant.parse("2026-11-10T10:00:00Z"), List.of());
        pass("ru-02-oldzh", 40, 60_000, Instant.parse("2026-11-11T10:00:00Z"), List.of(wrongP, wrongP, wrongSpace));
        CourseSummary s = progress.summary(SampleCourses.RU_BASICS).orElseThrow();
        assertEquals(20, s.first().correctCount());
        assertEquals(40, s.last().correctCount());
        assertEquals(120_000, s.totalMillis());
        assertEquals(2, s.days());
        assertEquals(List.of("П"), s.mostErrors(), "пробел не считается буквой");
        assertEquals(4, s.lessonCount());
        assertEquals(2, s.passedCount());
    }
}
