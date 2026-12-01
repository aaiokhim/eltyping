package ru.eltyping.app.input;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import ru.eltyping.core.model.KeyInput;
import ru.eltyping.core.model.Modifier;

/**
 * Склеивает события JavaFX в одно {@link KeyInput}.
 *
 * <p>JavaFX сообщает о нажатии двумя событиями: KEY_PRESSED (какая клавиша и какие
 * модификаторы) и KEY_TYPED (какой символ получился). Например, Shift+A при русской
 * раскладке даёт KEY_PRESSED с кодом A и Shift, затем KEY_TYPED с символом «Ф».
 *
 * <p>Правила:
 * <ul>
 *   <li>Отдельное нажатие Shift, Ctrl, Alt, Win/Cmd не считается вводом.</li>
 *   <li>Клавиши, которые не дают символ (F1–F12, стрелки, Escape, Enter, Tab, Backspace,
 *       сочетания с Ctrl или Win/Cmd), передаются сразу, без символа.</li>
 *   <li>Остальные ждут KEY_TYPED и передаются вместе с символом. Время берётся
 *       из момента нажатия, а не из момента появления символа.</li>
 *   <li>Если символ так и не пришёл (например, мёртвая клавиша для ударения), нажатие
 *       передаётся без символа, когда клавишу отпустят или нажмут следующую.</li>
 * </ul>
 */
public final class KeyInputCollector {

    private record Pending(KeyCode code, Set<Modifier> modifiers, long timeNanos) {
    }

    private static final Set<KeyCode> NON_TEXT_KEYS = EnumSet.of(
            KeyCode.ESCAPE, KeyCode.ENTER, KeyCode.TAB, KeyCode.BACK_SPACE, KeyCode.DELETE,
            KeyCode.INSERT, KeyCode.CAPS, KeyCode.NUM_LOCK, KeyCode.SCROLL_LOCK,
            KeyCode.PRINTSCREEN, KeyCode.PAUSE, KeyCode.CONTEXT_MENU, KeyCode.WINDOWS,
            KeyCode.COMMAND);

    private static final Set<KeyCode> NUMPAD_OPERATORS = EnumSet.of(
            KeyCode.DIVIDE, KeyCode.MULTIPLY, KeyCode.SUBTRACT, KeyCode.ADD,
            KeyCode.DECIMAL, KeyCode.SEPARATOR);

    private final Consumer<KeyInput> sink;
    private final LongSupplier clock;
    private Pending pending;

    /** @param sink кому передавать готовые нажатия */
    public KeyInputCollector(Consumer<KeyInput> sink) {
        this(sink, System::nanoTime);
    }

    /** Для тестов: часы можно подменить. */
    KeyInputCollector(Consumer<KeyInput> sink, LongSupplier clock) {
        this.sink = Objects.requireNonNull(sink);
        this.clock = Objects.requireNonNull(clock);
    }

    /**
     * Перехватывает все нажатия в окне. События нажатия и символа поглощаются,
     * чтобы, например, Tab не уводил фокус с задания.
     */
    public void attachTo(Scene scene) {
        scene.addEventFilter(KeyEvent.ANY, this::handle);
    }

    /**
     * Обработать одно событие клавиатуры. Нажатие и символ поглощаются, отпускание — нет.
     * Так Navigator передаёт сюда события, только пока открыт экран упражнения.
     */
    public void handle(KeyEvent e) {
        if (e.getEventType() == KeyEvent.KEY_PRESSED) {
            onPressed(e.getCode(), modifiersOf(e));
            e.consume();
        } else if (e.getEventType() == KeyEvent.KEY_TYPED) {
            onTyped(e.getCharacter());
            e.consume();
        } else if (e.getEventType() == KeyEvent.KEY_RELEASED) {
            onReleased(e.getCode());
        }
    }

    /** Забыть нажатие, которое ждёт символа: при смене экрана оно уже не нужно. */
    public void reset() {
        pending = null;
    }

    /**
     * Нажатие без символа — для экранов, где ввода нет и нужно только узнать команду
     * (F1, Alt+Home, Escape…). Символ там не важен, поэтому KEY_TYPED не ждём.
     */
    public static KeyInput withoutCharacter(KeyEvent e) {
        return new KeyInput(e.getCode().name(), null, modifiersOf(e), isNumpad(e.getCode()), System.nanoTime());
    }

    void onPressed(KeyCode code, Set<Modifier> modifiers) {
        flushPending();
        if (code.isModifierKey()) {
            return;
        }
        long now = clock.getAsLong();
        if (mayProduceCharacter(code, modifiers)) {
            pending = new Pending(code, modifiers, now);
        } else {
            emit(code, null, modifiers, now);
        }
    }

    void onTyped(String character) {
        if (character == null || character.isEmpty() || character.equals(KeyEvent.CHAR_UNDEFINED)) {
            return;
        }
        // Enter, Tab, Backspace и Ctrl+буква приходят как управляющие символы; их уже передали без символа
        if (character.codePoints().allMatch(Character::isISOControl)) {
            return;
        }
        if (pending != null) {
            emit(pending.code(), character, pending.modifiers(), pending.timeNanos());
            pending = null;
        } else {
            // Символ без нажатия: ввод через системные средства, например палитру символов
            emit(KeyCode.UNDEFINED, character, Set.of(), clock.getAsLong());
        }
    }

    void onReleased(KeyCode code) {
        if (pending != null && pending.code() == code) {
            flushPending();
        }
    }

    private void flushPending() {
        if (pending != null) {
            emit(pending.code(), null, pending.modifiers(), pending.timeNanos());
            pending = null;
        }
    }

    private void emit(KeyCode code, String character, Set<Modifier> modifiers, long timeNanos) {
        sink.accept(new KeyInput(code.name(), character, modifiers, isNumpad(code), timeNanos));
    }

    private static boolean mayProduceCharacter(KeyCode code, Set<Modifier> modifiers) {
        if (modifiers.contains(Modifier.META)) {
            return false;
        }
        // Ctrl+Alt на Windows — это AltGr, он даёт символы; просто Ctrl — нет
        if (modifiers.contains(Modifier.CTRL) && !modifiers.contains(Modifier.ALT)) {
            return false;
        }
        if (code == KeyCode.SPACE) {
            return true;
        }
        return !(NON_TEXT_KEYS.contains(code) || code.isFunctionKey() || code.isNavigationKey()
                || code.isArrowKey() || code.isMediaKey());
    }

    private static boolean isNumpad(KeyCode code) {
        return code.name().startsWith("NUMPAD") || NUMPAD_OPERATORS.contains(code) || code.isKeypadKey();
    }

    private static Set<Modifier> modifiersOf(KeyEvent e) {
        Set<Modifier> result = EnumSet.noneOf(Modifier.class);
        if (e.isShiftDown()) {
            result.add(Modifier.SHIFT);
        }
        if (e.isControlDown()) {
            result.add(Modifier.CTRL);
        }
        if (e.isAltDown()) {
            result.add(Modifier.ALT);
        }
        if (e.isMetaDown()) {
            result.add(Modifier.META);
        }
        return result;
    }
}
