package ru.eltyping.app.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import ru.eltyping.app.AppContext;
import ru.eltyping.app.keys.Command;
import ru.eltyping.app.nav.BaseScreen;
import ru.eltyping.app.settings.Option;
import ru.eltyping.app.ui.Choice;
import ru.eltyping.app.ui.ChoiceList;
import ru.eltyping.core.course.Lesson;

/**
 * 3. Главное меню. Фокус на «Продолжить обучение» — следующий урок текущего курса.
 * Esc здесь ничего не делает; закрыть приложение — в настройках или Alt+F4.
 */
public final class MainMenuScreen extends BaseScreen {

    private final ChoiceList<Choice> list = new ChoiceList<>(ctx::cellHeight, c -> c.action().run());

    public MainMenuScreen(AppContext ctx) {
        super(ctx);
        setHeader(t.get("menu.header"), t.get("menu.title"));
        setHint(t.get("menu.hint"));
        content.getChildren().add(list.view());
    }

    @Override
    public void onShow() {
        List<Choice> items = new ArrayList<>();
        Optional<Lesson> next = ctx.progress().currentCourse(ctx.settings().get(Option.LANGUAGE))
            .flatMap(c -> ctx.progress().nextToStudy(c.id()));
        if (next.isPresent()) {
            Lesson l = next.get();
            items.add(new Choice(t.get("menu.continue", l.order(), l.title()),
                () -> nav().open(new BeforeExerciseScreen(ctx, l))));
        } else {
            items.add(new Choice(t.get("menu.continue.none"), () -> nav().open(new MyCoursesScreen(ctx))));
        }
        items.add(new Choice(t.get("menu.courses"), () -> nav().open(new MyCoursesScreen(ctx))));
        items.add(new Choice(t.get("menu.results"), () -> nav().open(new MyResultsScreen(ctx))));
        items.add(new Choice(t.get("menu.settings"), () -> nav().open(new SettingsScreen(ctx))));
        items.add(new Choice(t.get("menu.help"), () -> nav().open(new HelpScreen(ctx))));
        list.setItems(items);
    }

    @Override
    public void focus() {
        list.focus();
    }

    @Override
    public String opening() {
        return t.get("menu.opening");
    }

    @Override
    public boolean onCommand(Command command) {
        return command == Command.BACK; // Esc в главном меню ничего не делает
    }
}
