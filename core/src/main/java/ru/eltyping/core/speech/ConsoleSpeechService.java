package ru.eltyping.core.speech;

import java.io.PrintStream;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

public final class ConsoleSpeechService implements SpeechService {

    private final PrintStream out;
    private final AtomicBoolean closed = new AtomicBoolean(false);

    public ConsoleSpeechService() {
        this(System.out);
    }

    public ConsoleSpeechService(PrintStream out) {
        this.out = Objects.requireNonNull(out, "out");
    }

    @Override
    public void speak(String text, boolean interrupt) {
        if (closed.get() || text == null || text.isBlank()) {
            return;
        }

        out.println(
            "[SPEECH interrupt=" + interrupt + "] " + text
        );
    }

    @Override
    public void close() {
        closed.set(true);
    }
}
