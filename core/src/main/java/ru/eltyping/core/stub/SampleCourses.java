package ru.eltyping.core.stub;

import java.util.List;

import ru.eltyping.core.course.Course;
import ru.eltyping.core.course.InMemoryCourseRepository;
import ru.eltyping.core.course.Lesson;
import ru.eltyping.core.course.LessonType;

/**
 * Тестовые курсы для экранов, пока нет загрузки уроков из JSON.
 * Те же поля, что и в формате урока: потом эти данные переедут в файлы.
 */
public final class SampleCourses {

    public static final String RU_BASICS = "ru-basics";
    public static final String EN_HOME_ROW = "en-home-row";

    private SampleCourses() {
    }

    public static List<Course> courses() {
        return List.of(
            new Course(RU_BASICS, "Русский язык: основы слепой печати", "ru", "ЙЦУКЕН",
                "Основной ряд, затем остальные буквы, слова и предложения"),
            new Course(EN_HOME_ROW, "English: home row", "en", "QWERTY",
                "Пробные уроки на английской раскладке"));
    }

    public static List<Lesson> lessons() {
        return List.of(
            new Lesson("ru-01-fyva", 1, RU_BASICS, 1, "Основной ряд: Ф Ы В А", "ru", "ЙЦУКЕН",
                LessonType.LETTERS, List.of("Ф", "Ы", "В", "А"), "фыва ",
                new Lesson.Instructions(
                    "Поставь пальцы левой руки на Ф, Ы, В, А. Набирай, что слышишь.",
                    "Пальцы левой руки на клавишах Ф, Ы, В, А. Наберите строку."),
                List.of("фыва фыва", "авыф авыф", "фа ва ыв аф")),
            new Lesson("ru-02-oldzh", 1, RU_BASICS, 2, "Основной ряд: О Л Д Ж", "ru", "ЙЦУКЕН",
                LessonType.LETTERS, List.of("О", "Л", "Д", "Ж"), "олдж ",
                new Lesson.Instructions(
                    "Поставь пальцы правой руки на О, Л, Д, Ж. Набирай, что слышишь.",
                    "Пальцы правой руки на клавишах О, Л, Д, Ж. Наберите строку."),
                List.of("олдж олдж", "ждло ждло", "ол дж ло жд")),
            new Lesson("ru-03-p-r", 1, RU_BASICS, 3, "Буквы П и Р", "ru", "ЙЦУКЕН",
                LessonType.LETTERS, List.of("П", "Р"), "фывапролдж ",
                new Lesson.Instructions(
                    "Сегодня учим П и Р. П — левый указательный палец, справа от А. Р — правый, слева от О.",
                    "Новые клавиши: П и Р. П — указательный палец левой руки, справа от А. "
                        + "Р — указательный палец правой руки, слева от О."),
                List.of("пара рор пап рап", "апр рпа пра")),
            new Lesson("ru-04-words", 1, RU_BASICS, 4, "Слова из основного ряда", "ru", "ЙЦУКЕН",
                LessonType.WORDS, List.of(), "фывапролдж ",
                new Lesson.Instructions(
                    "Новых букв сегодня нет. Набери слова из знакомых букв.",
                    "Новых клавиш нет. Наберите слова из букв основного ряда."),
                List.of("папа лапа дала", "вода жара пора")),
            new Lesson("en-01-asdf", 1, EN_HOME_ROW, 1, "Home row: A S D F", "en", "QWERTY",
                LessonType.LETTERS, List.of("A", "S", "D", "F"), "asdf ",
                new Lesson.Instructions(
                    "Put your left fingers on A, S, D, F.",
                    "Place your left fingers on A, S, D, F and type the line."),
                List.of("asdf asdf", "fdsa fdsa")));
    }

    public static InMemoryCourseRepository repository() {
        return new InMemoryCourseRepository(courses(), lessons());
    }
}
