
package ru.eltyping.core.engine;

import ru.eltyping.core.model.ExerciseState;
import ru.eltyping.core.model.ExerciseStatus;
import ru.eltyping.core.model.InputResult;
import ru.eltyping.core.model.KeyInput;

import java.util.Objects;
import java.util.UUID;

public final class StubExerciseEngine implements ExerciseEngine {

    // Фиксированное задание для прототипа.
    private static final String TARGET_TEXT = "фыва олдж";

    // Текущее состояние принадлежит ядру.
    private ExerciseState state;

    @Override
    public ExerciseState start(String lessonId, int lessonVersion) {

        if (lessonId == null || lessonId.isBlank()) {
            throw new IllegalArgumentException(
                "Lesson ID must not be empty"
            );
        }

        if (lessonVersion < 1) {
            throw new IllegalArgumentException(
                "Lesson version must be positive"
            );
        }

        if (state != null &&
            state.status() != ExerciseStatus.COMPLETED) {
            throw new IllegalStateException(
                "An unfinished exercise already exists"
            );
        }

        state = new ExerciseState(
            UUID.randomUUID(),
            lessonId,
            lessonVersion,
            0,
            0,
            ExerciseStatus.IN_PROGRESS
        );

        return state;
    }

    @Override
    public InputResult handleInput(KeyInput input) {

        Objects.requireNonNull(input, "input");
        requireStarted();

        if (state.status() != ExerciseStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                "Exercise is not in progress"
            );
        }

        String expected = String.valueOf(
            TARGET_TEXT.charAt(state.position())
        );

        String actual = input.character();

        boolean correct = expected.equals(actual);

        int nextPosition = state.position();
        int nextErrors = state.errorCount();

        if (correct) {
            nextPosition++;
        } else {
            nextErrors++;
        }

        ExerciseStatus nextStatus =
            nextPosition == TARGET_TEXT.length()
                ? ExerciseStatus.COMPLETED
                : ExerciseStatus.IN_PROGRESS;

        state = new ExerciseState(
            state.attemptId(),
            state.lessonId(),
            state.lessonVersion(),
            nextPosition,
            nextErrors,
            nextStatus
        );

        return new InputResult(
            correct,
            expected,
            actual,
            state
        );
    }

    @Override
    public ExerciseState pause() {
        requireStarted();

        if (state.status() != ExerciseStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                "Only an active exercise can be paused"
            );
        }

        state = withStatus(ExerciseStatus.PAUSED);

        return state;
    }

    @Override
    public ExerciseState resume() {
        requireStarted();

        if (state.status() != ExerciseStatus.PAUSED) {
            throw new IllegalStateException(
                "Only a paused exercise can be resumed"
            );
        }

        state = withStatus(ExerciseStatus.IN_PROGRESS);

        return state;
    }

    @Override
    public ExerciseState getState() {
        requireStarted();
        return state;
    }

    private ExerciseState withStatus(ExerciseStatus status) {
        return new ExerciseState(
            state.attemptId(),
            state.lessonId(),
            state.lessonVersion(),
            state.position(),
            state.errorCount(),
            status
        );
    }

    private void requireStarted() {
        if (state == null) {
            throw new IllegalStateException(
                "Exercise has not been started"
            );
        }
    }
}
