package ru.eltyping.app.ui;

/** Пункт списка: текст и действие по Enter. */
public record Choice(String text, Runnable action) {

    @Override
    public String toString() {
        return text;
    }
}
