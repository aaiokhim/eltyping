package ru.eltyping.app.exercise;

/**
 * Ответ экрана упражнения на нажатие.
 *
 * @param kind   что произошло
 * @param status строка состояния на экране («✓ Верно», «✗ Ошибка, нужно: р»); null — не менять
 * @param speech что сказать через скринридер с прерыванием; null — ничего
 */
public record Feedback(Kind kind, String status, String speech) {

    public enum Kind {
        /** Не ввод: команда или клавиша без символа. */
        NONE,
        OK,
        ERROR,
        /** Упражнение завершено: пора показывать итоги. */
        COMPLETED
    }

    public static final Feedback NONE = new Feedback(Kind.NONE, null, null);
}
