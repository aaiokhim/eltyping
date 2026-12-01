package ru.eltyping.app.nav;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.Optional;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.eltyping.app.AppContext;
import ru.eltyping.app.exercise.InstructionReader;
import ru.eltyping.app.input.KeyInputCollector;
import ru.eltyping.app.keys.Command;
import ru.eltyping.app.keys.KeyMap;
import ru.eltyping.app.screen.HelpScreen;
import ru.eltyping.app.screen.MainMenuScreen;
import ru.eltyping.app.settings.Option;
import ru.eltyping.core.model.KeyInput;

/**
 * Окно приложения: стопка экранов, общие клавиши и диалог подтверждения.
 *
 * <p>Клавиатура. На обычных экранах перехватываются только команды из {@link KeyMap}
 * (F1, F2, Alt+Пробел, Alt+стрелки, Alt+Home, Esc, Alt+F4); стрелки, Enter, Tab, Home и End
 * получают стандартные элементы JavaFX, и скринридер читает их через UI Automation сам.
 * На экране упражнения все нажатия идут через {@link KeyInputCollector}: всё без Alt — ввод.
 *
 * <p>Диалог работает как в Windows: Enter — да, Esc — нет.
 */
public final class Navigator {

    private final AppContext ctx;
    private final StackPane rootPane = new StackPane();
    private final Scene scene;
    private final Deque<Screen> stack = new ArrayDeque<>();
    private final KeyInputCollector collector = new KeyInputCollector(this::onTyping);

    private Node dialog;
    private Runnable dialogYes;
    private Runnable dialogNo;

