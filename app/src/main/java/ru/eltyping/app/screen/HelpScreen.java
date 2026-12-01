package ru.eltyping.app.screen;

import java.util.ArrayList;
import java.util.List;

import ru.eltyping.app.AppContext;
import ru.eltyping.app.nav.BaseScreen;
import ru.eltyping.app.ui.ChoiceList;
import ru.eltyping.app.ui.Ui;

/** 13. Справка по клавишам. Строки читаются стрелками; Esc — назад. */
public final class HelpScreen extends BaseScreen {

    private static final int ROWS = 10;

    private final ChoiceList<String> list = new ChoiceList<>(ctx::cellHeight, s -> { });
    private final javafx.scene.control.Label laptop;

    public HelpScreen(AppContext ctx) {
        super(ctx);
        setHeader(t.get("help.header"), t.get("help.title"));
        setHint(t.get("help.hint"));
        laptop = Ui.label(t.get("help.laptop"), "note");
        content.getChildren().addAll(list.view(), laptop);
    }

    @Override
    public void onShow() {
        List<String> rows = new ArrayList<>();
        for (int i = 1; i <= ROWS; i++) {
            rows.add(t.get("help.row." + i));
        }
        list.setItems(rows);
        laptop.setVisible(ctx.settings().laptop());
        laptop.setManaged(ctx.settings().laptop());
    }

    @Override
    public void focus() {
        list.focus();
    }

    @Override
    public String opening() {
        String text = t.get("help.opening", t.count(ROWS, "unit.command"));
        return ctx.settings().laptop() ? text + " " + t.get("help.laptop") : text;
    }
}
