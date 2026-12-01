package ru.eltyping.core.model;

import java.util.Objects;

/**
 * Ответ движка на нажатие.
 *
 * @param outcome           верно, ошибка, другая раскладка или не ввод
 * @param expectedCharacter что нужно было набрать
 * @param actualCharacter   что набрано; null, если клавиша без символа
 * @param lineCompleted     этим нажатием закончена строка («Строка 3 готова»)
 * @param state             состояние после нажатия
 */
public record InputResult(
    InputOutcome outcome,
    String expectedCharacter,
    String actualCharacter,
    boolean lineCompleted,
    ExerciseState state
) {
    public InputResult {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(expectedCharacter, "expectedCharacter");
        Objects.requireNonNull(state, "state");
    }

    /** Нажатие засчитано как верное. */
    public boolean correct() {
        return outcome == InputOutcome.CORRECT;
    }
}
