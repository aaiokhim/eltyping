package ru.eltyping.app.speech;

import ru.eltyping.core.speech.TolkSpeechService;

public final class TolkAnnouncer
    implements Announcer, AutoCloseable {

    private final TolkSpeechService speech =
        new TolkSpeechService();

    @Override
    public void announce(String text, boolean interrupt) {
        speech.speak(text, interrupt);
    }

    @Override
    public void close() {
        speech.close();
    }
}
