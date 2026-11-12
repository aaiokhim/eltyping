package ru.eltyping.app;

/**
 * Точка входа. Отдельный класс, не наследующий Application: так приложение
 * запускается и из установщика, где JavaFX лежит рядом с программой, а не в модулях.
 */
public final class Launcher {
    private Launcher() {
    }

    public static void main(String[] args) {
        ElTypingApp.main(args);
    }
}
