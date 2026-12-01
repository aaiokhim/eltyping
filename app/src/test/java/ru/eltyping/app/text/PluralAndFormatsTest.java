package ru.eltyping.app.text;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import ru.eltyping.app.TestTexts;

class PluralAndFormatsTest {

    @Test
    void russianPluralForms() {
        assertEquals("символ", Plural.ru(1, "символ", "символа", "символов"));
        assertEquals("символа", Plural.ru(4, "символ", "символа", "символов"));
        assertEquals("символов", Plural.ru(11, "символ", "символа", "символов"));
        assertEquals("символ", Plural.ru(21, "символ", "символа", "символов"));
        assertEquals("символов", Plural.ru(112, "символ", "символа", "символов"));
        assertEquals("символов", Plural.ru(0, "символ", "символа", "символов"));
    }

    @Test
    void clockAndSpokenDuration() {
        Formats f = new Formats(TestTexts.adult(), false);
        assertEquals("0:41", Formats.clock(41_000));
        assertEquals("2:54", Formats.clock(174_900));
        assertEquals("1:02:05", Formats.clock(3_725_000));
        assertEquals("2 минуты 54 секунды", f.spokenDuration(174_000));
        assertEquals("41 секунда", f.spokenDuration(41_000));
        assertEquals("5 минут", f.spokenDuration(300_000));
        assertEquals("4 ч 10 мин", f.longDuration(15_000_000));
    }

    @Test
    void speedInCharactersOrWords() {
        assertEquals("118 зн/мин", new Formats(TestTexts.adult(), false).speed(118));
        assertEquals("24 сл/мин", new Formats(TestTexts.adult(), true).speed(24));
        assertEquals("118 знаков в минуту", new Formats(TestTexts.adult(), false).spokenSpeed(118));
        assertEquals("21 слово в минуту", new Formats(TestTexts.adult(), true).spokenSpeed(21));
    }

    @Test
    void childProfileGetsInformalText() {
        assertEquals("Набери", TestTexts.child().get("exercise.prompt"));
        assertEquals("Наберите", TestTexts.adult().get("exercise.prompt"));
        assertEquals("Мои курсы", TestTexts.child().get("menu.courses"), "без варианта .child — общий текст");
    }
}
