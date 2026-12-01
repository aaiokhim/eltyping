package ru.eltyping.app.speech;

import java.util.Map;
import java.util.StringJoiner;

import ru.eltyping.app.text.Texts;

/** Превращает символы в слова для озвучки: « » → «пробел», «Ф» → «заглавная ф». */
public final class SpokenChars {

    private static final Map<String, String> NAMES = Map.ofEntries(
        Map.entry(" ", "char.space"),
        Map.entry(".", "char.dot"),
        Map.entry(",", "char.comma"),
        Map.entry("!", "char.exclamation"),
        Map.entry("?", "char.question"),
        Map.entry("-", "char.dash"),
        Map.entry(":", "char.colon"),
        Map.entry(";", "char.semicolon"),
        Map.entry("\"", "char.quote"),
        Map.entry("'", "char.apostrophe"),
        Map.entry("(", "char.parenOpen"),
        Map.entry(")", "char.parenClose"));

    private final Texts text;

    public SpokenChars(Texts text) {
        this.text = text;
    }

    /** Один символ. */
    public String spoken(String ch) {
        String key = NAMES.get(ch);
        if (key != null) {
            return text.get(key);
        }
        int cp = ch.codePointAt(0);
        if (Character.isLetter(cp) && Character.isUpperCase(cp)) {
            return text.get("char.capital", ch.toLowerCase(Texts.LOCALE));
        }
        return ch;
    }

    /** Строка по буквам через запятую: «ф, ы, пробел, в». */
    public String spokenSequence(String s) {
        StringJoiner joiner = new StringJoiner(", ");
        s.codePoints().forEach(cp -> joiner.add(spoken(new String(Character.toChars(cp)))));
        return joiner.toString();
    }
}
