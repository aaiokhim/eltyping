package ru.eltyping.app.keys;

import java.util.Optional;

import ru.eltyping.core.model.KeyInput;
import ru.eltyping.core.model.Modifier;

/**
 * Какие нажатия — команды. Таблица «ElTyping — клавиши и сочетания».
 *
 * <p>В упражнении всё без Alt — ввод, поэтому команды там нажимаются с Alt. Исключения:
 * Esc (пауза) и F1, F2 — они не дают символа и вводом не бывают. На остальных экранах
 * F1 и F2 работают и без Alt, а стрелки, Enter, Tab, Home и End остаются стандартным
 * элементам JavaFX: их не перехватываем.
 *
 * <p>Ctrl нигде не используем: он останавливает речь NVDA. Ctrl+Alt — это AltGr, ввод.
 */
public final class KeyMap {

    private KeyMap() {
    }

    /**
     * @param in       нажатие
     * @param exercise нажатие сделано на экране упражнения
     * @return команда или пусто, если нажатие не команда
     */
    public static Optional<Command> command(KeyInput in, boolean exercise) {
        if (in.has(Modifier.CTRL) || in.has(Modifier.META)) {
            return Optional.empty();
        }
        boolean alt = in.has(Modifier.ALT);
        Command c = switch (in.key()) {
            case "F1" -> Command.HELP;
            case "F2" -> Command.REPEAT_SCREEN;
            case "SPACE" -> alt ? Command.REPEAT_SCREEN : null;
            case "UP" -> alt ? Command.INSTRUCTION_PREVIOUS : null;
            case "DOWN" -> alt ? Command.INSTRUCTION_NEXT : null;
            case "HOME" -> alt ? Command.HOME : null;
            case "ENTER" -> alt && exercise ? Command.REMAINING : null;
            case "ESCAPE" -> alt ? null : Command.BACK;
            case "F4" -> alt ? Command.CLOSE : null;
            default -> null;
        };
        return Optional.ofNullable(c);
    }
}
