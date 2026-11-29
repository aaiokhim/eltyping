package ru.eltyping.core.settings;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class InMemorySettingsRepository
    implements SettingsRepository {

    private final Map<String, String> settings =
        new LinkedHashMap<>();

    @Override
    public void save(String key, String value) {
        validateKey(key);
        Objects.requireNonNull(value, "value");

        settings.put(key, value);
    }

    @Override
    public Optional<String> findByKey(String key) {
        validateKey(key);

        return Optional.ofNullable(settings.get(key));
    }

    @Override
    public Map<String, String> findAll() {
        return Map.copyOf(settings);
    }

    @Override
    public void delete(String key) {
        validateKey(key);

        settings.remove(key);
    }

    private void validateKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException(
                "Setting key must not be empty"
            );
        }
    }
}
