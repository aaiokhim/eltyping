package ru.eltyping.app.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.eltyping.core.model.KeyInput;
import ru.eltyping.core.model.Modifier;

class KeyInputCollectorTest {

    private final List<KeyInput> out = new ArrayList<>();
    private final AtomicLong clock = new AtomicLong();
    private KeyInputCollector collector;

    @BeforeEach
    void setUp() {
        collector = new KeyInputCollector(out::add, clock::get);
    }

    @Test
    void shiftPlusLetterGivesOneInputWithCapital() {
        clock.set(100);
        collector.onPressed(KeyCode.SHIFT, Set.of(Modifier.SHIFT));
        clock.set(200);
        collector.onPressed(KeyCode.A, Set.of(Modifier.SHIFT));
        clock.set(250);
        collector.onTyped("Ф");
        collector.onReleased(KeyCode.A);
        collector.onReleased(KeyCode.SHIFT);

        assertEquals(1, out.size());
        KeyInput in = out.get(0);
        assertEquals("A", in.key());
        assertEquals("Ф", in.character());
        assertTrue(in.has(Modifier.SHIFT));
        assertEquals(200, in.timeNanos(), "время берётся из момента нажатия");
    }

    @Test
    void functionKeyIsSentAtOnceWithoutCharacter() {
        collector.onPressed(KeyCode.F1, Set.of());

        assertEquals(1, out.size());
        assertEquals("F1", out.get(0).key());
        assertNull(out.get(0).character());
    }

    @Test
    void enterIsSentOnceAndItsControlCharacterIsIgnored() {
        collector.onPressed(KeyCode.ENTER, Set.of());
        collector.onTyped("\r");

        assertEquals(1, out.size());
        assertFalse(out.get(0).hasCharacter());
    }

    @Test
    void ctrlPlusLetterHasNoCharacter() {
        collector.onPressed(KeyCode.I, Set.of(Modifier.CTRL));
        collector.onTyped("\t");

        assertEquals(1, out.size());
        assertEquals("I", out.get(0).key());
        assertFalse(out.get(0).hasCharacter());
    }

    @Test
    void spaceGivesSpaceCharacter() {
        collector.onPressed(KeyCode.SPACE, Set.of());
        collector.onTyped(" ");

        assertEquals(" ", out.get(0).character());
    }

    @Test
    void keyWithoutCharacterIsSentWhenReleased() {
        collector.onPressed(KeyCode.DEAD_ACUTE, Set.of());
        assertTrue(out.isEmpty());

        collector.onReleased(KeyCode.DEAD_ACUTE);

        assertEquals(1, out.size());
        assertFalse(out.get(0).hasCharacter());
    }

    @Test
    void numpadDigitIsMarked() {
        collector.onPressed(KeyCode.NUMPAD5, Set.of());
        collector.onTyped("5");

        assertTrue(out.get(0).numpad());
        assertEquals("5", out.get(0).character());
    }

    @Test
    void lonelyModifierIsNotInput() {
        collector.onPressed(KeyCode.SHIFT, Set.of(Modifier.SHIFT));
        collector.onReleased(KeyCode.SHIFT);

        assertTrue(out.isEmpty());
    }
}
