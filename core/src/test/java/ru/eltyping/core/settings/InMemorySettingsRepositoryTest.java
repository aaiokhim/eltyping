package ru.eltyping.core.settings;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class InMemorySettingsRepositoryTest {

    private InMemorySettingsRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemorySettingsRepository();
    }

    @Test
    void shouldSaveAndFindSetting() {
        repository.save("language.preferred", "ru");

        assertEquals(
            "ru",
            repository.findByKey("language.preferred")
                .orElseThrow()
        );
    }

    @Test
    void shouldReturnEmptyForMissingSetting() {
        assertTrue(
            repository.findByKey("unknown.setting")
                .isEmpty()
        );
    }

    @Test
    void shouldUpdateExistingSetting() {
        repository.save("language.preferred", "ru");
        repository.save("language.preferred", "en");

        assertEquals(
            "en",
            repository.findByKey("language.preferred")
                .orElseThrow()
        );

        assertEquals(1, repository.findAll().size());
    }

    @Test
    void shouldReturnAllSettings() {
        repository.save("language.preferred", "ru");
        repository.save("speech.feedbackEnabled", "true");

        Map<String, String> settings =
            repository.findAll();

        assertEquals(2, settings.size());
        assertEquals("ru",
            settings.get("language.preferred"));
        assertEquals("true",
            settings.get("speech.feedbackEnabled"));
    }

    @Test
    void shouldReturnUnmodifiableMap() {
        repository.save("language.preferred", "ru");

        Map<String, String> settings =
            repository.findAll();

        assertThrows(
            UnsupportedOperationException.class,
            () -> settings.put("new.setting", "value")
        );

        assertEquals(1, repository.findAll().size());
    }

    @Test
    void shouldDeleteSetting() {
        repository.save("language.preferred", "ru");

        repository.delete("language.preferred");

        assertTrue(
            repository.findByKey("language.preferred")
                .isEmpty()
        );

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldRejectInvalidKey() {
        assertThrows(
            IllegalArgumentException.class,
            () -> repository.save("", "ru")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> repository.save("   ", "ru")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> repository.save(null, "ru")
        );
    }

    @Test
    void shouldRejectNullValue() {
        assertThrows(
            NullPointerException.class,
            () -> repository.save(
                "language.preferred", null
            )
        );
    }
}
