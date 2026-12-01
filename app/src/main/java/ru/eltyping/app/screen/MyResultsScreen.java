package ru.eltyping.app.screen;

import java.util.List;

import javafx.scene.control.Label;
import ru.eltyping.app.AppContext;
import ru.eltyping.app.nav.BaseScreen;
import ru.eltyping.app.progress.Progress;
import ru.eltyping.app.text.Formats;
import ru.eltyping.app.ui.ChoiceList;
import ru.eltyping.app.ui.Ui;
import ru.eltyping.core.course.Course;
import ru.eltyping.core.course.Lesson;
import ru.eltyping.core.model.ExerciseResult;

/**
 * 11. Мои результаты: сводка по курсам и последние попытки. Tab — между курсами и попытками.
 * Каждый пункт читается целиком: «Русский язык, урок 4 из 20, 118 знаков в минуту…».
 */
public final class MyResultsScreen extends BaseScreen {

    private static final int RECENT = 20;

    private record CourseItem(Course course, String text) {
        @Override
        public String toString() {
            return text;
        }
    }

    private record AttemptItem(ExerciseResult result, String text) {
        @Override
        public String toString() {
            return text;
        }
    }

    private final ChoiceList<CourseItem> courses = new ChoiceList<>(ctx::cellHeight, this::openCourse);
    private final ChoiceList<AttemptItem> attempts = new ChoiceList<>(ctx::cellHeight,
        a -> nav().open(new ExerciseResultScreen(ctx, a.result(), false)));
    private final Label empty = Ui.label("", "note");
    private int attemptCount;

    public MyResultsScreen(AppContext ctx) {
        super(ctx);
        setHeader(t.get("results.header"), t.get("results.title"));
        setHint(t.get("results.hint"));
        courses.setName(t.get("results.byCourse"));
        attempts.setName(t.get("results.recent"));
        content.getChildren().addAll(Ui.section(t.get("results.byCourse")), courses.view(),
            Ui.section(t.get("results.recent")), empty, attempts.view());
    }

    @Override
    public void onShow() {
        Progress p = ctx.progress();
        Formats f = ctx.formats();
        courses.setItems(ctx.courses().findCourses().stream().map(c -> {
            int count = p.lessonCount(c.id());
            int passed = p.passedCount(c.id());
            String status = p.completed(c.id()) ? t.get("results.course.done")
                : p.started(c.id()) ? t.get("results.course.inProgress") : t.get("results.course.notStarted");
            String metrics = p.last(c.id())
                .map(r -> t.get("results.course.metrics", f.speed(r), Formats.percent(r)))
                .orElse(t.get("results.course.noResults"));
            return new CourseItem(c, t.get("results.course.item", c.title(), Math.min(passed + 1, count), count,
                status, metrics));
        }).toList());

        List<ExerciseResult> all = ctx.results().findAll();
        attemptCount = all.size();
        List<AttemptItem> recent = all.stream()
            .sorted((a, b) -> b.completedAt().compareTo(a.completedAt()))
            .limit(RECENT).map(this::attempt).toList();
        attempts.setItems(recent);
        attempts.setVisible(!recent.isEmpty());
        empty.setText(recent.isEmpty() ? t.get("results.empty") : "");
        empty.setVisible(recent.isEmpty());
        empty.setManaged(recent.isEmpty());
    }

    private AttemptItem attempt(ExerciseResult r) {
        Formats f = ctx.formats();
        String courseTitle = ctx.courses().findCourseById(r.courseId()).map(Course::title).orElse(r.courseId());
        Lesson l = ctx.courses().findLessonById(r.lessonId()).orElse(null);
        String text = t.get("results.attempt.item", Formats.dateTime(r.completedAt()), courseTitle,
            l == null ? "" : l.order(), l == null ? r.lessonId() : l.title(), f.speed(r), Formats.percent(r),
            t.count(r.errorCount(), "unit.error"));
        return new AttemptItem(r, text);
    }

    private void openCourse(CourseItem item) {
        if (ctx.progress().completed(item.course().id())) {
            nav().open(new CourseResultScreen(ctx, item.course().id()));
        } else {
            nav().open(new CourseScreen(ctx, item.course().id()));
        }
    }

    @Override
    public void focus() {
        courses.focus();
    }

    @Override
    public String opening() {
        return t.get("results.opening", t.count(ctx.courses().findCourses().size(), "unit.course"),
            t.count(attemptCount, "unit.attempt"));
    }
}
