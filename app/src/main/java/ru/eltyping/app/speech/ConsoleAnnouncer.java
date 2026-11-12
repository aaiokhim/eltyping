package ru.eltyping.app.speech;

/** Заглушка: печатает сообщения в консоль вместо отправки скринридеру. */
public final class ConsoleAnnouncer implements Announcer {

    @Override
    public void announce(String text, boolean interrupt) {
        System.out.println((interrupt ? "[речь, прервать] " : "[речь, в очередь] ") + text);
    }
}
