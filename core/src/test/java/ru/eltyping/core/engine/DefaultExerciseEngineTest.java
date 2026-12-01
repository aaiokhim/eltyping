package ru.eltyping.core.engine;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.eltyping.core.TestData;
import ru.eltyping.core.model.ExerciseResult;
import ru.eltyping.core.model.ExerciseState;
import ru.eltyping.core.model.ExerciseStatus;
import ru.eltyping.core.model.InputOutcome;
import ru.eltyping.core.model.InputResult;
import ru.eltyping.core.model.Modifier;

class DefaultExerciseEngineTest {

    private static final long MS = 1_000_000L;

    private final AtomicLong clock = new AtomicLong();
    private final Instant now = Instant.parse("2026-12-01T12:00:00Z");
    private DefaultExerciseEngine engine;

    @BeforeEach
    void setUp() {
        engine = new DefaultExerciseEngine(
            TestData.repository(
                TestData.lesson("lesson-1", "course-1", 1, "фыва олдж"),
                TestData.lesson("lesson-2", "course-1", 2, "фы", "ва")),
            clock::get, () -> now);
    }

    @Test
    void shouldStartExercise() {
        ExerciseState state = engine.start("lesson-1", 1);
        assertEquals("lesson-1", state.lessonId());
        assertEquals(1, state.lessonVersion());
        assertEquals(0, state.position());
        assertEquals(0, state.errorCount());
        assertEquals(ExerciseStatus.IN_PROGRESS, state.status());
        assertEquals("ф", state.expectedCharacter());
        assertEquals(9, state.totalLength());
        assertNotNull(state.attemptId());
    }

    @Test
    void shouldRejectEmptyLessonId() {
        assertThrows(IllegalArgumentException.class, () -> engine.start("", 1));
    }

    @Test
    void shouldRejectInvalidLessonVersion() {
        assertThrows(IllegalArgumentException.class, () -> engine.start("lesson-1", 0));
    }

    @Test
    void shouldRejectUnknownLesson() {
        assertThrows(IllegalArgumentException.class, () -> engine.start("missing", 1));
    }

    @Test
    void shouldRejectOtherLessonVersion() {
        assertThrows(IllegalArgumentException.class, () -> engine.start("lesson-1", 2));
    }

    @Test
    void shouldNotStartSecondUnfinishedExercise() {
        engine.start("lesson-1", 1);
        assertThrows(IllegalStateException.class, () -> engine.start("lesson-2", 1));
    }

    @Test
    void shouldPauseAndResume() {
        ExerciseState started = engine.start("lesson-1", 1);
        ExerciseState paused = engine.pause();
        assertEquals(ExerciseStatus.PAUSED, paused.status());
        assertEquals(started.attemptId(), paused.attemptId());
        ExerciseState resumed = engine.resume();
        assertEquals(ExerciseStatus.IN_PROGRESS, resumed.status());
        assertEquals(paused.position(), resumed.position());
    }

    @Test
    void shouldRejectResumeWithoutPause() {
        engine.start("lesson-1", 1);
        assertThrows(IllegalStateException.class, () -> engine.resume());
    }

    @Test
    void shouldRejectPauseBeforeStart() {
        assertThrows(IllegalStateException.class, () -> engine.pause());
    }

    @Test
    void shouldAdvanceAfterCorrectInput() {
        engine.start("lesson-1", 1);
        InputResult result = engine.handleInput(TestData.key("A", "ф", 0));
        assertTrue(result.correct());
        assertEquals("ф", result.expectedCharacter());
        assertEquals(1, result.state().position());
        assertEquals("ыва олдж", result.state().remainingInLine());
        assertEquals(8, result.state().remainingInLineCount());
    }

    @Test
    void shouldCountErrorWithoutAdvancing() {
        engine.start("lesson-1", 1);
        InputResult result = engine.handleInput(TestData.key("S", "ы", 0));
        assertEquals(InputOutcome.WRONG, result.outcome());
        assertEquals(0, result.state().position());
        assertEquals(1, result.state().errorCount());
    }

    @Test
    void shouldDetectOtherLayout() {
        engine.start("lesson-1", 1);
        InputResult result = engine.handleInput(TestData.key("A", "a", 0));
        assertEquals(InputOutcome.WRONG_LAYOUT, result.outcome());
        assertEquals(1, result.state().errorCount());
    }

    @Test
    void shouldIgnoreAltCommandsAndKeysWithoutCharacter() {
        engine.start("lesson-1", 1);
        assertEquals(InputOutcome.IGNORED, engine.handleInput(TestData.key("SPACE", " ", 0, Modifier.ALT)).outcome());
        assertEquals(InputOutcome.IGNORED, engine.handleInput(TestData.key("F1", null, 0)).outcome());
        assertEquals(0, engine.getState().errorCount());
        assertEquals(0, engine.getState().position());
    }

    @Test
    void shouldMoveToNextLine() {
        engine.start("lesson-2", 1);
        engine.handleInput(TestData.key("A", "ф", 0));
        InputResult end = engine.handleInput(TestData.key("S", "ы", 0));
        assertTrue(end.lineCompleted());
        assertEquals(1, end.state().lineIndex());
        assertEquals(2, end.state().lineCount());
        assertEquals("ва", end.state().currentLine());
        assertEquals(0, end.state().positionInLine());
        assertEquals(2, end.state().position());
        assertEquals(ExerciseStatus.IN_PROGRESS, end.state().status());
    }

    @Test
    void shouldCompleteAndBuildResult() {
        engine.start("lesson-2", 1);
        engine.handleInput(TestData.key("A", "ф", 0));
        engine.handleInput(TestData.key("S", "в", 100 * MS));
        engine.handleInput(TestData.key("S", "ы", 200 * MS));
        engine.handleInput(TestData.key("D", "в", 300 * MS));
        InputResult last = engine.handleInput(TestData.key("F", "а", 400 * MS));
        assertEquals(ExerciseStatus.COMPLETED, last.state().status());
        assertTrue(last.lineCompleted());
        ExerciseResult result = engine.result().orElseThrow();
        assertEquals(4, result.correctCount());
        assertEquals(1, result.errorCount());
        assertEquals(400, result.activeDurationMillis());
        assertEquals("course-1", result.courseId());
        assertEquals(5, result.keystrokes().size());
        assertEquals(now, result.completedAt());
        assertEquals(0.8, result.accuracy(), 1e-9);
        assertEquals(600.0, result.charactersPerMinute(), 1e-9);
    }

    @Test
    void shouldNotCountPauseInDuration() {
        engine.start("lesson-2", 1);
        engine.handleInput(TestData.key("A", "ф", 0));
        clock.set(100 * MS);
        engine.pause();
        engine.resume();
        engine.handleInput(TestData.key("S", "ы", 10_000 * MS));
        engine.handleInput(TestData.key("D", "в", 10_050 * MS));
        engine.handleInput(TestData.key("F", "а", 10_100 * MS));
        assertEquals(200, engine.result().orElseThrow().activeDurationMillis());
    }

    @Test
    void shouldRejectInputWhilePaused() {
        engine.start("lesson-1", 1);
        ExerciseState paused = engine.pause();
        assertThrows(IllegalStateException.class, () -> engine.handleInput(TestData.key("A", "ф", 0)));
        assertEquals(paused, engine.getState());
    }

    @Test
    void shouldHaveNoResultBeforeCompletion() {
        engine.start("lesson-1", 1);
        assertTrue(engine.result().isEmpty());
    }
}
