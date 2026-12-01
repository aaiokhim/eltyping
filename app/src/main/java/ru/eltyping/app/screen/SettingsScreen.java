package ru.eltyping.app.screen;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ru.eltyping.app.AppContext;
import ru.eltyping.app.nav.BaseScreen;
import ru.eltyping.app.settings.Option;
import ru.eltyping.app.ui.Choice;
import ru.eltyping.app.ui.ChoiceList;
import ru.eltyping.app.ui.Ui;

/**
 * 12. Настройки в две колонки и блок «Аккаунт и выход». Вверх и вниз — выбрать,
 * влево и вправо — изменить по кругу, Tab — следующая колонка. Сохраняется сразу,
 * тема и размер текста применяются сразу.
 */
public final class SettingsScreen extends BaseScreen {

    /** Строка настройки: «Профиль: ‹ Взрослый ›». */
    private record Item(Option option, String text) {
        @Override
        public String toString() {
            return text;
        }
    }

    private static final List<Option> LEARNING = List.of(Option.PROFILE, Option.LANGUAGE, Option.KEYBOARD,
        Option.SPEED_UNIT);
    private static final List<Option> VIEW = List.of(Option.SPEECH, Option.THEME, Option.TEXT_SIZE);

    private final ChoiceList<Item> learning = new ChoiceList<>(ctx::cellHeight, i -> { });
    private final ChoiceList<Item> view = new ChoiceList<>(ctx::cellHeight, i -> { });
    private final ChoiceList<Choice> account = new ChoiceList<>(ctx::cellHeight, c -> c.action().run());

    public SettingsScreen(AppContext ctx) {
        super(ctx);
        setHeader(t.get("settings.header"), t.get("settings.title"));
        setHint(t.get("settings.hint"));
        learning.setName(t.get("settings.group.learning"));
        view.setName(t.get("settings.group.view"));
        account.setName(t.get("settings.group.account"));
        installArrows(learning);
        installArrows(view);
        VBox left = new VBox(Ui.section(t.get("settings.group.learning")), learning.view());
        VBox right = new VBox(Ui.section(t.get("settings.group.view")), view.view());
        left.getStyleClass().add("column");
        right.getStyleClass().add("column");
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);
        HBox columns = new HBox(left, right);
        columns.getStyleClass().add("columns");
        content.getChildren().addAll(columns, Ui.section(t.get("settings.group.account")), account.view());
    }

    @Override
    public void onShow() {
        refresh();
    }

    private void refresh() {
        learning.setItems(LEARNING.stream().map(this::item).toList());
        view.setItems(VIEW.stream().map(this::item).toList());
        List<Choice> acc = new ArrayList<>();
        ctx.settings().account().ifPresentOrElse(
            email -> acc.add(new Choice(t.get("settings.signOut", email), () -> askSignOut(email))),
            () -> acc.add(new Choice(t.get("settings.signIn"), () -> nav().open(new LoginScreen(ctx, true)))));
        acc.add(new Choice(t.get("settings.close"), () -> nav().requestClose()));
        account.setItems(acc);
    }

    private Item item(Option o) {
        String value = t.get("settings." + o.key() + "." + ctx.settings().get(o));
        return new Item(o, t.get("settings.item", t.get("settings." + o.key()), value));
    }

    /** Влево и вправо меняют значение выбранной настройки. */
    private void installArrows(ChoiceList<Item> list) {
        list.view().addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.isAltDown() || (e.getCode() != KeyCode.LEFT && e.getCode() != KeyCode.RIGHT)) {
                return;
            }
            e.consume();
            Item selected = list.selected();
            if (selected == null) {
                return;
            }
            Option o = selected.option();
            String value = ctx.settings().cycle(o, e.getCode() == KeyCode.RIGHT ? 1 : -1);
            String spoken = t.get("settings." + o.key() + "." + value);
            if (o == Option.THEME || o == Option.TEXT_SIZE) {
                nav().applyAppearance();
            }
            int index = list.selectedIndex();
            if (o == Option.TEXT_SIZE || o == Option.PROFILE) {
                refresh(); // высота строк и тексты зависят от этих настроек
                list.select(index);
            } else {
                list.replace(index, item(o));
            }
            // «Выключена» — последнее сообщение, которое уходит при выключении речи
            if (ctx.settings().speechOn() || o == Option.SPEECH) {
                ctx.announcer().announceAlways(spoken, true);
            }
        });
    }

    private void askSignOut(String email) {
        nav().confirm(t.get("settings.confirmSignOut", email), () -> {
            ctx.settings().signOut();
            refresh();
        }, null);
    }

    @Override
    public void focus() {
        view.focus();
    }

    @Override
    public String opening() {
        return t.get("settings.opening");
    }
}
