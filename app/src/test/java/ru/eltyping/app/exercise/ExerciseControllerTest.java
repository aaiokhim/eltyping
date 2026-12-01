package ru.eltyping.app.exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.eltyping.app.TestTexts;
import ru.eltyping.app.speech.SpokenChars;
import ru.eltyping.app.text.Texts;
import ru.eltyping.core.course.Course;
import ru.eltyping.core.course.InMemoryCourseRepository;
import ru.eltyping.core.course.Lesson;
import ru.eltyping.core.course.LessonType;
import ru.eltyping.core.engine.DefaultExerciseEngine;
import ru.eltyping.core.model.KeyInput;
import ru.eltyping.core.model.Modifier;

class ExerciseControllerTest {

    private final AtomicLong clock = new AtomicLong();
    private final Texts t = TestTexts.adult();
    private ExerciseController letters;
    private ExerciseController words;

    private static Lesson lesson(String id, LessonType type, List<String> lines) {
        return new Lesson(id, 1, "c", 1, "Буквы П и Р", "ru", "ЙЦУКЕН", type, List.of("П", "Р"), null,
            new Lesson.Instructions("Набери.", "Наберите строку."), lines);
    }

    @BeforeEach
    void setUp() {
        Lesson a = lesson("a", LessonType.LETTERS, List.of("па", "р"));
        var repo = new InMemoryCourseRepository(List.of(new Course("c", "Курс", "ru", "ЙЦУКЕН", "")), List.of(a,
            new Lesson("b", 1, "c", 2, "Слова", "ru", "ЙЦУКЕН", LessonType.WORDS, List.of(), null,
                new Lesson.Instructions("x", "y"), List.of("вода жар"))));
        SpokenChars spoken = new SpokenChars(t);
        letters = new ExerciseController(() -> new DefaultExerciseEngine(repo, clock::get, Instant::now), a, t, spoken);
        words = new ExerciseController(() -> new DefaultExerciseEngine(repo, clock::get, Instant::now),
            repo.findLessonById("b").orElseThrow(), t, spoken);
        letters.start();
        words.start();
    }

    private KeyInput type(String ch) {
        clock.addAndGet(200_000_000);
        return new KeyInput("A", ch, Set.of(), false, clock.get());
    }

    @Test
    void correctKeyNamesTheNextCharacter() {
        Feedback f = letters.onInput(type("п"));
        assertEquals(Feedback.Kind.OK, f.kind());
        assertEquals("а", f.speech());
        assertEquals("✓ Верно", f.status());
    }

    @Test
    void wrongKeySaysWhatIsNeeded() {
        Feedback f = letters.onInput(type("р"));
        assertEquals(Feedback.Kind.ERROR, f.kind());
        assertEquals("Ошибка. Нужно: п.", f.speech());
        assertEquals("✗ Ошибка, нужно: п", f.status());
    }

    @Test
    void otherLayoutIsReported() {
        Feedback f = letters.onInput(type("g")); // клавиша П в английской раскладке
        assertEquals("Похоже, включена английская раскладка. Переключите язык ввода.", f.speech());
    }

    @Test
    void altCommandsAreNotInput() {
        Feedback f = letters.onInput(new KeyInput("SPACE", " ", Set.of(Modifier.ALT), false, 1));
        assertEquals(Feedback.NONE, f);
        assertEquals(0, letters.state().position());
    }

    @Test
    void endOfLineReadsTheNextLine() {
        letters.onInput(type("п"));
        Feedback f = letters.onInput(type("а"));
        assertEquals("Строка 1 готова. Строка 2 из 2: р.", f.speech());
        assertEquals("✓ Строка 1 готова", f.status());
    }

    @Test
    void lastCharacterCompletesWithResult() {
        letters.onInput(type("п"));
        letters.onInput(type("а"));
        Feedback f = letters.onInput(type("р"));
        assertEquals(Feedback.Kind.COMPLETED, f.kind());
        assertNull(f.speech());
        assertTrue(letters.completed());
        assertEquals(3, letters.result().orElseThrow().correctCount());
        assertEquals(Feedback.NONE, letters.onInput(type("р")), "после конца нажатия не ломают экран");
    }

    @Test
    void remainingIsReadByLettersOrAsText() {
        letters.onInput(type("п"));
        assertEquals("а. Осталось 1 символ.", letters.remainingSpeech());
        assertEquals("вода жар. Осталось 8 символов.", words.remainingSpeech());
    }

    @Test
    void headerProgressAndPause() {
        letters.onInput(type("р"));
        letters.onInput(type("п"));
        assertEquals("Урок 1 · Буквы П и Р · строка 1 из 2", letters.header());
        assertTrue(letters.progress().startsWith("Набрано 1 из 3 · ошибок 1 · время 0:0"), letters.progress());
        letters.pause();
        assertEquals("Время остановлено. Набрано 1 из 3, ошибок 1.", letters.pauseSummary());
        assertEquals(Feedback.NONE, letters.onInput(type("а")), "на паузе ввод не идёт");
        letters.resume();
        assertEquals(Feedback.Kind.OK, letters.onInput(type("а")).kind());
    }

    @Test
    void restartDuringPauseBeginsANewAttempt() {
        letters.onInput(type("п"));
        letters.pause();
        letters.start();
        assertEquals(0, letters.state().position());
        assertEquals(Feedback.Kind.OK, letters.onInput(type("п")).kind());
    }

    @Test
    void fullScreenSpeechHasInstructionAndTask() {
        assertEquals("Урок 1. Буквы П и Р. Наберите строку. Строка 1 из 2. Наберите: п, а. "
            + "Escape — пауза, Alt+Enter — что осталось набрать.", letters.fullSpeech(false));
        assertEquals("Упражнение. Строка 1 из 2: п, а.", letters.openingSpeech());
    }
}
