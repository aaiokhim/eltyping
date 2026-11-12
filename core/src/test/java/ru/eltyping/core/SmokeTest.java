package ru.eltyping.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Проверяет, что тесты запускаются и русские строки читаются в UTF-8. Удалить, когда появятся настоящие тесты. */
class SmokeTest {
    @Test
    void utf8Works() {
        assertEquals(6, "Привет".length());
    }
}
