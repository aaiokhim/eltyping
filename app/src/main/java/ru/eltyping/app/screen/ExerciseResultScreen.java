package ru.eltyping.app.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javafx.scene.layout.HBox;
import ru.eltyping.app.AppContext;
import ru.eltyping.app.nav.BaseScreen;
import ru.eltyping.app.text.Formats;
import ru.eltyping.app.ui.Choice;
import ru.eltyping.app.ui.ChoiceList;
import ru.eltyping.app.ui.Ui;
import ru.eltyping.core.course.Lesson;
import ru.eltyping.core.model.ExerciseResult;

/**
 * 9. Итоги упражнения. Сравнение — с прошлой попыткой того же урока и той же версии.
 * Результат уже сохранён, когда экран открывается. Открывается и из «Мои результаты»
 * для старой попытки — тогда без «Следующего урока».
 */
public final class ExerciseResultScreen extends BaseScreen {

    private final ExerciseResult result;
    private final boolean fresh;
    private final Lesson lesson;
    private final HBox metrics = new HBox();
    private final ChoiceList<Choice> actions = new ChoiceList<>(ctx::cellHeight, c -> c.action().run());

    /**
     * @param fresh попытка только что завершена (иначе открыта из истории)
     */
    public ExerciseResultScreen(AppContext ctx, ExerciseResult result, boolean fresh) {
        super(ctx);
        this.result = result;
        this.fresh = fresh;
        this.lesson = ctx.courses().findLessonById(result.lessonId()).orElseThrow();
        setHeader(t.get("result.header", lesson.order(), lesson.title()),
            fresh ? t.get("result.title") : t.get("result.title.history", Formats.dateTime(result.completedAt())));
        setHint(t.get("result.hint"));
        metrics.getStyleClass().add("metrics");
        content.getChildren().addAll(metrics, Ui.label(t.get("result.legend"), "note"), actions.view());
    }

    private Optional<ExerciseResult> previous() {
        return ctx.results().findPrevious(result.attemptId());
    }

    @Override
    public void onShow() {
        Formats f = ctx.formats();
        Optional<ExerciseResult> prev = previous();
        Optional<ExerciseResult> best = ctx.results().findBest(lesson.id(), lesson.version())
            .filter(b -> !b.attemptId().equals(result.attemptId()));

        String speedNote = prev.map(p -> compare(f.speedValue(result) - f.speedValue(p),
            "result.cmp.speed.up", "result.cmp.speed.down", "result.cmp.speed.same")).orElse(t.get("result.first"));
        if (best.isPresent()) {
            speedNote += " · " + t.get("result.cmp.best", f.speedValue(best.get()));
        }
        String accuracyNote = prev.map(p -> compare(Formats.percent(result) - Formats.percent(p),
            "result.cmp.accuracy.up", "result.cmp.accuracy.down", "result.cmp.accuracy.same")).orElse("");
        String errorsNote = prev.map(p -> compare(p.errorCount() - result.errorCount(),
            "result.cmp.errors.fewer", "result.cmp.errors.more", "result.cmp.errors.same")).orElse("");
        String timeNote = prev.map(p -> compare(
            Math.round((p.activeDurationMillis() - result.activeDurationMillis()) / 1000.0),
            "result.cmp.time.faster", "result.cmp.time.slower", "result.cmp.time.same")).orElse("");

        metrics.getChildren().setAll(
            Ui.metric(t.get("result.speed"), f.speed(result), speedNote),
            Ui.metric(t.get("result.accuracy"), t.get("result.percent", Formats.percent(result)), accuracyNote),
            Ui.metric(t.get("result.errors"), String.valueOf(result.errorCount()), errorsNote),
            Ui.metric(t.get("result.time"), Formats.clock(result.activeDurationMillis()), timeNote));

        List<Choice> items = new ArrayList<>();
        if (fresh) {
            if (ctx.progress().completed(lesson.courseId()) && ctx.progress().next(lesson).isEmpty()) {
                items.add(new Choice(t.get("result.courseResult"),
                    () -> nav().replaceTop(new CourseResultScreen(ctx, lesson.courseId()))));
            } else {
                ctx.progress().next(lesson).ifPresent(next -> items.add(new Choice(t.get("result.next"),
                    () -> nav().replaceTop(new BeforeExerciseScreen(ctx, next)))));
            }
        }
        items.add(new Choice(t.get("result.repeat"), () -> nav().replaceTop(new BeforeExerciseScreen(ctx, lesson))));
        items.add(new Choice(t.get("result.menu"), () -> nav().home()));
        actions.setItems(items);
    }

    /**
     * Сравнение с прошлой попыткой.
     *
     * @param gain на сколько стало лучше (отрицательное — хуже)
     */
    private String compare(long gain, String better, String worse, String same) {
        if (gain > 0) {
            return t.get(better, gain);
        }
        return gain < 0 ? t.get(worse, -gain) : t.get(same);
    }

    @Override
    public void focus() {
        actions.focus();
    }

    @Override
    public String opening() {
        Formats f = ctx.formats();
        String change = previous().map(p -> {
            long diff = f.speedValue(result) - f.speedValue(p);
            if (diff > 0) {
                return t.get("result.spoken.faster", diff);
            }
            return diff < 0 ? t.get("result.spoken.slower", -diff) : "";
        }).orElse("");
        return t.get("result.opening", titleText(), f.spokenSpeed(f.speedValue(result)), change,
            Formats.percent(result), result.errorCount(), f.spokenDuration(result.activeDurationMillis()));
    }

    @Override
    protected String description() {
        return opening();
    }
}
