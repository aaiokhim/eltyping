
package ru.eltyping.core.result;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.eltyping.core.model.ExerciseResult;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryResultRepositoryTest {

    private InMemoryResultRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryResultRepository();
    }

    @Test
    void shouldSaveAndFindResult() {
        ExerciseResult result = createResult();

        repository.save(result);

        assertEquals(
            result,
            repository.findByAttemptId(
                result.attemptId()
            ).orElseThrow()
        );
    }

    @Test
    void shouldReturnEmptyForUnknownAttempt() {
        assertTrue(
            repository.findByAttemptId(
                UUID.randomUUID()
            ).isEmpty()
        );
    }

    @Test
    void shouldReturnAllResults() {
        ExerciseResult first = createResult();
        ExerciseResult second = createResult();

        repository.save(first);
        repository.save(second);

        List<ExerciseResult> results =
            repository.findAll();

        assertEquals(2, results.size());
        assertEquals(first, results.get(0));
        assertEquals(second, results.get(1));
    }

    @Test
    void shouldReplaceResultWithSameAttemptId() {
        ExerciseResult original = createResult();

        ExerciseResult updated = new ExerciseResult(
            original.attemptId(),
            original.lessonId(),
            original.lessonVersion(),
            10,
            1,
            12000,
            original.completedAt()
        );

        repository.save(original);
        repository.save(updated);

        assertEquals(1, repository.findAll().size());

        assertEquals(
            updated,
            repository.findByAttemptId(
                original.attemptId()
            ).orElseThrow()
        );
    }

    @Test
    void shouldReturnUnmodifiableList() {
        repository.save(createResult());

        List<ExerciseResult> results =
            repository.findAll();

        assertThrows(
            UnsupportedOperationException.class,
            () -> results.clear()
        );

        assertEquals(1, repository.findAll().size());
    }

    @Test
    void shouldRejectNullResult() {
        assertThrows(
            NullPointerException.class,
            () -> repository.save(null)
        );
    }

    private ExerciseResult createResult() {
        return new ExerciseResult(
            UUID.randomUUID(),
            "lesson-1",
            1,
            8,
            2,
            15000,
            Instant.now()
        );
    }
}
