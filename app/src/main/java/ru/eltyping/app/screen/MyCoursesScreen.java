package ru.eltyping.app.screen;

import java.util.List;
import java.util.Locale;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import ru.eltyping.app.AppContext;
import ru.eltyping.app.nav.BaseScreen;
import ru.eltyping.app.progress.Progress;
import ru.eltyping.app.ui.ChoiceList;
import ru.eltyping.app.ui.Ui;
import ru.eltyping.core.course.Course;

/**
 * 4. Мои курсы: поиск, текущие и завершённые курсы.
 * Enter на текущем курсе — список уроков, на завершённом — итоги курса.
 * В альфе поиск идёт по встроенным курсам, без сервера.
 */
public final class MyCoursesScreen extends BaseScreen {

    /** Пункт списка курсов. */
    private record Item(Course course, String text) {
        @Override
        public String toString() {
            return text;
        }
    }

    private final TextField search = new TextField();
    private final Label currentLabel = Ui.section("");
    private final Label completedLabel = Ui.section("");
    private final ChoiceList<Item> current = new ChoiceList<>(ctx::cellHeight, this::openCourse);
    private final ChoiceList<Item> completed = new ChoiceList<>(ctx::cellHeight, this::openCourse);
    private int currentCount;
    private int completedCount;

    public MyCoursesScreen(AppContext ctx) {
        super(ctx);
        setHeader(t.get("courses.header"), t.get("courses.title"));
        setHint(t.get("courses.hint"));
        Label searchLabel = Ui.label(t.get("courses.search"), "field-label");
        searchLabel.setLabelFor(search);
        search.setAccessibleText(t.get("courses.search"));
        search.setPromptText(t.get("courses.search.prompt"));
        search.setOnAction(e -> runSearch());
        current.setName(t.get("courses.current"));
        completed.setName(t.get("courses.completed"));
        content.getChildren().addAll(searchLabel, search, currentLabel, current.view(),
            completedLabel, completed.view());
    }

    @Override
    public void onShow() {
        showSections();
    }

    private void showSections() {
        List<Course> all = ctx.courses().findCourses();
        Progress p = ctx.progress();
        List<Item> open = all.stream().filter(c -> !p.completed(c.id())).map(this::item).toList();
        List<Item> done = all.stream().filter(c -> p.completed(c.id())).map(this::item).toList();
        currentCount = open.size();
        completedCount = done.size();
        currentLabel.setText(t.get("courses.current"));
        current.setName(t.get("courses.current"));
        current.setItems(open);
        completed.setItems(done);
        setVisible(currentLabel, !open.isEmpty());
        current.setVisible(!open.isEmpty());
        setVisible(completedLabel, !done.isEmpty());
        completed.setVisible(!done.isEmpty());
        completedLabel.setText(t.get("courses.completed"));
    }

    private void runSearch() {
        String q = search.getText().trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) {
            showSections();
            return;
        }
        List<Item> found = ctx.courses().findCourses().stream()
            .filter(c -> matches(c, q)).map(this::item).toList();
        currentLabel.setText(t.get("courses.found"));
        current.setName(t.get("courses.found"));
        current.setItems(found);
        setVisible(currentLabel, true);
        current.setVisible(!found.isEmpty());
        setVisible(completedLabel, false);
        completed.setVisible(false);
        nav().announce(found.isEmpty() ? t.get("courses.notFound")
            : t.get("courses.foundSpeech", t.count(found.size(), "unit.course")), true);
        if (!found.isEmpty()) {
            current.focus();
        }
    }

    private boolean matches(Course c, String q) {
        String langWords = t.has("lang.search." + c.language()) ? t.get("lang.search." + c.language()) : "";
        String haystack = (c.title() + " " + c.description() + " " + c.language() + " " + langWords)
            .toLowerCase(Locale.ROOT);
        return haystack.contains(q);
    }

    private Item item(Course c) {
        Progress p = ctx.progress();
        int count = p.lessonCount(c.id());
        int passed = p.passedCount(c.id());
        String text;
        if (p.completed(c.id())) {
            String speed = p.last(c.id()).map(r -> ctx.formats().speed(r)).orElse("");
            text = t.get("courses.item.done", c.title(), speed);
        } else if (passed == 0 && !p.started(c.id())) {
            text = t.get("courses.item.new", c.title(), t.count(count, "unit.lesson"));
        } else {
            int lessonNo = Math.min(passed + 1, count);
            text = t.get("courses.item.progress", c.title(), lessonNo, count, count == 0 ? 0 : passed * 100 / count);
        }
        return new Item(c, text);
    }

    private void openCourse(Item item) {
        if (ctx.progress().completed(item.course().id())) {
            nav().open(new CourseResultScreen(ctx, item.course().id()));
        } else {
            nav().open(new CourseScreen(ctx, item.course().id()));
        }
    }

    @Override
    public void focus() {
        if (!current.isEmpty() && current.view().isVisible()) {
            current.focus();
        } else if (!completed.isEmpty() && completed.view().isVisible()) {
            completed.focus();
        } else {
            search.requestFocus();
        }
    }

    @Override
    public String opening() {
        return t.get("courses.opening", currentCount, completedCount);
    }

    private static void setVisible(Label label, boolean visible) {
        label.setVisible(visible);
        label.setManaged(visible);
    }
}
