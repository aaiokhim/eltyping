package ru.eltyping.core.speech;

public interface SpeechService extends AutoCloseable {

    void speak(String text, boolean interrupt);

    @Override
    void close();
}
