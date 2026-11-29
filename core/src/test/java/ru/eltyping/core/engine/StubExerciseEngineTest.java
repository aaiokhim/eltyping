package ru.eltyping.core.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.eltyping.core.model.ExerciseState;
import ru.eltyping.core.model.ExerciseStatus;
import ru.eltyping.core.model.InputResult;
import ru.eltyping.core.model.KeyInput;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


class StubExerciseEngineTest {

    private StubExerciseEngine engine;

    @BeforeEach
    void setUp() {
        engine = new StubExerciseEngine();
    }

    @Test
    void shouldStartExercise() {
        ExerciseState state = engine.start("lesson-1", 1);

        assertEquals("lesson-1", state.lessonId());
        assertEquals(1, state.lessonVersion());
        assertEquals(0, state.position());
        assertEquals(0, state.errorCount());
        assertEquals(
            ExerciseStatus.IN_PROGRESS,
            state.status()
        );
        assertNotNull(state.attemptId());
    }

    @Test
    void shouldRejectEmptyLessonId() {
        assertThrows(
            IllegalArgumentException.class,
            () -> engine.start("", 1)
        );
    }

    @Test
    void shouldRejectInvalidLessonVersion() {
        assertThrows(
            IllegalArgumentException.class,
            () -> engine.start("lesson-1", 0)
        );
    }

    @Test
    void shouldNotStartSecondUnfinishedExercise() {
        engine.start("lesson-1", 1);

        assertThrows(
            IllegalStateException.class,
            () -> engine.start("lesson-2", 1)
        );
    }

    @Test
    void shouldPauseExercise() {
        ExerciseState started = engine.start("lesson-1", 1);

        ExerciseState paused = engine.pause();

        assertEquals(ExerciseStatus.PAUSED, paused.status());
        assertEquals(started.attemptId(), paused.attemptId());
        assertEquals(started.position(), paused.position());
        assertEquals(started.errorCount(), paused.errorCount());
    }

    @Test
    void shouldResumeExercise() {
        engine.start("lesson-1", 1);
        ExerciseState paused = engine.pause();

        ExerciseState resumed = engine.resume();

        assertEquals(
            ExerciseStatus.IN_PROGRESS,
            resumed.status()
        );
        assertEquals(paused.attemptId(), resumed.attemptId());
        assertEquals(paused.position(), resumed.position());
        assertEquals(paused.errorCount(), resumed.errorCount());
    }

    @Test
    void shouldRejectResumeWithoutPause() {
        engine.start("lesson-1", 1);

        assertThrows(
            IllegalStateException.class,
            () -> engine.resume()
        );
    }

    @Test
    void shouldRejectPauseBeforeStart() {
        assertThrows(
            IllegalStateException.class,
            () -> engine.pause()
        );
    }

    @Test
    void shouldReturnCurrentState() {
        ExerciseState started = engine.start("lesson-1", 1);

        assertEquals(started, engine.getState());

        engine.pause();

        assertEquals(
            ExerciseStatus.PAUSED,
            engine.getState().status()
        );
    }


    @Test
    void shouldAdvanceAfterCorrectInput() {
        engine.start("lesson-1", 1);

        InputResult result = engine.handleInput(
            createKeyInput("A", "ф")
        );

        assertTrue(result.correct());
        assertEquals("ф", result.expectedCharacter());
        assertEquals("ф", result.actualCharacter());

        assertEquals(1, result.state().position());
        assertEquals(0, result.state().errorCount());
        assertEquals(
            ExerciseStatus.IN_PROGRESS,
            result.state().status()
        );
    }

    @Test
    void shouldCountErrorWithoutAdvancing() {
        engine.start("lesson-1", 1);

        InputResult result = engine.handleInput(
            createKeyInput("S", "ы")
        );

        assertFalse(result.correct());
        assertEquals("ф", result.expectedCharacter());
        assertEquals("ы", result.actualCharacter());

        assertEquals(0, result.state().position());
        assertEquals(1, result.state().errorCount());
    }

    @Test
    void shouldCompleteAfterLastCorrectCharacter() {
        engine.start("lesson-1", 1);

        String target = "фыва олдж";

        String[] keys = {
            "A", "S", "D", "F",
            "SPACE",
            "J", "K", "L", "SEMICOLON"
        };

        InputResult result = null;

        for (int i = 0; i < target.length(); i++) {
            result = engine.handleInput(
                createKeyInput(
                    keys[i],
                    String.valueOf(target.charAt(i))
                )
            );
        }

        assertNotNull(result);
        assertTrue(result.correct());
        assertEquals(target.length(), result.state().position());
        assertEquals(0, result.state().errorCount());
        assertEquals(
            ExerciseStatus.COMPLETED,
            result.state().status()
        );
    }

    @Test
    void shouldRejectInputWhilePaused() {
        engine.start("lesson-1", 1);
        ExerciseState paused = engine.pause();

        assertThrows(
            IllegalStateException.class,
            () -> engine.handleInput(
                createKeyInput("A", "ф")
            )
        );

        assertEquals(paused, engine.getState());
    }

    private KeyInput createKeyInput(
        String key,
        String character
    ) {
        return new KeyInput(
            key,
            character,
            Set.of(),
            false,
            System.nanoTime()
        );
    }
}
