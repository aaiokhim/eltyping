package ru.eltyping.app.exercise;

import java.util.Arrays;
import java.util.List;

import ru.eltyping.app.text.Texts;

/**
 * Инструкция по частям (Alt+Вверх, Alt+Вниз). Часть — одно предложение.
 * Первое нажатие Alt+Вниз читает первую часть.
 */
public final class InstructionReader {

    private final List<String> parts;
    private final Texts t;
    private int index = -1;

    public InstructionReader(String instruction, Texts t) {
        this.parts = split(instruction);
        this.t = t;
    }

    /** Делит текст на предложения: после «.», «!», «?» и пробела. */
    public static List<String> split(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return Arrays.stream(text.trim().split("(?<=[.!?…])\\s+"))
            .map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    public List<String> parts() {
        return parts;
    }

    /** Следующая часть; после последней — «Конец инструкции». */
    public String next() {
        if (parts.isEmpty()) {
            return t.get("instruction.none");
        }
        if (index >= parts.size() - 1) {
            index = parts.size();
            return t.get("instruction.end");
        }
        index++;
        return parts.get(index);
    }

    /** Предыдущая часть; перед первой — «Начало инструкции». */
    public String previous() {
        if (parts.isEmpty()) {
            return t.get("instruction.none");
        }
        if (index <= 0) {
            index = -1;
            return t.get("instruction.start");
        }
        index--;
        return parts.get(index);
    }
}
