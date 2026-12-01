package ru.eltyping.core.engine;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

import ru.eltyping.core.course.CourseRepository;
import ru.eltyping.core.course.Lesson;
import ru.eltyping.core.keyboard.LayoutMapper;
import ru.eltyping.core.model.ExerciseResult;
import ru.eltyping.core.model.ExerciseState;
import ru.eltyping.core.model.ExerciseStatus;
import ru.eltyping.core.model.InputOutcome;
import ru.eltyping.core.model.InputResult;
import ru.eltyping.core.model.KeyInput;
import ru.eltyping.core.model.Keystroke;
import ru.eltyping.core.model.Modifier;

/** Движок упражнения на уроках из {@link CourseRepository}. Бывший StubExerciseEngine. */
public final class DefaultExerciseEngine implements ExerciseEngine {

    private final CourseRepository courses;
    private final LongSupplier nanoClock;
    private final Supplier<Instant> wallClock;

    private Lesson lesson;
    private UUID attemptId;
    private ExerciseStatus status;
    private int lineIndex;
    private int positionInLine;
    private int doneBeforeLine;
    private int correctCount;
    private int errorCount;
    private long activeNanos;
    /** Начало текущего отрезка набора; null, пока время не идёт. */
    private Long segmentStart;
    private final List<Keystroke> keystrokes = new ArrayList<>();
    private ExerciseResult result;

    public DefaultExerciseEngine(CourseRepository courses) {
        this(courses, System::nanoTime, Instant::now);
    }

    /** Часы можно подменить в тестах. */
    public DefaultExerciseEngine(CourseRepository courses, LongSupplier nanoClock, Supplier<Instant> wallClock) {
        this.courses = Objects.requireNonNull(courses, "courses");
        this.nanoClock = Objects.requireNonNull(nanoClock, "nanoClock");
        this.wallClock = Objects.requireNonNull(wallClock, "wallClock");
    }

    @Override
    public ExerciseState start(String lessonId, int lessonVersion) {
        if (lessonId == null || lessonId.isBlank()) {
            throw new IllegalArgumentException("Lesson ID must not be empty");
        }
        if (lessonVersion < 1) {
            throw new IllegalArgumentException("Lesson version must be positive");
        }
        if (status != null && status != ExerciseStatus.COMPLETED) {
            throw new IllegalStateException("An unfinished exercise already exists");
        }
        Lesson found = courses.findLessonById(lessonId)
            .orElseThrow(() -> new IllegalArgumentException("Unknown lesson: " + lessonId));
        if (found.version() != lessonVersion) {
            throw new IllegalArgumentException("Lesson " + lessonId + " has version " + found.version()
                + ", not " + lessonVersion);
        }
        lesson = found;
        attemptId = UUID.randomUUID();
        status = ExerciseStatus.IN_PROGRESS;
        lineIndex = 0;
        positionInLine = 0;
        doneBeforeLine = 0;
        correctCount = 0;
        errorCount = 0;
        activeNanos = 0;
        segmentStart = null;
        keystrokes.clear();
        result = null;
        return snapshot(activeNanos);
    }

    @Override
    public InputResult handleInput(KeyInput input) {
        Objects.requireNonNull(input, "input");
        requireStarted();
        if (status != ExerciseStatus.IN_PROGRESS) {
            throw new IllegalStateException("Exercise is not in progress");
        }
        String line = currentLine();
        String expected = String.valueOf(line.charAt(positionInLine));
        String actual = input.character();

        boolean altCommand = input.has(Modifier.ALT) && !input.has(Modifier.CTRL);
        if (actual == null || altCommand) {
            return new InputResult(InputOutcome.IGNORED, expected, actual, false, currentState());
        }

        if (segmentStart == null) {
            segmentStart = input.timeNanos();
        }
        boolean ok = expected.equals(actual);
        keystrokes.add(new Keystroke(expected, input.key(), actual, input.modifiers(), input.timeNanos(), ok));

        if (!ok) {
            errorCount++;
            InputOutcome outcome = LayoutMapper.isOtherLayout(expected, actual)
                ? InputOutcome.WRONG_LAYOUT : InputOutcome.WRONG;
            return new InputResult(outcome, expected, actual, false, currentState());
        }

        correctCount++;
        positionInLine++;
        boolean lineCompleted = positionInLine == line.length();
        if (lineCompleted) {
            if (lineIndex < lesson.lines().size() - 1) {
                doneBeforeLine += line.length();
                lineIndex++;
                positionInLine = 0;
            } else {
                activeNanos += Math.max(0, input.timeNanos() - segmentStart);
                segmentStart = null;
                status = ExerciseStatus.COMPLETED;
                result = new ExerciseResult(attemptId, lesson.id(), lesson.version(), lesson.courseId(),
                    correctCount, errorCount, activeNanos / 1_000_000, wallClock.get(), keystrokes);
            }
        }
        return new InputResult(InputOutcome.CORRECT, expected, actual, lineCompleted, currentState());
    }

    @Override
    public ExerciseState pause() {
        requireStarted();
        if (status != ExerciseStatus.IN_PROGRESS) {
            throw new IllegalStateException("Only an active exercise can be paused");
        }
        if (segmentStart != null) {
            activeNanos += Math.max(0, nanoClock.getAsLong() - segmentStart);
            segmentStart = null;
        }
        status = ExerciseStatus.PAUSED;
        return snapshot(activeNanos);
    }

    @Override
    public ExerciseState resume() {
        requireStarted();
        if (status != ExerciseStatus.PAUSED) {
            throw new IllegalStateException("Only a paused exercise can be resumed");
        }
        // Время снова пойдёт со следующего нажатия.
        status = ExerciseStatus.IN_PROGRESS;
        return snapshot(activeNanos);
    }

    @Override
    public ExerciseState getState() {
        requireStarted();
        return currentState();
    }

    @Override
    public Optional<ExerciseResult> result() {
        return Optional.ofNullable(result);
    }

    private ExerciseState currentState() {
        long running = segmentStart == null ? 0 : Math.max(0, nanoClock.getAsLong() - segmentStart);
        return snapshot(activeNanos + running);
    }

    private ExerciseState snapshot(long nanos) {
        return new ExerciseState(attemptId, lesson.id(), lesson.version(), lineIndex, lesson.lines().size(),
            currentLine(), positionInLine, doneBeforeLine + positionInLine, lesson.totalLength(),
            errorCount, nanos / 1_000_000, status);
    }

    private String currentLine() {
        return lesson.lines().get(lineIndex);
    }

    private void requireStarted() {
        if (status == null) {
            throw new IllegalStateException("Exercise has not been started");
        }
    }
}
