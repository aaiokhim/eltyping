package ru.eltyping.app.keys;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import ru.eltyping.core.model.KeyInput;
import ru.eltyping.core.model.Modifier;

class KeyMapTest {

    private static KeyInput key(String key, String ch, Modifier... mods) {
        return new KeyInput(key, ch, Set.of(mods), false, 0);
    }

    @Test
    void altSpaceAndF2RepeatTheScreenEverywhere() {
        assertEquals(Optional.of(Command.REPEAT_SCREEN), KeyMap.command(key("SPACE", " ", Modifier.ALT), true));
        assertEquals(Optional.of(Command.REPEAT_SCREEN), KeyMap.command(key("F2", null), true));
        assertEquals(Optional.of(Command.REPEAT_SCREEN), KeyMap.command(key("SPACE", null, Modifier.ALT), false));
    }

    @Test
    void plainSpaceInExerciseIsInputNotCommand() {
        assertTrue(KeyMap.command(key("SPACE", " "), true).isEmpty());
    }

    @Test
    void escapeIsBackButAltEscapeBelongsToWindows() {
        assertEquals(Optional.of(Command.BACK), KeyMap.command(key("ESCAPE", null), true));
        assertTrue(KeyMap.command(key("ESCAPE", null, Modifier.ALT), true).isEmpty());
    }

    @Test
    void altEnterIsRemainingOnlyInExercise() {
        assertEquals(Optional.of(Command.REMAINING), KeyMap.command(key("ENTER", null, Modifier.ALT), true));
        assertTrue(KeyMap.command(key("ENTER", null, Modifier.ALT), false).isEmpty());
        assertTrue(KeyMap.command(key("ENTER", null), true).isEmpty());
    }

    @Test
    void plainHomeIsLeftToListsAltHomeIsMainMenu() {
        assertTrue(KeyMap.command(key("HOME", null), false).isEmpty());
        assertEquals(Optional.of(Command.HOME), KeyMap.command(key("HOME", null, Modifier.ALT), false));
    }

    @Test
    void instructionPartsAndHelpAndClose() {
        assertEquals(Optional.of(Command.INSTRUCTION_NEXT), KeyMap.command(key("DOWN", null, Modifier.ALT), true));
        assertEquals(Optional.of(Command.INSTRUCTION_PREVIOUS), KeyMap.command(key("UP", null, Modifier.ALT), false));
        assertTrue(KeyMap.command(key("DOWN", null), false).isEmpty(), "простые стрелки — спискам");
        assertEquals(Optional.of(Command.HELP), KeyMap.command(key("F1", null, Modifier.ALT), true));
        assertEquals(Optional.of(Command.HELP), KeyMap.command(key("F1", null), false));
        assertEquals(Optional.of(Command.CLOSE), KeyMap.command(key("F4", null, Modifier.ALT), true));
    }

    @Test
    void ctrlAndAltGrAreNeverCommands() {
        assertTrue(KeyMap.command(key("F1", null, Modifier.CTRL), false).isEmpty());
        assertTrue(KeyMap.command(key("SPACE", " ", Modifier.CTRL, Modifier.ALT), true).isEmpty());
    }
}
