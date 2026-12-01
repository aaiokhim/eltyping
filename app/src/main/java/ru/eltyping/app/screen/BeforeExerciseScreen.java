package ru.eltyping.app.screen;

import java.util.List;
import java.util.Map;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import ru.eltyping.app.AppContext;
import ru.eltyping.app.exercise.InstructionReader;
import ru.eltyping.app.nav.BaseScreen;
import ru.eltyping.app.ui.Choice;
import ru.eltyping.app.ui.ChoiceList;
import ru.eltyping.app.ui.Ui;
import ru.eltyping.core.course.Course;
import ru.eltyping.core.course.Lesson;

/**
 * 6. Перед упражнением: язык и раскладка, объяснение, схема основного ряда, «Начать».
 * Объяснение берётся из урока (вариант для профиля), схема — из раскладки курса.
 */
public final class BeforeExerciseScreen extends BaseScreen {

    /** Основной ряд по раскладкам, в порядке клавиш слева направо. */
    private static final Map<String, String> HOME_ROW = Map.of(
        "ЙЦУКЕН", "ФЫВАПРОЛДЖ",
        "QWERTY", "ASDFGHJKL;");

    /** Примерная скорость новичка для оценки длительности, знаков в минуту. */
    private static final int BEGINNER_CPM = 60;

    private final Lesson lesson;
    private final Course course;
    private final Label layout = Ui.label("", "layout-badge");
    private final Label explanation = Ui.label("", "lead");
    private final HBox keys = new HBox();
    private final Label length = Ui.label("", "note");
    private final ChoiceList<Choice> actions = new ChoiceList<>(ctx::cellHeight, c -> c.action().run());
    private InstructionReader reader;

    public BeforeExerciseScreen(AppContext ctx, Lesson lesson) {
        super(ctx);
        this.lesson = lesson;
        this.course = ctx.courses().findCourseById(lesson.courseId()).orElseThrow();
        setHeader(t.get("before.header", course.title(), lesson.order()), lesson.title());
        setHint(t.get("before.hint"));
        keys.getStyleClass().add("keys");
        content.getChildren().addAll(layout, explanation, keys, length, actions.view());
    }

    @Override
    public void onShow() {
        String instruction = lesson.instructions().forChild(ctx.settings().child());
        reader = new InstructionReader(instruction, t);
        layout.setText(t.get("before.layout", layoutAdjective()));
        explanation.setText(instruction);
        renderKeys();
        int minutes = Math.max(1, Math.round(lesson.totalLength() / (float) BEGINNER_CPM));
        length.setText(t.get("before.legend") + " " + t.get("before.length",
            t.count(lesson.lines().size(), "unit.line"), t.count(minutes, "unit.minute")));
        actions.setItems(List.of(
            new Choice(t.get("before.start"), () -> nav().replaceTop(new ExerciseScreen(ctx, lesson))),
            new Choice(t.get("before.repeat"), () -> nav().announce(explanation.getText(), true))));
    }

    private void renderKeys() {
        keys.getChildren().clear();
        String row = HOME_ROW.getOrDefault(lesson.layout(), "");
        List<String> newKeys = lesson.newKeys().stream().map(String::toUpperCase).toList();
        for (char c : row.toCharArray()) {
            String k = String.valueOf(c);
            Label key = Ui.label(k, "key");
            if (newKeys.contains(k)) {
                key.getStyleClass().add("key-new");
            }
            keys.getChildren().add(key);
        }
        String rowText = String.join(" ", row.split(""));
        keys.setAccessibleText(newKeys.isEmpty() ? t.get("before.keys", rowText)
            : t.get("before.keys.new", rowText, String.join(", ", newKeys)));
    }

    private String layoutAdjective() {
        String key = "layout.adj." + lesson.language();
        return t.has(key) ? t.get(key) : lesson.layout();
    }

    private String layoutFull() {
        String key = "layout.full." + lesson.language();
        return t.has(key) ? t.get(key) : lesson.layout();
    }

    @Override
    public void focus() {
        actions.focus();
    }

    @Override
    public String opening() {
        return t.get("before.opening", lesson.order(), lesson.title(), layoutFull(), explanation.getText());
    }

    @Override
    protected String description() {
        return layout.getText() + ". " + explanation.getText() + " " + length.getText();
    }

    @Override
    public InstructionReader instruction() {
        return reader;
    }
}
