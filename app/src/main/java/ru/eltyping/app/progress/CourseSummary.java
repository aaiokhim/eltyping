package ru.eltyping.app.progress;

import java.util.List;

import ru.eltyping.core.model.ExerciseResult;

/**
 * Сводка по курсу для экрана «Итоги курса».
 *
 * @param lessonCount    уроков в курсе
 * @param passedCount    пройдено
 * @param first          самая первая попытка в курсе («на первом уроке было…»)
 * @param last           самая последняя
 * @param totalMillis    время набора во всех попытках курса
 * @param days           в сколько разных дней были попытки
 * @param mostErrors     буквы с наибольшим числом ошибок, до трёх, заглавными
 */
public record CourseSummary(
    int lessonCount,
    int passedCount,
    ExerciseResult first,
    ExerciseResult last,
    long totalMillis,
    int days,
    List<String> mostErrors
) {
}
