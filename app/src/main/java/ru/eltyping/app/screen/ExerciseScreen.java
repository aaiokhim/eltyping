package ru.eltyping.app.screen;

import java.util.List;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import ru.eltyping.app.AppContext;
import ru.eltyping.app.exercise.ExerciseController;
import ru.eltyping.app.exercise.Feedback;
import ru.eltyping.app.exercise.InstructionReader;
import ru.eltyping.app.keys.Command;
import ru.eltyping.app.nav.BaseScreen;
import ru.eltyping.app.ui.Ui;
import ru.eltyping.core.course.Lesson;
import ru.eltyping.core.model.ExerciseResult;
import ru.eltyping.core.model.ExerciseState;
import ru.eltyping.core.model.KeyInput;

/**
 * 7. Упражнение на {@code DefaultExerciseEngine}. Решения — в {@link ExerciseController},
 * экран только рисует. Все нажатия без Alt, кроме Escape, — ввод: Tab и стрелки не уводят фокус.
 *
 * <p>Текущий символ показан в квадратных скобках, жирным и подчёркнутым, а не только цветом:
 * «пара [р]ор». Пробел показан знаком «␣».
 */
public final class ExerciseScreen extends BaseScreen {

    private static final List<String> STATUS_STYLES = List.of("status-ok", "status-error");

    private final ExerciseController controller;
    private final Label prompt = Ui.label("", "task-prompt");
    private final Label done = new Label();
    private final Label current = new Label();
    private final Label rest = new Label();
    private final Label status = Ui.label("", "status");
    private final Label progress = Ui.label("", "progress");
    private final Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> progress.setText(controllerProgress())));
    private InstructionReader reader;
    /** Экран показан после паузы или справки, а не впервые. */
    private boolean resumed;
    /** На паузе выбрали «Начать заново». */
    private boolean restarted;

    public ExerciseScreen(AppContext ctx, Lesson lesson) {
        super(ctx);
        this.controller = new ExerciseController(ctx::newEngine, lesson, t, ctx.spoken());
        setHint(t.get("exercise.hint"));
        clock.setCycleCount(Animation.INDEFINITE);

        done.getStyleClass().addAll("task", "task-done");
        current.getStyleClass().addAll("task", "task-current");
        rest.getStyleClass().addAll("task", "task-rest");
        HBox line = new HBox(done, current, rest);
        line.getStyleClass().add("task-line");
        // Фокус стоит на подписи задания: скринридер читает её доступный текст
        prompt.setFocusTraversable(true);
        VBox task = new VBox(prompt, line);
        task.getStyleClass().add("task-box");
        content.getChildren().addAll(task, status, progress, Ui.label(t.get("exercise.legend"), "note"));
    }

    public Lesson lesson() {
        return controller.lesson();
    }

    /** «Начать заново» на паузе: новая попытка того же урока. */
    public void restart() {
        controller.start();
        restarted = true;
        setStatus("", null);
    }

    public ExerciseController controller() {
        return controller;
    }

    @Override
    public void onShow() {
        if (!controller.started()) {
            controller.start();
            resumed = false;
        } else if (restarted) {
            restarted = false;
            resumed = false;
        } else {
            controller.resume();
            resumed = true;
        }
        reader = new InstructionReader(lesson().instructions().forChild(ctx.settings().child()), t);
        refresh();
        clock.play();
    }

    @Override
    public void onHide() {
        clock.stop();
        controller.pause();
    }

    @Override
    public void focus() {
        prompt.requestFocus();
    }

    @Override
    public String opening() {
        return resumed ? controller.remainingSpeech() : controller.openingSpeech();
    }

    @Override
    public String fullText() {
        return controller.fullSpeech(ctx.settings().child());
    }

    @Override
    public InstructionReader instruction() {
        return reader;
    }

    @Override
    public boolean capturesTyping() {
        return true;
    }

    @Override
    public void onTyping(KeyInput in) {
        Feedback f = controller.onInput(in);
        switch (f.kind()) {
            case NONE -> {
                return;
            }
            case OK -> setStatus(f.status(), "status-ok");
            case ERROR -> setStatus(f.status(), "status-error");
            case COMPLETED -> {
                finish();
                return;
            }
        }
        refresh();
        if (f.speech() != null) {
            nav().announce(f.speech(), true);
        }
    }

    @Override
    public boolean onCommand(Command command) {
        switch (command) {
            case BACK -> {
                nav().open(new PauseScreen(ctx, this));
                return true;
            }
            case REMAINING -> {
                nav().announce(controller.remainingSpeech(), true);
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    @Override
    public String leaveWarning(Command command) {
        if (controller.completed()) {
            return null;
        }
        return command == Command.CLOSE ? t.get("exercise.confirmClose") : t.get("exercise.confirmHome");
    }

    private void finish() {
        clock.stop();
        ExerciseResult result = controller.result().orElseThrow();
        ctx.results().save(result);
        nav().replaceAll(new MainMenuScreen(ctx), new CourseScreen(ctx, result.courseId()),
            new ExerciseResultScreen(ctx, result, true));
    }

    private void refresh() {
        ExerciseState s = controller.state();
        setHeader(controller.header(), t.get("exercise.title"));
        String line = s.currentLine();
        int pos = s.positionInLine();
        done.setText(line.substring(0, pos));
        if (pos < line.length()) {
            String ch = line.substring(pos, pos + 1);
            current.setText("[" + (" ".equals(ch) ? "␣" : ch) + "]");
            rest.setText(line.substring(pos + 1));
        } else {
            current.setText("");
            rest.setText("");
        }
        prompt.setText(t.get("exercise.prompt"));
        prompt.setAccessibleText(t.get("exercise.task.accessible", s.lineIndex() + 1, s.lineCount(),
            lesson().type().readByLetters() ? ctx.spoken().spokenSequence(s.remainingInLine()) : s.remainingInLine()));
        progress.setText(controllerProgress());
    }

    private String controllerProgress() {
        return controller.started() ? controller.progress() : "";
    }

    private void setStatus(String text, String style) {
        status.setText(text);
        status.getStyleClass().removeAll(STATUS_STYLES);
        if (style != null) {
            status.getStyleClass().add(style);
        }
    }
}
