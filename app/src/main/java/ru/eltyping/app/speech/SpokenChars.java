package ru.eltyping.app.speech;

import java.text.MessageFormat;
import java.util.ResourceBundle;
import java.util.StringJoiner;

/** Превращает символы в слова для озвучки: « » → «пробел», «Ф» → «заглавная ф». */
public final class SpokenChars {

    private final ResourceBundle text;

    public SpokenChars(ResourceBundle text) {
        this.text = text;
    }

    /** Один символ. */
    public String spoken(String ch) {
        switch (ch) {
            case " ":
                return text.getString("char.space");
            case ".":
                return text.getString("char.dot");
            case ",":
                return text.getString("char.comma");
            default:
                break;
        }
        int cp = ch.codePointAt(0);
        if (Character.isLetter(cp) && Character.isUpperCase(cp)) {
            return MessageFormat.format(text.getString("char.capital"), ch.toLowerCase());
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
