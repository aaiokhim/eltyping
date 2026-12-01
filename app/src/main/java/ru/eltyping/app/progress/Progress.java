package ru.eltyping.app.progress;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import ru.eltyping.core.course.Course;
import ru.eltyping.core.course.CourseRepository;
import ru.eltyping.core.course.Lesson;
import ru.eltyping.core.model.ExerciseResult;
import ru.eltyping.core.model.Keystroke;
import ru.eltyping.core.result.ResultRepository;

/**
 * Прогресс пользователя по курсам, посчитанный из сохранённых попыток.
 * Урок пройден, если у него есть хотя бы одна завершённая попытка;
 * следующий урок открывается, когда пройден предыдущий.
 */
public final class Progress {

    private final CourseRepository courses;
    private final ResultRepository results;

    public Progress(CourseRepository courses, ResultRepository results) {
        this.courses = Objects.requireNonNull(courses);
        this.results = Objects.requireNonNull(results);
    }

    public boolean passed(Lesson lesson) {
        return !results.findByLesson(lesson.id()).isEmpty();
    }

    public LessonStatus status(Lesson lesson) {
        if (passed(lesson)) {
            return LessonStatus.PASSED;
        }
        return previous(lesson).map(p -> passed(p) ? LessonStatus.AVAILABLE : LessonStatus.LOCKED)
            .orElse(LessonStatus.AVAILABLE);
    }

    /** Предыдущий урок курса. */
    public Optional<Lesson> previous(Lesson lesson) {
        List<Lesson> list = courses.findLessons(lesson.courseId());
        int i = indexOf(list, lesson);
        return i > 0 ? Optional.of(list.get(i - 1)) : Optional.empty();
    }

    /** Следующий урок курса. */
    public Optional<Lesson> next(Lesson lesson) {
        List<Lesson> list = courses.findLessons(lesson.courseId());
        int i = indexOf(list, lesson);
        return i >= 0 && i + 1 < list.size() ? Optional.of(list.get(i + 1)) : Optional.empty();
    }

    public int lessonCount(String courseId) {
        return courses.findLessons(courseId).size();
    }

    public int passedCount(String courseId) {
        return (int) courses.findLessons(courseId).stream().filter(this::passed).count();
    }

    public boolean completed(String courseId) {
        int count = lessonCount(courseId);
        return count > 0 && passedCount(courseId) == count;
    }

    public boolean started(String courseId) {
        return !results.findByCourse(courseId).isEmpty();
    }

    /** Первый непройденный урок курса. */
    public Optional<Lesson> nextToStudy(String courseId) {
        return courses.findLessons(courseId).stream().filter(l -> !passed(l)).findFirst();
    }

    /**
     * Курс для «Продолжить обучение»: тот, где была последняя попытка, если он не завершён;
     * иначе первый незавершённый курс на выбранном языке, иначе любой незавершённый.
     */
    public Optional<Course> currentCourse(String language) {
        Optional<Course> recent = results.findAll().stream()
            .max(Comparator.comparing(ExerciseResult::completedAt))
            .flatMap(r -> courses.findCourseById(r.courseId()))
            .filter(c -> !completed(c.id()));
        if (recent.isPresent()) {
            return recent;
        }
        List<Course> open = courses.findCourses().stream().filter(c -> !completed(c.id())).toList();
        return open.stream().filter(c -> c.language().equals(language)).findFirst()
            .or(() -> open.stream().findFirst());
    }

    public Optional<ExerciseResult> best(Lesson lesson) {
        return results.findBest(lesson.id(), lesson.version());
    }

    /** Последняя попытка в курсе. */
    public Optional<ExerciseResult> last(String courseId) {
        return results.findByCourse(courseId).stream().findFirst();
    }

    /** Сводка по курсу; пусто, если попыток не было. */
    public Optional<CourseSummary> summary(String courseId) {
        List<ExerciseResult> all = results.findByCourse(courseId);
        if (all.isEmpty()) {
            return Optional.empty();
        }
        ExerciseResult last = all.get(0);
        ExerciseResult first = all.get(all.size() - 1);
        long total = all.stream().mapToLong(ExerciseResult::activeDurationMillis).sum();
        int days = (int) all.stream()
            .map(r -> LocalDate.ofInstant(r.completedAt(), ZoneId.systemDefault()))
            .distinct().count();
        Map<String, Integer> errors = new HashMap<>();
        for (ExerciseResult r : all) {
            for (Keystroke k : r.keystrokes()) {
                String expected = k.expectedCharacter();
                if (!k.correct() && expected != null && !expected.isEmpty()
                    && Character.isLetter(expected.codePointAt(0))) {
                    errors.merge(expected.toUpperCase(), 1, Integer::sum);
                }
            }
        }
        List<String> most = errors.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                .thenComparing(Map.Entry.comparingByKey()))
            .limit(3).map(Map.Entry::getKey).toList();
        return Optional.of(new CourseSummary(lessonCount(courseId), passedCount(courseId),
            first, last, total, days, most));
    }

    private static int indexOf(List<Lesson> list, Lesson lesson) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id().equals(lesson.id())) {
                return i;
            }
        }
        return -1;
    }
}
