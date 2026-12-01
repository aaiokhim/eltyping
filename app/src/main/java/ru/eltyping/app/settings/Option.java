package ru.eltyping.app.settings;

import java.util.List;

/**
 * Настройки, которые листаются стрелками влево и вправо на экране «Настройки».
 * Значения хранятся строками в {@code SettingsRepository} ядра под ключом {@link #key()}.
 * Названия для экрана — в messages.properties: {@code settings.<ключ>} и
 * {@code settings.<ключ>.<значение>}.
 */
public enum Option {
    PROFILE("profile", "adult", "child"),
    LANGUAGE("language", "ru", "en"),
    KEYBOARD("keyboard", "desktop", "laptop"),
    SPEED_UNIT("speedUnit", "chars", "words"),
    SPEECH("speech", "on", "off"),
    THEME("theme", "normal", "contrast"),
    TEXT_SIZE("textSize", "normal", "large", "huge");

    private final String key;
    private final List<String> choices;

    Option(String key, String... values) {
        this.key = key;
        this.choices = List.of(values);
    }

    public String key() {
        return key;
    }

    /** Все значения по порядку; первое — значение по умолчанию. */
    public List<String> choices() {
        return choices;
    }

    public String defaultValue() {
        return choices.get(0);
    }
}
