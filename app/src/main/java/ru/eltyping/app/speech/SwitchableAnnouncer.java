package ru.eltyping.app.speech;

import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Отправляет сообщения, только пока включена настройка «Речь тренажёра».
 * Скринридер при этом продолжает читать фокус сам: выключается только то, что шлёт ElTyping.
 */
public final class SwitchableAnnouncer implements Announcer {

    private final Announcer target;
    private final BooleanSupplier enabled;

    public SwitchableAnnouncer(Announcer target, BooleanSupplier enabled) {
        this.target = Objects.requireNonNull(target);
        this.enabled = Objects.requireNonNull(enabled);
    }

    @Override
    public void announce(String text, boolean interrupt) {
        if (enabled.getAsBoolean() && text != null && !text.isBlank()) {
            target.announce(text, interrupt);
        }
    }

    /** Отправить, даже если речь выключена: последнее сообщение «Речь выключена». */
    public void announceAlways(String text, boolean interrupt) {
        target.announce(text, interrupt);
    }
}
