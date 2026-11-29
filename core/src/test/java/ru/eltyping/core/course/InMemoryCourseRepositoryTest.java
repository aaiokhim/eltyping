package ru.eltyping.core.course;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryCourseRepositoryTest {

    @Test
    void shouldFindLessonById() {
        Lesson lesson = createLesson("lesson-1");

        InMemoryCourseRepository repository =
            new InMemoryCourseRepository(
                List.of(lesson)
            );

        assertEquals(
            lesson,
            repository.findById("lesson-1")
                .orElseThrow()
        );
    }

    @Test
    void shouldReturnEmptyForUnknownLesson() {
        InMemoryCourseRepository repository =
            new InMemoryCourseRepository(List.of());

        assertTrue(
            repository.findById("unknown").isEmpty()
        );
    }

    @Test
    void shouldReturnAllLessonsInOrder() {
        Lesson first = createLesson("lesson-1");
        Lesson second = createLesson("lesson-2");

        InMemoryCourseRepository repository =
            new InMemoryCourseRepository(
                List.of(first, second)
            );

        assertEquals(
            List.of(first, second),
            repository.findAll()
        );
    }

    @Test
    void shouldRejectDuplicateLessonIds() {
        Lesson first = createLesson("lesson-1");
        Lesson duplicate = createLesson("lesson-1");

        assertThrows(
            IllegalArgumentException.class,
            () -> new InMemoryCourseRepository(
                List.of(first, duplicate)
            )
        );
    }

    @Test
    void shouldReturnUnmodifiableList() {
        InMemoryCourseRepository repository =
            new InMemoryCourseRepository(
                List.of(createLesson("lesson-1"))
            );

        List<Lesson> lessons = repository.findAll();

        assertThrows(
            UnsupportedOperationException.class,
            () -> lessons.clear()
        );
    }

    @Test
    void shouldSupportEmptyRepository() {
        InMemoryCourseRepository repository =
            new InMemoryCourseRepository(List.of());

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldNotChangeWhenSourceCollectionChanges() {
        List<Lesson> initial = new ArrayList<>();
        initial.add(createLesson("lesson-1"));

        InMemoryCourseRepository repository =
            new InMemoryCourseRepository(initial);

        initial.add(createLesson("lesson-2"));

        assertEquals(1, repository.findAll().size());
    }

    private Lesson createLesson(String id) {
        return new Lesson(
            id,
            1,
            "ru",
            "typing",
            new Lesson.Instructions(
                "Инструкция для ребёнка",
                "Инструкция для взрослого"
            ),
            "фыва"
        );
    }
}
