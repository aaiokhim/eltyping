package ru.eltyping.core.model;

import java.util.Objects;
import java.util.Set;

/**
 * Одно нажатие клавиши в едином формате.
 *
 * <p>Фронтенд собирает его из событий JavaFX и ничего не решает. Правильный ли это
 * ввод, решает ядро. Класс не зависит от JavaFX.
 *
 * <p>ЧЕРНОВИК КОНТРАКТА: поля нужно согласовать с напарником на этапе 1.
 *
 * @param key       физическая клавиша: имя кода клавиши, например "A", "DIGIT1",
 *                  "OPEN_BRACKET", "SPACE", "F1", "NUMPAD5". "UNDEFINED", если клавишу
 *                  определить не удалось
 * @param character набранный символ с учётом раскладки и Shift, например "ф" или "Ф";
 *                  null, если клавиша символа не даёт (F1, стрелки, Escape, Ctrl+буква)
 * @param modifiers зажатые модификаторы
 * @param numpad    клавиша нажата на цифровом блоке
 * @param timeNanos момент нажатия по System.nanoTime(); имеет смысл только разница
 *                  между двумя нажатиями
 */
public record KeyInput(String key, String character, Set<Modifier> modifiers, boolean numpad, long timeNanos) {

    public KeyInput {
        Objects.requireNonNull(key, "key");
        modifiers = Set.copyOf(Objects.requireNonNull(modifiers, "modifiers"));
    }

    /** Клавиша дала символ. */
    public boolean hasCharacter() {
        return character != null;
    }

    /** Зажат ли модификатор. */
    public boolean has(Modifier modifier) {
        return modifiers.contains(modifier);
    }
}
