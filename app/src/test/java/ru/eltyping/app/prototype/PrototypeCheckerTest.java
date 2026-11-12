package ru.eltyping.app.prototype;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;

import org.junit.jupiter.api.Test;
import ru.eltyping.app.prototype.PrototypeChecker.Outcome;
import ru.eltyping.core.model.KeyInput;

class PrototypeCheckerTest {

    private static KeyInput typed(String ch) {
        return new KeyInput("UNDEFINED", ch, Set.of(), false, 0);
    }

    @Test
    void wrongCharacterKeepsPosition() {
        PrototypeChecker checker = new PrototypeChecker("фы");

        assertEquals(Outcome.WRONG, checker.check(typed("a")));
        assertEquals("ф", checker.expected());
        assertEquals(Outcome.CORRECT, checker.check(typed("ф")));
        assertEquals(Outcome.FINISHED, checker.check(typed("ы")));
        assertEquals(Outcome.IGNORED, checker.check(typed("ы")));
    }

    @Test
    void keyWithoutCharacterIsIgnored() {
        PrototypeChecker checker = new PrototypeChecker("ф");

        assertEquals(Outcome.IGNORED, checker.check(new KeyInput("F1", null, Set.of(), false, 0)));
        assertEquals("ф", checker.expected());
    }
}
