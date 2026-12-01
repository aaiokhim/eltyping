package ru.eltyping.core.engine;

import java.util.Optional;

import ru.eltyping.core.model.ExerciseResult;
import ru.eltyping.core.model.ExerciseState;
import ru.eltyping.core.model.InputResult;
import ru.eltyping.core.model.KeyInput;

/**
 * Движок упражнения: сравнивает нажатия с уроком, считает ошибки и время.
 * Правила альфы: после ошибки остаёмся на том же символе; Backspace не нужен;
 * время идёт от первого нажатия, пауза его останавливает; клавиши без символа
 * и сочетания с Alt — не ввод.
 */
public interface ExerciseEngine {

    /** Начать урок. Бросает IllegalArgumentException, если урока нет или версия другая. */
    ExerciseState start(String lessonId, int lessonVersion);

    InputResult handleInput(KeyInput input);

    ExerciseState pause();

    ExerciseState resume();

    /** Текущее состояние; время набора — на этот момент. */
    ExerciseState getState();

    /** Итог попытки, когда упражнение завершено. */
    Optional<ExerciseResult> result();
}
