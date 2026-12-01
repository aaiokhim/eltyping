package ru.eltyping.core.model;

import java.util.Objects;
import java.util.Set;

/**
 * Одно засчитанное нажатие в журнале попытки. Из журнала потом считаются ритмичность,
 * ошибки по буквам и другие показатели.
 *
 * @param expectedCharacter что нужно было набрать
 * @param key               физическая клавиша из {@link KeyInput#key()}
 * @param character         набранный символ
 * @param modifiers         зажатые модификаторы
 * @param timeNanos         момент нажатия по System.nanoTime()
 * @param correct           верно ли
 */
public record Keystroke(
    String expectedCharacter,
    String key,
    String character,
    Set<Modifier> modifiers,
    long timeNanos,
    boolean correct
) {
    public Keystroke {
        Objects.requireNonNull(expectedCharacter, "expectedCharacter");
        Objects.requireNonNull(key, "key");
        modifiers = Set.copyOf(Objects.requireNonNull(modifiers, "modifiers"));
    }
}
