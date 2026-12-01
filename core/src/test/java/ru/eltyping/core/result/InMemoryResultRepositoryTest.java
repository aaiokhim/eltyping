package ru.eltyping.core.result;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.eltyping.core.TestData;
import ru.eltyping.core.model.ExerciseResult;

class InMemoryResultRepositoryTest {

    private static final Instant T0 = Instant.parse("2026-12-01T10:00:00Z");

    private InMemoryResultRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryResultRepository();
    }

    @Test
    void shouldSaveAndFindResult() {
        ExerciseResult result = TestData.result("lesson-1", 8, 2, 15000, T0);
        repository.save(result);
        assertEquals(result, repository.findByAttemptId(result.attemptId()).orElseThrow());
    }

    @Test
    void shouldReturnEmptyForUnknownAttempt() {
        assertTrue(repository.findByAttemptId(UUID.randomUUID()).isEmpty());
        assertTrue(repository.findPrevious(UUID.randomUUID()).isEmpty());
    }

    @Test
    void shouldReturnAllResultsInSaveOrder() {
        ExerciseResult first = TestData.result("lesson-1", 8, 2, 15000, T0);
        ExerciseResult second = TestData.result("lesson-1", 8, 2, 15000, T0);
        repository.save(first);
        repository.save(second);
        assertEquals(List.of(first, second), repository.findAll());
    }

    @Test
    void shouldFindByLessonAndCourseNewestFirst() {
        ExerciseResult old = TestData.result("lesson-1", 8, 2, 15000, T0);
        ExerciseResult recent = TestData.result("lesson-1", 8, 2, 15000, T0.plusSeconds(60));
        ExerciseResult other = TestData.result("lesson-2", 8, 2, 15000, T0.plusSeconds(30));
        repository.save(old);
        repository.save(recent);
        repository.save(other);
        assertEquals(List.of(recent, old), repository.findByLesson("lesson-1"));
        assertEquals(List.of(recent, other, old), repository.findByCourse("course-1"));
    }

    @Test
    void shouldFindPreviousAttemptOfSameLesson() {
        ExerciseResult first = TestData.result("lesson-1", 8, 2, 15000, T0);
        ExerciseResult second = TestData.result("lesson-1", 9, 1, 15000, T0.plusSeconds(60));
        ExerciseResult third = TestData.result("lesson-1", 9, 0, 15000, T0.plusSeconds(120));
        repository.save(first);
        repository.save(second);
        repository.save(third);
        assertEquals(second, repository.findPrevious(third.attemptId()).orElseThrow());
        assertTrue(repository.findPrevious(first.attemptId()).isEmpty());
    }

    @Test
    void shouldFindBestBySpeedThenAccuracy() {
        ExerciseResult slow = TestData.result("lesson-1", 10, 0, 60_000, T0);
        ExerciseResult fastSloppy = TestData.result("lesson-1", 20, 5, 60_000, T0.plusSeconds(60));
        ExerciseResult fastClean = TestData.result("lesson-1", 20, 0, 60_000, T0.plusSeconds(120));
        repository.save(slow);
        repository.save(fastSloppy);
        repository.save(fastClean);
        assertEquals(fastClean, repository.findBest("lesson-1", 1).orElseThrow());
        assertTrue(repository.findBest("lesson-1", 2).isEmpty());
    }

    @Test
    void shouldReturnUnmodifiableList() {
        repository.save(TestData.result("lesson-1", 8, 2, 15000, T0));
        List<ExerciseResult> results = repository.findAll();
        assertThrows(UnsupportedOperationException.class, () -> results.clear());
    }

    @Test
    void shouldRejectNullResult() {
        assertThrows(NullPointerException.class, () -> repository.save(null));
    }
}
