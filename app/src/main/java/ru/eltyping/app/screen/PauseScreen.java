package ru.eltyping.app.screen;

import java.util.List;

import javafx.scene.control.Label;
import ru.eltyping.app.AppContext;
import ru.eltyping.app.keys.Command;
import ru.eltyping.app.nav.BaseScreen;
import ru.eltyping.app.ui.Choice;
import ru.eltyping.app.ui.ChoiceList;
import ru.eltyping.app.ui.Ui;

/**
 * 8. Пауза. Открывается по Esc из упражнения, время остановлено.
 * Enter — продолжить; Esc — вопрос «Выйти к списку уроков?» (Enter — выйти, Esc — остаться).
 */
public final class PauseScreen extends BaseScreen {

    private final ExerciseScreen exercise;
    private final Label summary = Ui.label("", "lead");
    private final ChoiceList<Choice> list = new ChoiceList<>(ctx::cellHeight, c -> c.action().run());

    public PauseScreen(AppContext ctx, ExerciseScreen exercise) {
        super(ctx);
        this.exercise = exercise;
        var lesson = exercise.lesson();
        setHeader(t.get("pause.header", lesson.order(), lesson.title()), t.get("pause.title"));
        setHint(t.get("pause.hint"));
        content.getChildren().addAll(Ui.label(t.get("pause.heading"), "section"), summary, list.view());
    }

    @Override
    public void onShow() {
        summary.setText(exercise.controller().pauseSummary());
        list.setItems(List.of(
            new Choice(t.get("pause.continue"), () -> nav().back()),
            new Choice(t.get("pause.repeat"), () -> nav().announce(
                exercise.lesson().instructions().forChild(ctx.settings().child()), true)),
            new Choice(t.get("pause.restart"), () -> {
                exercise.restart();
                nav().back();
            }),
            new Choice(t.get("pause.exit"), this::askExit)));
        list.select(0);
    }

    private void askExit() {
        nav().confirm(t.get("pause.confirmExit"), () -> nav().replaceAll(new MainMenuScreen(ctx),
            new MyCoursesScreen(ctx), new CourseScreen(ctx, exercise.lesson().courseId())), null);
    }

    @Override
    public void focus() {
        list.focus();
    }

    @Override
    public String opening() {
        return t.get("pause.opening");
    }

    @Override
    protected String description() {
        return summary.getText();
    }

    @Override
    public boolean onCommand(Command command) {
        if (command == Command.BACK) {
            askExit();
            return true;
        }
        return false;
    }

    @Override
    public String leaveWarning(Command command) {
        return exercise.leaveWarning(command);
    }
}
