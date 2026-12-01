package ru.eltyping.core.course;

import java.util.Locale;

/** Тип упражнения в уроке. В JSON пишется строчными буквами: letters, words, sentences. */
public enum LessonType {

    /** Буквы и их сочетания. Оставшийся текст озвучивается по буквам. */
    LETTERS,

    /** Отдельные слова. Оставшийся текст озвучивается текстом. */
    WORDS,

    /** Предложения с пунктуацией. Оставшийся текст озвучивается текстом. */
    SENTENCES;

    /** Озвучивать ли оставшийся текст строки по буквам (Alt+Enter в упражнении). */
    public boolean readByLetters() {
        return this == LETTERS;
    }

    /** Имя типа в JSON-файле урока. */
    public String jsonName() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Тип по имени из JSON-файла урока. */
    public static LessonType fromJson(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Lesson type must not be empty");
        }
        return valueOf(name.trim().toUpperCase(Locale.ROOT));
    }
}
