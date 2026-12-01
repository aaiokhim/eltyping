package ru.eltyping.core.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Снимок упражнения. Всё, что показывают и озвучивают экраны упражнения и паузы.
 *
 * @param attemptId            попытка
 * @param lessonId             урок
 * @param lessonVersion        версия урока
 * @param lineIndex            номер текущей строки, с 0 («строка lineIndex + 1 из lineCount»)
 * @param lineCount            число строк в уроке
 * @param currentLine          текст текущей строки
 * @param positionInLine       сколько символов текущей строки уже набрано
 * @param position             сколько символов набрано во всём уроке
 * @param totalLength          сколько символов во всём уроке
 * @param errorCount           ошибок за попытку
 * @param activeDurationMillis время набора без пауз; идёт от первого нажатия
 * @param status               идёт, на паузе или завершено
 */
public record ExerciseState(
    UUID attemptId,
    String lessonId,
    int lessonVersion,
    int lineIndex,
    int lineCount,
    String currentLine,
    int positionInLine,
    int position,
    int totalLength,
    int errorCount,
    long activeDurationMillis,
    ExerciseStatus status
) {
    public ExerciseState {
        Objects.requireNonNull(attemptId, "attemptId");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(currentLine, "currentLine");
        if (lessonId == null || lessonId.isBlank()) {
            throw new IllegalArgumentException("lessonId must not be empty");
        }
        if (lessonVersion < 1) {
            throw new IllegalArgumentException("lessonVersion must be positive");
        }
        if (lineCount < 1 || lineIndex < 0 || lineIndex >= lineCount) {
            throw new IllegalArgumentException("Line index must be within the lesson");
        }
        if (positionInLine < 0 || positionInLine > currentLine.length()) {
            throw new IllegalArgumentException("Position in line must be within the line");
        }
        if (position < 0 || errorCount < 0 || position > totalLength) {
            throw new IllegalArgumentException("Position and error count cannot be negative or past the end");
        }
        if (activeDurationMillis < 0) {
            throw new IllegalArgumentException("Duration cannot be negative");
        }
    }

    /** Что нужно набрать сейчас; null, если упражнение завершено. */
    public String expectedCharacter() {
        return positionInLine < currentLine.length()
            ? String.valueOf(currentLine.charAt(positionInLine))
            : null;
    }

    /** Оставшийся текст текущей строки (Alt+Enter). */
    public String remainingInLine() {
        return currentLine.substring(positionInLine);
    }

    /** Сколько символов осталось в текущей строке (Alt+Enter). */
    public int remainingInLineCount() {
        return currentLine.length() - positionInLine;
    }
}
