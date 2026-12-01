package ru.eltyping.app;


import ru.eltyping.app.text.Texts;

/** Настоящие тексты приложения; профиль можно переключать. */
public final class TestTexts {


    private TestTexts() {
    }

    public static Texts adult() {
        return Texts.load(() -> false);
    }

    public static Texts child() {
        return Texts.load(() -> true);
    }
}
