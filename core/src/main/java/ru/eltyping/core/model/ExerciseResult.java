package ru.eltyping.core.model;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Итог завершённой попытки. Сохраняется в {@code ResultRepository}.
 *
 * @param attemptId            попытка
 * @param lessonId             урок
 * @param lessonVersion        версия урока: сравниваются только попытки одной версии
 * @param courseId             курс урока: для «Мои результаты» и итогов курса
 * @param correctCount         верных нажатий
 * @param errorCount           ошибок
 * @param activeDurationMillis время набора без пауз
 * @param completedAt          когда завершена
 * @param keystrokes           журнал засчитанных нажатий
 */
public record ExerciseResult(
    UUID attemptId,
    String lessonId,
    int lessonVersion,
    String courseId,
    int correctCount,
    int errorCount,
    long activeDurationMillis,
    Instant completedAt,
    List<Keystroke> keystrokes
) {

    /** Сколько символов считается одним словом при пересчёте скорости в слова в минуту. */
    public static final int CHARACTERS_PER_WORD = 5;

    public ExerciseResult {
        Objects.requireNonNull(attemptId, "attemptId");
        Objects.requireNonNull(completedAt, "completedAt");
        if (lessonId == null || lessonId.isBlank()) {
            throw new IllegalArgumentException("lessonId must not be empty");
        }
        if (courseId == null || courseId.isBlank()) {
            throw new IllegalArgumentException("courseId must not be empty");
        }
        if (lessonVersion < 1) {
            throw new IllegalArgumentException("lessonVersion must be positive");
        }
        if (correctCount < 0 || errorCount < 0) {
            throw new IllegalArgumentException("Input counts cannot be negative");
        }
        if (activeDurationMillis < 0) {
            throw new IllegalArgumentException("Duration cannot be negative");
        }
        keystrokes = keystrokes == null ? List.of() : List.copyOf(keystrokes);
    }

    /** Точность от 0 до 1: верные нажатия среди всех засчитанных. */
    public double accuracy() {
        int total = correctCount + errorCount;
        return total == 0 ? 1.0 : (double) correctCount / total;
    }

    /** Скорость в знаках в минуту: верные символы за время набора. */
    public double charactersPerMinute() {
        return activeDurationMillis == 0 ? 0 : correctCount * 60_000.0 / activeDurationMillis;
    }

    /** Скорость в словах в минуту (одно слово — {@value #CHARACTERS_PER_WORD} символов). */
    public double wordsPerMinute() {
        return charactersPerMinute() / CHARACTERS_PER_WORD;
    }
}
