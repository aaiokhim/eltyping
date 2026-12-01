package ru.eltyping.app;

import java.util.Objects;

import ru.eltyping.app.nav.Navigator;
import ru.eltyping.app.progress.Progress;
import ru.eltyping.app.settings.Option;
import ru.eltyping.app.settings.Settings;
import ru.eltyping.app.speech.SpokenChars;
import ru.eltyping.app.speech.SwitchableAnnouncer;
import ru.eltyping.app.text.Formats;
import ru.eltyping.app.text.Texts;
import ru.eltyping.core.course.CourseRepository;
import ru.eltyping.core.engine.DefaultExerciseEngine;
import ru.eltyping.core.engine.ExerciseEngine;
import ru.eltyping.core.result.ResultRepository;

/** Всё, что нужно экранам: настройки, тексты, речь, данные ядра и навигация. */
public final class AppContext {

    private final Settings settings;
    private final Texts texts;
    private final SwitchableAnnouncer announcer;
    private final SpokenChars spoken;
    private final CourseRepository courses;
    private final ResultRepository results;
    private final Progress progress;
    private Navigator navigator;

    public AppContext(Settings settings, Texts texts, SwitchableAnnouncer announcer,
                      CourseRepository courses, ResultRepository results) {
        this.settings = Objects.requireNonNull(settings);
        this.texts = Objects.requireNonNull(texts);
        this.announcer = Objects.requireNonNull(announcer);
        this.courses = Objects.requireNonNull(courses);
        this.results = Objects.requireNonNull(results);
        this.spoken = new SpokenChars(texts);
        this.progress = new Progress(courses, results);
    }

    public Settings settings() {
        return settings;
    }

    public Texts texts() {
        return texts;
    }

    public SwitchableAnnouncer announcer() {
        return announcer;
    }

    public SpokenChars spoken() {
        return spoken;
    }

    public CourseRepository courses() {
        return courses;
    }

    public ResultRepository results() {
        return results;
    }

    public Progress progress() {
        return progress;
    }

    /** Форматы с текущими единицами скорости. */
    public Formats formats() {
        return new Formats(texts, settings.speedInWords());
    }

    /** Новый движок на каждую попытку. */
    public ExerciseEngine newEngine() {
        return new DefaultExerciseEngine(courses);
    }

    public Navigator navigator() {
        return navigator;
    }

    public void setNavigator(Navigator navigator) {
        this.navigator = navigator;
    }

    /** Высота строки списка для выбранного размера текста, в пикселях. */
    public double cellHeight() {
        return switch (settings.get(Option.TEXT_SIZE)) {
            case "large" -> 56;
            case "huge" -> 72;
            default -> 44;
        };
    }
}
