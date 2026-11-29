package ru.eltyping.core.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ExerciseModelsTest {

    @Test
    void shouldCreateExerciseState() {
        UUID attemptId = UUID.randomUUID();

        ExerciseState state = new ExerciseState(
            attemptId,
            "ru-home-row-01",
            1,
            3,
            2,
            ExerciseStatus.IN_PROGRESS
        );

        assertEquals(attemptId, state.attemptId());
        assertEquals("ru-home-row-01", state.lessonId());
        assertEquals(1, state.lessonVersion());
        assertEquals(3, state.position());
        assertEquals(2, state.errorCount());
        assertEquals(
            ExerciseStatus.IN_PROGRESS,
            state.status()
        );
    }

    @Test
    void shouldRejectNegativePosition() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ExerciseState(
                UUID.randomUUID(),
                "lesson-1",
                1,
                -1,
                0,
                ExerciseStatus.IN_PROGRESS
            )
        );
    }

    @Test
    void shouldRejectInvalidLessonVersion() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ExerciseState(
                UUID.randomUUID(),
                "lesson-1",
                0,
                0,
                0,
                ExerciseStatus.IN_PROGRESS
            )
        );
    }

    @Test
    void shouldRepresentPausedExercise() {
        ExerciseState state = new ExerciseState(
            UUID.randomUUID(),
            "lesson-1",
            1,
            4,
            1,
            ExerciseStatus.PAUSED
        );

        assertEquals(4, state.position());
        assertEquals(1, state.errorCount());
        assertEquals(ExerciseStatus.PAUSED, state.status());
    }

    @Test
    void shouldRepresentCorrectInput() {
        ExerciseState state = createState();

        InputResult result = new InputResult(
            true,
            "ф",
            "ф",
            state
        );

        assertTrue(result.correct());
        assertEquals("ф", result.expectedCharacter());
        assertEquals("ф", result.actualCharacter());
        assertEquals(state, result.state());
    }

    @Test
    void shouldRepresentIncorrectInput() {
        ExerciseState state = createState();

        InputResult result = new InputResult(
            false,
            "ф",
            "ы",
            state
        );

        assertFalse(result.correct());
        assertEquals("ф", result.expectedCharacter());
        assertEquals("ы", result.actualCharacter());
    }

    @Test
    void shouldAllowInputWithoutCharacter() {
        InputResult result = new InputResult(
            false,
            "ф",
            null,
            createState()
        );

        assertNull(result.actualCharacter());
    }

    @Test
    void shouldCreateExerciseResult() {
        UUID attemptId = UUID.randomUUID();
        Instant completedAt = Instant.now();

        ExerciseResult result = new ExerciseResult(
            attemptId,
            "lesson-1",
            1,
            8,
            2,
            15000,
            completedAt
        );

        assertEquals(attemptId, result.attemptId());
        assertEquals(8, result.correctCount());
        assertEquals(2, result.errorCount());
        assertEquals(15000, result.activeDurationMillis());
        assertEquals(completedAt, result.completedAt());
    }

    @Test
    void shouldRejectNegativeDuration() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ExerciseResult(
                UUID.randomUUID(),
                "lesson-1",
                1,
                8,
                0,
                -100,
                Instant.now()
            )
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