    public Navigator(AppContext ctx, Stage stage) {
        this.ctx = Objects.requireNonNull(ctx);
        rootPane.getStyleClass().add("app-root");
        scene = new Scene(rootPane, 1100, 720);
        scene.getStylesheets().add(
            Objects.requireNonNull(Navigator.class.getResource("/ru/eltyping/app/css/theme.css")).toExternalForm());
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::onPressed);
        scene.addEventFilter(KeyEvent.KEY_TYPED, this::onOtherKeyEvent);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, this::onOtherKeyEvent);
        // Крестик окна и Alt+F4, которые Windows обрабатывает сама, идут через тот же вопрос
        stage.setOnCloseRequest(e -> {
            e.consume();
            requestClose();
        });
        applyAppearance();
    }

    public Scene scene() {
        return scene;
    }

    public Screen current() {
        return stack.peek();
    }

    /** Открыть экран поверх текущего; Esc вернёт назад. */
    public void open(Screen screen) {
        hideCurrent();
        stack.push(screen);
        show(screen);
    }

    /** Заменить текущий экран: Esc с нового вернёт туда, куда вёл бы со старого. */
    public void replaceTop(Screen screen) {
        hideCurrent();
        stack.poll();
        stack.push(screen);
        show(screen);
    }

    /**
     * Начать стопку заново. Показывается последний экран, Esc ведёт по цепочке назад.
     * Например, после упражнения: главное меню → список уроков → итоги.
     */
    public void replaceAll(Screen... chain) {
        hideCurrent();
        stack.clear();
        for (Screen s : chain) {
            stack.push(s);
        }
        show(stack.peek());
    }

    /** Назад; на нижнем экране стопки ничего не делает. */
    public void back() {
        if (stack.size() <= 1) {
            return;
        }
        hideCurrent();
        stack.pop();
        show(stack.peek());
    }

    public void home() {
        replaceAll(new MainMenuScreen(ctx));
    }

    /** Alt+F4, крестик, «Закрыть ElTyping»: спросить, если на экране есть что терять. */
    public void requestClose() {
        Screen s = current();
        String warning = s == null ? null : s.leaveWarning(Command.CLOSE);
        if (warning == null) {
            Platform.exit();
        } else {
            confirm(warning, Platform::exit, null);
        }
    }

    /** Отправить сообщение в скринридер. */
    public void announce(String text, boolean interrupt) {
        ctx.announcer().announce(text, interrupt);
    }

    /**
     * Диалог «да или нет» поверх экрана. Enter — да, Esc — нет.
     *
     * @param message вопрос целиком, вместе с подсказкой «Enter — …, Escape — …»
     * @param onYes   что сделать по Enter
     * @param onNo    что сделать по Esc; null — просто закрыть диалог
     */
    public void confirm(String message, Runnable onYes, Runnable onNo) {
        closeDialogSilently();
        Label text = new Label(message);
        text.setWrapText(true);
        text.setFocusTraversable(true);
        text.setAccessibleText(message);
        text.getStyleClass().add("dialog-text");
        Label hint = new Label(ctx.texts().get("confirm.hint"));
        hint.getStyleClass().add("hint");
        VBox box = new VBox(text, hint);
        box.getStyleClass().add("dialog");
        box.setMaxSize(700, 300);
        StackPane overlay = new StackPane(box);
        overlay.getStyleClass().add("dialog-overlay");

        dialog = overlay;
        dialogYes = onYes;
        dialogNo = onNo;
        if (current() != null) {
            current().root().setDisable(true);
        }
        rootPane.getChildren().add(overlay);
        text.requestFocus();
        announce(message, true);
    }

    /** Тема и размер текста из настроек; вызывается и при их изменении. */
    public void applyAppearance() {
        rootPane.getStyleClass().removeIf(c -> c.startsWith("theme-") || c.startsWith("size-"));
        rootPane.getStyleClass().add("theme-" + ctx.settings().get(Option.THEME));
        rootPane.getStyleClass().add("size-" + ctx.settings().get(Option.TEXT_SIZE));
    }

    private void show(Screen screen) {
        collector.reset();
        closeDialogSilently();
        screen.root().setDisable(false);
        rootPane.getChildren().setAll(screen.root());
        screen.onShow();
        // Фокус и сообщение — после того, как JavaFX выложит экран
        Platform.runLater(() -> {
            if (current() != screen) {
                return;
            }
            screen.focus();
            String opening = screen.opening();
            if (opening != null) {
                announce(opening, false);
            }
        });
    }

    private void hideCurrent() {
        Screen s = current();
        if (s != null) {
            s.onHide();
        }
    }

    private void onPressed(KeyEvent e) {
        if (dialog != null) {
            e.consume();
            if (e.getCode() == KeyCode.ENTER && !e.isAltDown()) {
                closeDialog(dialogYes);
            } else if (e.getCode() == KeyCode.ESCAPE) {
                closeDialog(dialogNo);
            }
            return;
        }
        Screen s = current();
        if (s == null) {
            return;
        }
        if (s.capturesTyping()) {
            collector.handle(e);
            return;
        }
        KeyInput in = KeyInputCollector.withoutCharacter(e);
        Optional<Command> command = KeyMap.command(in, false);
        if (command.isPresent()) {
            e.consume();
            run(command.get());
        }
    }

    private void onOtherKeyEvent(KeyEvent e) {
        if (dialog != null) {
            e.consume();
            return;
        }
        Screen s = current();
        if (s != null && s.capturesTyping()) {
            collector.handle(e);
        }
    }

    /** Нажатие на экране упражнения, уже склеенное с символом. */
    private void onTyping(KeyInput in) {
        Screen s = current();
        if (s == null || !s.capturesTyping()) {
            return;
        }
        Optional<Command> command = KeyMap.command(in, true);
        if (command.isPresent()) {
            run(command.get());
        } else {
            s.onTyping(in);
        }
    }

    private void run(Command command) {
        Screen s = current();
        if (s.onCommand(command)) {
            return;
        }
        switch (command) {
            case HELP -> {
                if (!(s instanceof HelpScreen)) {
                    open(new HelpScreen(ctx));
                }
            }
            case REPEAT_SCREEN -> announce(s.fullText(), true);
            case INSTRUCTION_NEXT, INSTRUCTION_PREVIOUS -> {
                InstructionReader r = s.instruction();
                String part = r == null ? ctx.texts().get("instruction.none")
                    : command == Command.INSTRUCTION_NEXT ? r.next() : r.previous();
                announce(part, true);
            }
            case HOME -> {
                String warning = s.leaveWarning(Command.HOME);
                if (warning == null) {
                    home();
                } else {
                    confirm(warning, this::home, null);
                }
            }
            case BACK -> back();
            case CLOSE -> requestClose();
            case REMAINING -> {
                // Только в упражнении; там экран обрабатывает команду сам
            }
        }
    }

    private void closeDialog(Runnable action) {
        closeDialogSilently();
        Screen s = current();
        if (s != null) {
            s.focus();
        }
        if (action != null) {
            action.run();
        }
    }

    private void closeDialogSilently() {
        if (dialog != null) {
            rootPane.getChildren().remove(dialog);
            dialog = null;
            dialogYes = null;
            dialogNo = null;
            if (current() != null) {
                current().root().setDisable(false);
            }
        }
    }
}
