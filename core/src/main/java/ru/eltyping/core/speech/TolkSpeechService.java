
package ru.eltyping.core.speech;

import com.davykager.tolk.Tolk;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

public final class TolkSpeechService implements SpeechService {
    private final ExecutorService worker =
        Executors.newSingleThreadExecutor(r -> {
            Thread thread = new Thread(r, "tolk-worker");
            thread.setDaemon(true);
            return thread;
        });

    private final AtomicBoolean closed = new AtomicBoolean(false);

    // Используется только в потоке worker.
    private boolean initialized = false;

    public TolkSpeechService() {
        worker.execute(() -> {
            try {
                Tolk.load();
                initialized = true;

                System.out.println(
                    "Tolk initialized. Screen reader: "
                        + Tolk.detectScreenReader()
                );

            } catch (RuntimeException | LinkageError e) {
                System.err.println("Tolk initialization failed: " + e);
            }
        });
    }

    @Override
    public void speak(String text, boolean interrupt) {
        if (closed.get() || text == null || text.isBlank()) {
            return;
        }

        try {
            worker.execute(() -> {
                if (!initialized) {
                    System.err.println("Tolk is not initialized");
                    return;
                }

                try {
                    boolean success = Tolk.output(text, interrupt);

                    if (!success) {
                        System.err.println(
                            "Speech output failed: " + text
                        );
                    }
                } catch (RuntimeException | LinkageError e) {
                    System.err.println("Speech error: " + e);
                }
            });
        } catch (RejectedExecutionException ignored) {
            // Сервис уже закрывается.
        }
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }

        worker.execute(() -> {
            if (initialized) {
                Tolk.unload();
                initialized = false;
                System.out.println("Tolk unloaded");
            }
        });

        worker.shutdown();
    }
}
