package ru.eltyping.core.course;

/**
 * Курс — набор уроков одного языка. Уроки ссылаются на курс через {@link Lesson#courseId()}.
 *
 * @param id          постоянный идентификатор курса, например "ru-basics"; никогда не меняется
 * @param title       название для экранов и речи: «Русский язык: основы слепой печати»
 * @param language    язык курса: "ru", "en"
 * @param layout      раскладка: "ЙЦУКЕН", "QWERTY"
 * @param description короткое описание для поиска на экране «Мои курсы»; может быть пустым
 */
public record Course(
    String id,
    String title,
    String language,
    String layout,
    String description
) {

    public Course {
        requireText(id, "id");
        requireText(title, "title");
        requireText(language, "language");
        requireText(layout, "layout");
        description = description == null ? "" : description;
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Course " + name + " must not be empty");
        }
    }
}
