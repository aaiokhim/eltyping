package ru.eltyping.app.screen;

import java.util.List;

import javafx.scene.control.Label;
import ru.eltyping.app.AppContext;
import ru.eltyping.app.keys.Command;
import ru.eltyping.app.nav.BaseScreen;
import ru.eltyping.app.settings.Option;
import ru.eltyping.app.ui.Choice;
import ru.eltyping.app.ui.ChoiceList;
import ru.eltyping.app.ui.Ui;

/**
 * 2. Первый запуск: шаг 1 — профиль (ребёнок или взрослый), шаг 2 — тип клавиатуры.
 * Пропустить нельзя; Esc на шаге 2 возвращает к шагу 1. После шага 2 — главное меню.
 */
public final class FirstRunScreen extends BaseScreen {

    private final ChoiceList<Choice> list = new ChoiceList<>(ctx::cellHeight, c -> c.action().run());
    private final Label question = Ui.label("", "lead");
    private final Label note = Ui.label("", "note");
    private int step = 1;

    public FirstRunScreen(AppContext ctx) {
        super(ctx);
        setHint(t.get("firstRun.hint"));
        content.getChildren().addAll(question, list.view(), note);
    }

    @Override
    public void onShow() {
        render();
    }

    private void render() {
        setHeader(t.get("firstRun.header", step), step == 1 ? t.get("firstRun.q1") : t.get("firstRun.q2"));
        if (step == 1) {
            question.setText(t.get("firstRun.q1.hint"));
            note.setText("");
            list.setItems(List.of(
                new Choice(t.get("firstRun.child"), () -> chooseProfile("child")),
                new Choice(t.get("firstRun.adult"), () -> chooseProfile("adult"))));
        } else {
            question.setText(t.get("firstRun.q2.hint"));
            note.setText("");
            list.setItems(List.of(
                new Choice(t.get("firstRun.desktop"), () -> chooseKeyboard("desktop")),
                new Choice(t.get("firstRun.laptop"), () -> chooseKeyboard("laptop"))));
        }
        list.select(0);
    }

    private void chooseProfile(String profile) {
        ctx.settings().set(Option.PROFILE, profile);
        step = 2;
        render();
        list.focus();
        nav().announce(opening(), true);
    }

    private void chooseKeyboard(String keyboard) {
        ctx.settings().set(Option.KEYBOARD, keyboard);
        ctx.settings().markFirstRunDone();
        nav().home();
    }

    @Override
    public void focus() {
        list.focus();
    }

    @Override
    public String opening() {
        return step == 1 ? t.get("firstRun.opening1") : t.get("firstRun.opening2");
    }

    @Override
    protected String description() {
        return question.getText();
    }

    @Override
    public boolean onCommand(Command command) {
        if (command == Command.HOME) {
            return true; // настройку нельзя пропустить
        }
        if (command == Command.BACK) {
            if (step == 2) {
                step = 1;
                render();
                list.focus();
                nav().announce(opening(), true);
            }
            return true;
        }
        return false;
    }
}
