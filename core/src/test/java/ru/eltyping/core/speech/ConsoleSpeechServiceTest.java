package ru.eltyping.core.speech;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleSpeechServiceTest {

    private ByteArrayOutputStream output;
    private PrintStream stream;
    private ConsoleSpeechService speech;

    @BeforeEach
    void setUp() {
        output = new ByteArrayOutputStream();
        stream = new PrintStream(
            output,
            true,
            StandardCharsets.UTF_8
        );
        speech = new ConsoleSpeechService(stream);
    }

    @AfterEach
    void tearDown() {
        speech.close();
        stream.close();
    }

    @Test
    void shouldPrintSpeechMessage() {
        speech.speak("Верно", false);

        assertEquals(
            "[SPEECH interrupt=false] Верно"
                + System.lineSeparator(),
            output.toString(StandardCharsets.UTF_8)
        );
    }

    @Test
    void shouldPrintInterruptFlag() {
        speech.speak("Ошибка", true);

        assertTrue(
            output.toString(StandardCharsets.UTF_8)
                .contains("interrupt=true")
        );
    }

    @Test
    void shouldIgnoreNullAndBlankText() {
        speech.speak(null, false);
        speech.speak("", false);
        speech.speak("   ", true);

        assertEquals(
            "",
            output.toString(StandardCharsets.UTF_8)
        );
    }

    @Test
    void shouldIgnoreMessagesAfterClose() {
        speech.speak("Первое сообщение", false);
        speech.close();
        speech.speak("Второе сообщение", false);

        String result = output.toString(
            StandardCharsets.UTF_8
        );

        assertTrue(result.contains("Первое сообщение"));
        assertFalse(result.contains("Второе сообщение"));
    }

    @Test
    void shouldRejectNullOutputStream() {
        assertThrows(
            NullPointerException.class,
            () -> new ConsoleSpeechService(null)
        );
    }
}
