package ru.eltyping.core.session;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.eltyping.core.model.ExerciseState;
import ru.eltyping.core.model.ExerciseStatus;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryExerciseSessionRepositoryTest {

    private InMemoryExerciseSessionRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryExerciseSessionRepository();
    }

    @Test
    void shouldSaveAndFindSession() {
        ExerciseState state = createState();

        repository.save(state);

        ExerciseState saved = repository
            .findByAttemptId(state.attemptId())
            .orElseThrow();

        assertEquals(state, saved);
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
    void shouldReturnAllSessionsInInsertionOrder() {
        ExerciseState first = createState();
        ExerciseState second = createState();

        repository.save(first);
        repository.save(second);

        List<ExerciseState> sessions = repository.findAll();

        assertEquals(2, sessions.size());
        assertEquals(first, sessions.get(0));
        assertEquals(second, sessions.get(1));
    }

    @Test
    void shouldReplaceProgressForSameAttempt() {
        ExerciseState original = createState();

        ExerciseState updated = new ExerciseState(
            original.attemptId(),
            original.lessonId(),
            original.lessonVersion(),
            5,
            2,
            ExerciseStatus.PAUSED
        );

        repository.save(original);
        repository.save(updated);

        assertEquals(1, repository.findAll().size());

        ExerciseState saved = repository
            .findByAttemptId(original.attemptId())
            .orElseThrow();

        assertEquals(5, saved.position());
        assertEquals(2, saved.errorCount());
        assertEquals(ExerciseStatus.PAUSED, saved.status());

        assertEquals(
            original.attemptId(),
            saved.attemptId()
        );
    }

    @Test
    void shouldDeleteSession() {
        ExerciseState state = createState();

        repository.save(state);
        assertEquals(1, repository.findAll().size());

        repository.deleteByAttemptId(state.attemptId());

        assertTrue(
            repository.findByAttemptId(
                state.attemptId()
            ).isEmpty()
        );

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldRejectCompletedExercise() {
        ExerciseState state = new ExerciseState(
            UUID.randomUUID(),
            "lesson-1",
            1,
            9,
            2,
            ExerciseStatus.COMPLETED
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> repository.save(state)
        );
    }

    @Test
    void shouldReturnUnmodifiableList() {
        repository.save(createState());

        List<ExerciseState> sessions = repository.findAll();

        assertThrows(
            UnsupportedOperationException.class,
            () -> sessions.clear()
        );

        assertEquals(1, repository.findAll().size());
    }

    @Test
    void shouldRejectNullState() {
        assertThrows(
            NullPointerException.class,
            () -> repository.save(null)
        );
    }

    private ExerciseState createState() {
        return new ExerciseState(
            UUID.randomUUID(),
            "lesson-1",
            1,
            0,
            0,
            ExerciseStatus.IN_PROGRESS
        );
    }
}
