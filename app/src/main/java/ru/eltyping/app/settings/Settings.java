package ru.eltyping.app.settings;

import java.util.Objects;
import java.util.Optional;

import ru.eltyping.core.settings.SettingsRepository;

/**
 * Настройки приложения поверх {@link SettingsRepository} ядра. Сохраняются сразу.
 * Пока ядро держит их в памяти, после перезапуска всё сбрасывается.
 */
public final class Settings {

    private static final String ACCOUNT = "account";
    private static final String FIRST_RUN_DONE = "firstRunDone";

    private final SettingsRepository repository;

    public Settings(SettingsRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    public String get(Option option) {
        return repository.findByKey(option.key())
            .filter(option.choices()::contains)
            .orElse(option.defaultValue());
    }

    public void set(Option option, String value) {
        if (!option.choices().contains(value)) {
            throw new IllegalArgumentException(option + " has no value " + value);
        }
        repository.save(option.key(), value);
    }

    /**
     * Следующее или предыдущее значение по кругу (стрелки вправо и влево).
     *
     * @param step +1 или -1
     * @return новое значение
     */
    public String cycle(Option option, int step) {
        var values = option.choices();
        int i = values.indexOf(get(option));
        String next = values.get(Math.floorMod(i + step, values.size()));
        set(option, next);
        return next;
    }

    public boolean child() {
        return "child".equals(get(Option.PROFILE));
    }

    public boolean speedInWords() {
        return "words".equals(get(Option.SPEED_UNIT));
    }

    public boolean speechOn() {
        return "on".equals(get(Option.SPEECH));
    }

    public boolean laptop() {
        return "laptop".equals(get(Option.KEYBOARD));
    }

    /** Почта, если пользователь вошёл. */
    public Optional<String> account() {
        return repository.findByKey(ACCOUNT);
    }

    public void signIn(String email) {
        repository.save(ACCOUNT, email);
    }

    public void signOut() {
        repository.delete(ACCOUNT);
    }

    public boolean firstRunDone() {
        return repository.findByKey(FIRST_RUN_DONE).isPresent();
    }

    public void markFirstRunDone() {
        repository.save(FIRST_RUN_DONE, "true");
    }
}
