package ru.eltyping.core.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import ru.eltyping.core.TestData;

class ExerciseModelsTest {

    @Test
    void shouldCreateExerciseState() {
        ExerciseState state = TestData.state(3, 2, ExerciseStatus.IN_PROGRESS);
        assertEquals(3, state.position());
        assertEquals(2, state.errorCount());
        assertEquals("а", state.expectedCharacter());
        assertEquals("а олдж", state.remainingInLine());
    }

    @Test
    void shouldHaveNoExpectedCharacterAtEndOfLine() {
        ExerciseState state = TestData.state(9, 0, ExerciseStatus.COMPLETED);
        assertNull(state.expectedCharacter());
        assertEquals(0, state.remainingInLineCount());
    }

    @Test
    void shouldRejectNegativePosition() {
        assertThrows(IllegalArgumentException.class, () -> TestData.state(-1, 0, ExerciseStatus.IN_PROGRESS));
    }

    @Test
    void shouldRejectPositionPastLine() {
        assertThrows(IllegalArgumentException.class, () -> TestData.state(10, 0, ExerciseStatus.IN_PROGRESS));
    }

    @Test
    void shouldRejectInvalidLessonVersion() {
        assertThrows(IllegalArgumentException.class, () -> new ExerciseState(UUID.randomUUID(), "lesson-1", 0,
            0, 1, "ф", 0, 0, 1, 0, 0, ExerciseStatus.IN_PROGRESS));
    }

    @Test
    void shouldRejectLineIndexOutsideLesson() {
        assertThrows(IllegalArgumentException.class, () -> new ExerciseState(UUID.randomUUID(), "lesson-1", 1,
            1, 1, "ф", 0, 0, 1, 0, 0, ExerciseStatus.IN_PROGRESS));
    }

    @Test
    void shouldRepresentInputResults() {
        ExerciseState state = TestData.state(0, 0, ExerciseStatus.IN_PROGRESS);
        assertTrue(new InputResult(InputOutcome.CORRECT, "ф", "ф", false, state).correct());
        assertFalse(new InputResult(InputOutcome.WRONG_LAYOUT, "ф", "a", false, state).correct());
        assertNull(new InputResult(InputOutcome.IGNORED, "ф", null, false, state).actualCharacter());
    }

    @Test
    void shouldCalculateResultMetrics() {
        ExerciseResult result = TestData.result("lesson-1", 90, 10, 60_000, Instant.now());
        assertEquals(0.9, result.accuracy(), 1e-9);
        assertEquals(90.0, result.charactersPerMinute(), 1e-9);
        assertEquals(18.0, result.wordsPerMinute(), 1e-9);
    }

    @Test
    void shouldTreatZeroDurationAsZeroSpeed() {
        assertEquals(0.0, TestData.result("lesson-1", 0, 0, 0, Instant.now()).charactersPerMinute(), 1e-9);
    }

    @Test
    void shouldRejectNegativeDuration() {
        assertThrows(IllegalArgumentException.class,
            () -> TestData.result("lesson-1", 8, 0, -100, Instant.now()));
    }

    @Test
    void shouldCopyKeystrokes() {
        Keystroke k = new Keystroke("ф", "A", "ф", java.util.Set.of(), 0, true);
        ExerciseResult result = new ExerciseResult(UUID.randomUUID(), "lesson-1", 1, "course-1", 1, 0, 10,
            Instant.now(), List.of(k));
        assertThrows(UnsupportedOperationException.class, () -> result.keystrokes().clear());
    }
}
