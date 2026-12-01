package ru.eltyping.core.course;

import java.util.List;
import java.util.Objects;

/**
 * Урок в формате, согласованном на этапе 1.
 *
 * @param id           постоянный идентификатор урока, например "ru-04-p-r"; никогда не меняется
 * @param version      растёт, когда меняется текст задания; попытки сравниваются только внутри версии
 * @param courseId     id курса, к которому относится урок
 * @param order        место урока в курсе, начиная с 1
 * @param title        название урока: «Буквы П и Р»
 * @param language     язык: "ru", "en"
 * @param layout       раскладка: "ЙЦУКЕН", "QWERTY"
 * @param type         тип упражнения
 * @param newKeys      новые клавиши урока; пусто, если урок тренирует изученное
 * @param allowedKeys  все символы, которые разрешено использовать в строках (строчные; заглавные
 *                     разрешены вместе со строчными, пробел и знаки перечисляются явно);
 *                     null — не проверять
 * @param instructions инструкция для ребёнка и для взрослого
 * @param lines        строки задания, по одной на экран
 */
public record Lesson(
    String id,
    int version,
    String courseId,
    int order,
    String title,
    String language,
    String layout,
    LessonType type,
    List<String> newKeys,
    String allowedKeys,
    Instructions instructions,
    List<String> lines
) {

    /** Инструкция в двух вариантах обращения. */
    public record Instructions(String child, String adult) {
        public Instructions {
            Objects.requireNonNull(child, "child");
            Objects.requireNonNull(adult, "adult");
        }

        /** Вариант для профиля: true — ребёнок, false — взрослый. */
        public String forChild(boolean child) {
            return child ? this.child : this.adult;
        }
    }

    public Lesson {
        requireText(id, "id");
        requireText(courseId, "courseId");
        requireText(title, "title");
        requireText(language, "language");
        requireText(layout, "layout");
        if (version < 1) {
            throw new IllegalArgumentException("Lesson " + id + ": version must be positive");
        }
        if (order < 1) {
            throw new IllegalArgumentException("Lesson " + id + ": order must be positive");
        }
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(instructions, "instructions");
        newKeys = newKeys == null ? List.of() : List.copyOf(newKeys);
        Objects.requireNonNull(lines, "lines");
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("Lesson " + id + ": lines must not be empty");
        }
        lines = List.copyOf(lines);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isEmpty()) {
                throw new IllegalArgumentException("Lesson " + id + ", line " + (i + 1) + ": line is empty");
            }
            if (allowedKeys != null) {
                checkAllowed(id, i + 1, line, allowedKeys);
            }
        }
    }

    /** Сколько символов во всех строках вместе. */
    public int totalLength() {
        return lines.stream().mapToInt(String::length).sum();
    }

    /**
     * Проверка урока при загрузке: в строках нет символов, которых нет в allowedKeys.
     * Ловит опечатки автора урока, пользователь эту проверку не видит.
     */
    private static void checkAllowed(String id, int lineNumber, String line, String allowed) {
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            boolean ok = allowed.indexOf(c) >= 0 || allowed.indexOf(Character.toLowerCase(c)) >= 0;
            if (!ok) {
                throw new IllegalArgumentException("Lesson " + id + ", line " + lineNumber
                    + ": character «" + c + "» is not in allowedKeys");
            }
        }
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Lesson " + name + " must not be empty");
        }
    }
}
