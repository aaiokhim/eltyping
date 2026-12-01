package ru.eltyping.app.text;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.Instant;

import ru.eltyping.core.model.ExerciseResult;

/** Числа, время и скорость для экранов и речи. */
public final class Formats {

    private static final DateTimeFormatter DATE_TIME =
        DateTimeFormatter.ofPattern("d MMM, HH:mm", Texts.LOCALE);

    private final Texts t;
    private final boolean speedInWords;

    /**
     * @param t            тексты
     * @param speedInWords скорость в словах в минуту, а не в знаках (настройка «Единицы скорости»)
     */
    public Formats(Texts t, boolean speedInWords) {
        this.t = t;
        this.speedInWords = speedInWords;
    }

    /** Время на экране: «0:41», «2:54», «1:02:05». */
    public static String clock(long millis) {
        long s = millis / 1000;
        long h = s / 3600;
        long m = s % 3600 / 60;
        long sec = s % 60;
        return h > 0 ? String.format("%d:%02d:%02d", h, m, sec) : String.format("%d:%02d", m, sec);
    }

    /** Время для речи: «2 минуты 54 секунды», «41 секунда». */
    public String spokenDuration(long millis) {
        long s = millis / 1000;
        long m = s / 60;
        long sec = s % 60;
        if (m == 0) {
            return t.count(sec, "unit.second");
        }
        return sec == 0 ? t.count(m, "unit.minute") : t.count(m, "unit.minute") + " " + t.count(sec, "unit.second");
    }

    /** Долгое время: «4 ч 10 мин», «25 мин». */
    public String longDuration(long millis) {
        long minutes = Math.round(millis / 60_000.0);
        long h = minutes / 60;
        long m = minutes % 60;
        return h > 0 ? t.get("format.hoursMinutes", h, m) : t.get("format.minutes", m);
    }

    /** Скорость числом в выбранных единицах. */
    public long speedValue(ExerciseResult r) {
        return Math.round(speedInWords ? r.wordsPerMinute() : r.charactersPerMinute());
    }

    /** «118 зн/мин» или «24 сл/мин». */
    public String speed(long value) {
        return t.get(speedInWords ? "format.speed.words" : "format.speed.chars", value);
    }

    /** «118 знаков в минуту». */
    public String spokenSpeed(long value) {
        return t.count(value, speedInWords ? "unit.word" : "unit.sign") + " " + t.get("unit.perMinute");
    }

    public String speed(ExerciseResult r) {
        return speed(speedValue(r));
    }

    /** Точность в процентах числом. */
    public static long percent(ExerciseResult r) {
        return Math.round(r.accuracy() * 100);
    }

    /** «12 нояб., 14:20». */
    public static String dateTime(Instant instant) {
        return DATE_TIME.format(instant.atZone(ZoneId.systemDefault()));
    }
}
