package ru.eltyping.core.settings;

import java.util.Map;
import java.util.Optional;

public interface SettingsRepository {

    void save(String key, String value);

    Optional<String> findByKey(String key);

    Map<String, String> findAll();

    void delete(String key);
}
