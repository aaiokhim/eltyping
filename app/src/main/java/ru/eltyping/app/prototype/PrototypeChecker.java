package ru.eltyping.app.prototype;

import java.util.Objects;

import ru.eltyping.core.model.KeyInput;

/**
 * ВРЕМЕННАЯ проверка ввода для прототипа этапа 0.
 *
 * <p>В настоящем приложении это делает ExerciseEngine в core. Когда напарник его
 * напишет, этот класс удаляем. Правило здесь самое простое: символ сравнивается
 * с ожидаемым, после ошибки пользователь остаётся на том же символе.
 */
public final class PrototypeChecker {

    /** Результат нажатия. */
    public enum Outcome {
        /** Верный символ, есть следующий. */
        CORRECT,
        /** Неверный символ, позиция не меняется. */
        WRONG,
        /** Верный последний символ, задание выполнено. */
        FINISHED,
        /** Нажатие без символа или задание уже выполнено. */
        IGNORED
    }

    private final String task;
    private int position;

    public PrototypeChecker(String task) {
        this.task = Objects.requireNonNull(task);
    }

    public Outcome check(KeyInput input) {
        if (isFinished() || !input.hasCharacter()) {
            return Outcome.IGNORED;
        }
        String expected = expected();
        if (!input.character().equals(expected)) {
            return Outcome.WRONG;
        }
        position += expected.length();
        return isFinished() ? Outcome.FINISHED : Outcome.CORRECT;
    }

    /** Символ, который нужно набрать сейчас; пустая строка, если всё набрано. */
    public String expected() {
        if (isFinished()) {
            return "";
        }
        return new String(Character.toChars(task.codePointAt(position)));
    }

    public String done() {
        return task.substring(0, position);
    }

    public String remaining() {
        return task.substring(position);
    }

    public boolean isFinished() {
        return position >= task.length();
    }
}
