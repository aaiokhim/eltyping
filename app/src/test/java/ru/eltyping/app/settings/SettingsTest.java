package ru.eltyping.app.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import ru.eltyping.core.settings.InMemorySettingsRepository;

class SettingsTest {

    private final InMemorySettingsRepository repo = new InMemorySettingsRepository();
    private final Settings settings = new Settings(repo);

    @Test
    void defaultsAreFirstValues() {
        assertEquals("adult", settings.get(Option.PROFILE));
        assertTrue(settings.speechOn());
        assertFalse(settings.child());
        assertFalse(settings.firstRunDone());
    }

    @Test
    void cycleGoesRoundBothWays() {
        assertEquals("large", settings.cycle(Option.TEXT_SIZE, 1));
        assertEquals("huge", settings.cycle(Option.TEXT_SIZE, 1));
        assertEquals("normal", settings.cycle(Option.TEXT_SIZE, 1));
        assertEquals("huge", settings.cycle(Option.TEXT_SIZE, -1));
        assertEquals("huge", repo.findByKey("textSize").orElseThrow(), "сохраняется сразу");
    }

    @Test
    void unknownStoredValueFallsBackToDefault() {
        repo.save("theme", "purple");
        assertEquals("normal", settings.get(Option.THEME));
        assertThrows(IllegalArgumentException.class, () -> settings.set(Option.THEME, "purple"));
    }

    @Test
    void accountAndFirstRun() {
        settings.signIn("anna@example.com");
        settings.markFirstRunDone();
        assertEquals("anna@example.com", settings.account().orElseThrow());
        assertTrue(settings.firstRunDone());
        settings.signOut();
        assertTrue(settings.account().isEmpty());
    }
}
