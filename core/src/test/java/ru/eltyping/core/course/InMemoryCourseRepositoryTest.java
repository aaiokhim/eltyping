package ru.eltyping.core.course;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import ru.eltyping.core.TestData;

class InMemoryCourseRepositoryTest {

    @Test
    void shouldFindCoursesAndLessons() {
        Lesson lesson = TestData.lesson("lesson-1", "course-1", 1, "фыва");
        InMemoryCourseRepository repository = TestData.repository(lesson);
        assertEquals(1, repository.findCourses().size());
        assertEquals("course-1", repository.findCourseById("course-1").orElseThrow().id());
        assertEquals(lesson, repository.findLessonById("lesson-1").orElseThrow());
    }

    @Test
    void shouldReturnEmptyForUnknownIds() {
        InMemoryCourseRepository repository = TestData.repository();
        assertTrue(repository.findLessonById("unknown").isEmpty());
        assertTrue(repository.findCourseById("unknown").isEmpty());
        assertTrue(repository.findLessons("unknown").isEmpty());
    }

    @Test
    void shouldReturnLessonsOfCourseInOrder() {
        Lesson second = TestData.lesson("lesson-2", "course-1", 2, "ва");
        Lesson first = TestData.lesson("lesson-1", "course-1", 1, "фы");
        InMemoryCourseRepository repository = TestData.repository(second, first);
        assertEquals(List.of(first, second), repository.findLessons("course-1"));
    }

    @Test
    void shouldRejectDuplicateLessonIds() {
        assertThrows(IllegalArgumentException.class, () -> TestData.repository(
            TestData.lesson("lesson-1", "course-1", 1, "ф"),
            TestData.lesson("lesson-1", "course-1", 2, "ы")));
    }

    @Test
    void shouldRejectDuplicateOrderInCourse() {
        assertThrows(IllegalArgumentException.class, () -> TestData.repository(
            TestData.lesson("lesson-1", "course-1", 1, "ф"),
            TestData.lesson("lesson-2", "course-1", 1, "ы")));
    }

    @Test
    void shouldRejectLessonOfUnknownCourse() {
        assertThrows(IllegalArgumentException.class,
            () -> TestData.repository(TestData.lesson("lesson-1", "missing", 1, "ф")));
    }

    @Test
    void shouldReturnUnmodifiableLists() {
        InMemoryCourseRepository repository = TestData.repository(TestData.lesson("lesson-1", "course-1", 1, "ф"));
        List<Lesson> lessons = repository.findLessons("course-1");
        assertThrows(UnsupportedOperationException.class, () -> lessons.clear());
        assertThrows(UnsupportedOperationException.class, () -> repository.findCourses().clear());
    }
}
