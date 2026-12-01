package ru.eltyping.app.screen;

import java.util.List;
import java.util.Optional;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import ru.eltyping.app.AppContext;
import ru.eltyping.app.nav.BaseScreen;
import ru.eltyping.app.progress.CourseSummary;
import ru.eltyping.app.text.Formats;
import ru.eltyping.app.ui.Choice;
import ru.eltyping.app.ui.ChoiceList;
import ru.eltyping.app.ui.Ui;
import ru.eltyping.core.course.Course;

/**
 * 10. Итоги курса: весь курс от первого урока до последнего. «Было — стало» считается
 * по истории попыток курса. Показывается после итогов последнего упражнения курса.
 */
public final class CourseResultScreen extends BaseScreen {

    private final Course course;
    private final Label subtitle = Ui.label("", "lead");
    private final HBox metrics = new HBox();
    private final Label errors = Ui.label("", "lead");
    private final ChoiceList<Choice> actions = new ChoiceList<>(ctx::cellHeight, c -> c.action().run());

    public CourseResultScreen(AppContext ctx, String courseId) {
        super(ctx);
        this.course = ctx.courses().findCourseById(courseId).orElseThrow();
        setHint(t.get("courseResult.hint"));
        metrics.getStyleClass().add("metrics");
        content.getChildren().addAll(subtitle, metrics, errors, actions.view());
    }

    private boolean completed() {
        return ctx.progress().completed(course.id());
    }

    @Override
    public void onShow() {
        setHeader(t.get("courseResult.header", course.title()),
            completed() ? t.get("courseResult.title") : t.get("courseResult.title.progress"));
        Optional<CourseSummary> summary = ctx.progress().summary(course.id());
        int count = ctx.progress().lessonCount(course.id());
        subtitle.setText(t.get("courseResult.subtitle", course.title(), t.count(count, "unit.lesson")));
        Formats f = ctx.formats();
        if (summary.isPresent()) {
            CourseSummary s = summary.get();
            metrics.getChildren().setAll(
                Ui.metric(t.get("courseResult.lessons"), t.get("courseResult.lessonsValue", s.passedCount(),
                    s.lessonCount()), completed() ? t.get("courseResult.complete") : t.get("courseResult.inProgress")),
                Ui.metric(t.get("courseResult.speed"), f.speed(s.last()),
                    upDown(f.speedValue(s.last()) >= f.speedValue(s.first()), f.speed(s.first()))),
                Ui.metric(t.get("courseResult.accuracy"), t.get("result.percent", Formats.percent(s.last())),
                    upDown(Formats.percent(s.last()) >= Formats.percent(s.first()),
                        t.get("result.percent", Formats.percent(s.first())))),
                Ui.metric(t.get("courseResult.time"), f.longDuration(s.totalMillis()),
                    t.get("courseResult.days", t.count(s.days(), "unit.day"))));
            errors.setText(s.mostErrors().isEmpty() ? t.get("courseResult.noErrors")
                : t.get("courseResult.errors", String.join(", ", s.mostErrors())));
        } else {
            metrics.getChildren().clear();
            errors.setText(t.get("results.empty"));
        }
        actions.setItems(List.of(
            new Choice(t.get("courseResult.next"), () -> nav().open(new MyCoursesScreen(ctx))),
            new Choice(t.get("courseResult.results"), () -> nav().open(new MyResultsScreen(ctx))),
            new Choice(t.get("courseResult.menu"), () -> nav().home())));
    }

    private String upDown(boolean up, String was) {
        return t.get(up ? "courseResult.first.up" : "courseResult.first.down", was);
    }

    @Override
    public void focus() {
        actions.focus();
    }

    @Override
    public String opening() {
        Optional<CourseSummary> summary = ctx.progress().summary(course.id());
        if (summary.isEmpty()) {
            return titleText() + ". " + t.get("results.empty");
        }
        CourseSummary s = summary.get();
        Formats f = ctx.formats();
        String speedNow = f.spokenSpeed(f.speedValue(s.last()));
        String speedThen = String.valueOf(f.speedValue(s.first()));
        String errorsText = errors.getText();
        if (completed()) {
            return t.get("courseResult.opening", course.title(), t.count(s.lessonCount(), "unit.lesson"),
                speedNow, speedThen, Formats.percent(s.last()), errorsText);
        }
        return t.get("courseResult.opening.progress", course.title(), s.passedCount(), s.lessonCount(),
            speedNow, speedThen, Formats.percent(s.last()), errorsText);
    }

    @Override
    protected String description() {
        return opening();
    }
}
