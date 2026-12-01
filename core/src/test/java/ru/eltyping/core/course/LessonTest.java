package ru.eltyping.core.course;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

class LessonTest {

    private static Lesson lesson(String allowed, String... lines) {
        return new Lesson("ru-05-words", 1, "ru-basics", 5, "Слова", "ru", "ЙЦУКЕН", LessonType.WORDS,
            null, allowed, new Lesson.Instructions("ребёнок", "взрослый"), List.of(lines));
    }

    @Test
    void shouldAcceptLinesWithAllowedKeys() {
        Lesson lesson = lesson("фывапролдж ", "папа лапа", "Вода");
        assertEquals(List.of(), lesson.newKeys());
        assertEquals(13, lesson.totalLength());
    }

    @Test
    void shouldReportCharacterOutsideAllowedKeys() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
            () -> lesson("фывапролдж ", "папа", "пароль"));
        assertTrue(e.getMessage().contains("line 2"));
        assertTrue(e.getMessage().contains("«ь»"));
    }

    @Test
    void shouldRequireSpaceInAllowedKeys() {
        assertThrows(IllegalArgumentException.class, () -> lesson("фывапролдж", "папа лапа"));
    }

    @Test
    void shouldSkipCheckWithoutAllowedKeys() {
        assertEquals(1, lesson(null, "щука").lines().size());
    }

    @Test
    void shouldRejectEmptyLines() {
        assertThrows(IllegalArgumentException.class, () -> lesson(null));
        assertThrows(IllegalArgumentException.class, () -> lesson(null, ""));
    }

    @Test
    void shouldReadLessonTypeFromJsonName() {
        assertEquals(LessonType.LETTERS, LessonType.fromJson("letters"));
        assertTrue(LessonType.LETTERS.readByLetters());
        assertFalse(LessonType.WORDS.readByLetters());
        assertEquals("sentences", LessonType.SENTENCES.jsonName());
    }

    @Test
    void shouldPickInstructionForProfile() {
        Lesson.Instructions i = new Lesson.Instructions("ребёнок", "взрослый");
        assertEquals("ребёнок", i.forChild(true));
        assertEquals("взрослый", i.forChild(false));
    }
}
