package ru.eltyping.app.screen;

import java.util.List;

import javafx.scene.control.Label;
import ru.eltyping.app.AppContext;
import ru.eltyping.app.nav.BaseScreen;
import ru.eltyping.app.progress.LessonStatus;
import ru.eltyping.app.progress.Progress;
import ru.eltyping.app.ui.ChoiceList;
import ru.eltyping.app.ui.Ui;
import ru.eltyping.core.course.Course;
import ru.eltyping.core.course.Lesson;

/**
 * 5. Курс: список уроков. Фокус на первом непройденном уроке.
 * Статус передан словом и значком (✓ ● 🔒), не цветом.
 */
public final class CourseScreen extends BaseScreen {

    private record Item(Lesson lesson, LessonStatus status, String text) {
        @Override
        public String toString() {
            return text;
        }
    }

    private final Course course;
    private final Label summary = Ui.label("", "lead");
    private final ChoiceList<Item> list = new ChoiceList<>(ctx::cellHeight, this::openLesson);

    public CourseScreen(AppContext ctx, String courseId) {
        super(ctx);
        this.course = ctx.courses().findCourseById(courseId)
            .orElseThrow(() -> new IllegalArgumentException("Unknown course " + courseId));
        setHeader(t.get("course.header", course.title()), course.title());
        setHint(t.get("course.hint"));
        content.getChildren().addAll(summary, list.view());
    }

    public String courseId() {
        return course.id();
    }

    @Override
    public void onShow() {
        Progress p = ctx.progress();
        List<Lesson> lessons = ctx.courses().findLessons(course.id());
        summary.setText(t.get("course.summary", layoutName(), p.passedCount(course.id()),
            t.count(lessons.size(), "unit.lesson")));
        List<Item> items = lessons.stream().map(l -> item(l, p)).toList();
        list.setItems(items);
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).status() != LessonStatus.PASSED) {
                list.select(i);
                break;
            }
        }
    }

    private Item item(Lesson l, Progress p) {
        LessonStatus status = p.status(l);
        String text = switch (status) {
            case PASSED -> t.get("course.lesson.passed", l.order(), l.title(),
                p.best(l).map(r -> ctx.formats().speed(r)).orElse(""));
            case AVAILABLE -> t.get("course.lesson.available", l.order(), l.title());
            case LOCKED -> t.get("course.lesson.locked", l.order(), l.title(),
                p.previous(l).map(Lesson::order).orElse(1));
        };
        return new Item(l, status, text);
    }

    private void openLesson(Item item) {
        if (item.status() == LessonStatus.LOCKED) {
            int need = ctx.progress().previous(item.lesson()).map(Lesson::order).orElse(1);
            nav().announce(t.get("course.locked", need), true);
            return;
        }
        nav().open(new BeforeExerciseScreen(ctx, item.lesson()));
    }

    private String layoutName() {
        String key = "layout.full." + course.language();
        return t.has(key) ? t.get(key) : course.layout();
    }

    @Override
    public void focus() {
        list.focus();
    }

    @Override
    public String opening() {
        int count = ctx.progress().lessonCount(course.id());
        return t.get("course.opening", course.title(), t.count(count, "unit.lesson"),
            ctx.progress().passedCount(course.id()));
    }

    @Override
    protected String description() {
        return summary.getText();
    }
}
