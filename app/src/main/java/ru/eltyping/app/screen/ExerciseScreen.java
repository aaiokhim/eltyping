package ru.eltyping.app.screen;

import java.text.MessageFormat;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import ru.eltyping.app.input.KeyInputCollector;
import ru.eltyping.app.prototype.PrototypeChecker;
import ru.eltyping.app.speech.Announcer;
import ru.eltyping.app.speech.SpokenChars;
import ru.eltyping.core.model.KeyInput;
import ru.eltyping.core.model.Modifier;

/**
 * Экран упражнения для прототипа этапа 0: инструкция, задание, ответ на каждое нажатие.
 *
 * <p>Горячие клавиши: F1 или Ctrl+I — повторить инструкцию, Escape — выйти.
 * Ctrl+I — запасной вариант, потому что на ноутбуках F1 часто работает только с Fn.
 */
public final class ExerciseScreen {

    private static final List<String> STATUS_STYLES = List.of("status-ok", "status-error");

    private final ResourceBundle text;
    private final Announcer announcer;
    private final SpokenChars spoken;
    private final Runnable onExit;
    private final PrototypeChecker checker;

    private final Label instruction = new Label();
    private final Label task = new Label();
    private final Label status = new Label();
    private final Label hint = new Label();
    private final VBox root;

    public ExerciseScreen(ResourceBundle text, Announcer announcer, String taskText, Runnable onExit) {
        this.text = Objects.requireNonNull(text);
        this.announcer = Objects.requireNonNull(announcer);
        this.onExit = Objects.requireNonNull(onExit);
        this.spoken = new SpokenChars(text);
        this.checker = new PrototypeChecker(taskText);

        instruction.setText(text.getString("exercise.instruction"));
        instruction.setWrapText(true);
        instruction.getStyleClass().add("instruction");

        task.getStyleClass().add("task");
        task.setFocusTraversable(true);

        status.getStyleClass().add("status");

        hint.setText(text.getString("exercise.keys.hint"));
        hint.setWrapText(true);
        hint.getStyleClass().add("hint");

        root = new VBox(instruction, task, status, hint);
        root.getStyleClass().add("root-pane");

        refreshTask();
    }

    public Parent root() {
        return root;
    }

    /** Подключить обработку клавиатуры к окну, в котором показан экран. */
    public void install(Scene scene) {
        new KeyInputCollector(this::onKey).attachTo(scene);
    }

    /** Вызвать после показа окна: ставит фокус на задание и отправляет инструкцию. */
    public void start() {
        task.requestFocus();
        announceInstruction();
    }

    private void onKey(KeyInput in) {
        if ("ESCAPE".equals(in.key())) {
            onExit.run();
            return;
        }
        if ("F1".equals(in.key()) || ("I".equals(in.key()) && in.has(Modifier.CTRL))) {
            announceInstruction();
            return;
        }

        String expected = checker.expected();
        switch (checker.check(in)) {
            case CORRECT -> {
                showStatus(text.getString("exercise.status.ok"), "status-ok");
                announcer.announce(spoken.spoken(checker.expected()), true);
            }
            case WRONG -> {
                String need = spoken.spoken(expected);
                showStatus(MessageFormat.format(text.getString("exercise.status.error"), need), "status-error");
                announcer.announce(MessageFormat.format(text.getString("exercise.wrong"), need), true);
            }
            case FINISHED -> {
                showStatus(text.getString("exercise.status.finished"), "status-ok");
                announcer.announce(text.getString("exercise.finished"), true);
            }
            case IGNORED -> {
                // Клавиша без символа или задание уже выполнено — ничего не делаем
            }
        }
        refreshTask();
    }

    private void announceInstruction() {
        String what = checker.isFinished()
                ? text.getString("exercise.finished")
                : MessageFormat.format(text.getString("exercise.task"), spoken.spokenSequence(checker.remaining()));
        announcer.announce(text.getString("exercise.instruction") + " " + what, false);
    }

    /**
     * Текущий символ показан в квадратных скобках, а не только цветом:
     * «фы[в]а олдж». Пробел показан знаком «␣», чтобы его было видно.
     */
    private void refreshTask() {
        if (checker.isFinished()) {
            task.setText(checker.done());
            task.setAccessibleText(text.getString("exercise.finished"));
            return;
        }
        String current = checker.expected();
        String rest = checker.remaining().substring(current.length());
        String shown = " ".equals(current) ? "␣" : current;
        task.setText(checker.done() + "[" + shown + "]" + rest);
        task.setAccessibleText(MessageFormat.format(text.getString("exercise.task"),
                spoken.spokenSequence(checker.remaining())));
    }

    private void showStatus(String message, String styleClass) {
        status.setText(message);
        status.getStyleClass().removeAll(STATUS_STYLES);
        status.getStyleClass().add(styleClass);
    }
}
