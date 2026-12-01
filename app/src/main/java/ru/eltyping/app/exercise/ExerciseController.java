package ru.eltyping.app.exercise;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import ru.eltyping.app.speech.SpokenChars;
import ru.eltyping.app.text.Formats;
import ru.eltyping.app.text.Texts;
import ru.eltyping.core.course.Lesson;
import ru.eltyping.core.engine.ExerciseEngine;
import ru.eltyping.core.model.ExerciseResult;
import ru.eltyping.core.model.ExerciseState;
import ru.eltyping.core.model.ExerciseStatus;
import ru.eltyping.core.model.InputResult;
import ru.eltyping.core.model.KeyInput;

/**
 * Упражнение без JavaFX: передаёт нажатия движку и решает, что показать и сказать.
 * Экран только рисует то, что отсюда пришло, поэтому всё поведение проверяется тестами.
 */
public final class ExerciseController {

    private final Supplier<ExerciseEngine> engines;
    private final Lesson lesson;
    private ExerciseEngine engine;
    private final Texts t;
    private final SpokenChars spoken;
    private ExerciseState state;

    /**
     * @param engines новый движок на каждую попытку: «Начать заново» на паузе начинает
     *                попытку с чистого листа, а незавершённую движок перезапустить не даёт
     */
    public ExerciseController(Supplier<ExerciseEngine> engines, Lesson lesson, Texts t, SpokenChars spoken) {
        this.engines = Objects.requireNonNull(engines);
        this.lesson = Objects.requireNonNull(lesson);
        this.t = Objects.requireNonNull(t);
        this.spoken = Objects.requireNonNull(spoken);
    }

    /** Начать попытку заново (и при первом показе, и по «Начать заново»). */
    public ExerciseState start() {
        engine = engines.get();
        state = engine.start(lesson.id(), lesson.version());
        return state;
    }

    public boolean started() {
        return engine != null;
    }

    public Lesson lesson() {
        return lesson;
    }

    /** Текущее состояние, время — на этот момент. */
    public ExerciseState state() {
        state = engine.getState();
        return state;
    }

    public void pause() {
        if (started() && engine.getState().status() == ExerciseStatus.IN_PROGRESS) {
            state = engine.pause();
        }
    }

    public void resume() {
        if (started() && engine.getState().status() == ExerciseStatus.PAUSED) {
            state = engine.resume();
        }
    }

    public boolean completed() {
        return started() && engine.getState().status() == ExerciseStatus.COMPLETED;
    }

    public Optional<ExerciseResult> result() {
        return started() ? engine.result() : Optional.empty();
    }

    /** Нажатие, которое не оказалось командой. */
    public Feedback onInput(KeyInput in) {
        if (!started() || engine.getState().status() != ExerciseStatus.IN_PROGRESS) {
            return Feedback.NONE;
        }
        InputResult r = engine.handleInput(in);
        state = r.state();
        String need = spoken.spoken(r.expectedCharacter());
        return switch (r.outcome()) {
            case IGNORED -> Feedback.NONE;
            case WRONG -> new Feedback(Feedback.Kind.ERROR,
                t.get("exercise.status.error", need), t.get("exercise.wrong", need));
            case WRONG_LAYOUT -> new Feedback(Feedback.Kind.ERROR,
                t.get("exercise.status.layout", need),
                t.get("exercise.wrongLayout", t.get(isCyrillic(r.expectedCharacter())
                    ? "layout.adj.en" : "layout.adj.ru")));
            case CORRECT -> correct(r);
        };
    }

    private Feedback correct(InputResult r) {
        if (state.status() == ExerciseStatus.COMPLETED) {
            return new Feedback(Feedback.Kind.COMPLETED, t.get("exercise.status.finished"), null);
        }
        if (r.lineCompleted()) {
            int done = state.lineIndex(); // строка уже переключена на следующую
            return new Feedback(Feedback.Kind.OK, t.get("exercise.status.lineDone", done),
                t.get("exercise.lineDone", done) + " " + lineSpeech());
        }
        return new Feedback(Feedback.Kind.OK, t.get("exercise.status.ok"),
            spoken.spoken(state.expectedCharacter()));
    }

    /** «Строка 2 из 3: ф, ы, в, а» — текущая строка целиком. */
    public String lineSpeech() {
        return t.get("exercise.line", state.lineIndex() + 1, state.lineCount(), read(state.currentLine()));
    }

    /** Alt+Enter: что осталось набрать в строке и сколько символов. */
    public String remainingSpeech() {
        ExerciseState s = state();
        if (s.status() == ExerciseStatus.COMPLETED) {
            return t.get("exercise.finished");
        }
        return t.get("exercise.remaining", read(s.remainingInLine()),
            t.count(s.remainingInLineCount(), "unit.char"));
    }

    /** Alt+Пробел: весь экран — урок, инструкция, задание и главные клавиши. */
    public String fullSpeech(boolean child) {
        ExerciseState s = state();
        return t.get("exercise.full", lesson.order(), lesson.title(), lesson.instructions().forChild(child),
            s.lineIndex() + 1, s.lineCount(), read(s.remainingInLine()));
    }

    /** При открытии упражнения. */
    public String openingSpeech() {
        return t.get("exercise.opening") + " " + lineSpeech();
    }

    /** «Урок 4 · Буквы П и Р · строка 3 из 12» */
    public String header() {
        return t.get("exercise.header", lesson.order(), lesson.title(), state.lineIndex() + 1, state.lineCount());
    }

    /** «Набрано 5 из 17 · ошибок 2 · время 0:41» */
    public String progress() {
        ExerciseState s = state();
        return t.get("exercise.progress", s.position(), s.totalLength(), s.errorCount(),
            Formats.clock(s.activeDurationMillis()));
    }

    /** Для паузы: «Набрано 5 из 17, ошибок 2.» */
    public String pauseSummary() {
        ExerciseState s = state();
        return t.get("pause.summary", s.position(), s.totalLength(), s.errorCount());
    }

    /** Текст по буквам для урока на буквы, иначе как есть. */
    private String read(String text) {
        return lesson.type().readByLetters() ? spoken.spokenSequence(text) : text;
    }

    private static boolean isCyrillic(String ch) {
        return ch != null && !ch.isEmpty()
            && Character.UnicodeBlock.of(ch.charAt(0)) == Character.UnicodeBlock.CYRILLIC;
    }
}
