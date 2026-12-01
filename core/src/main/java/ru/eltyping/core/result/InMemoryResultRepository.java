package ru.eltyping.core.result;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

import ru.eltyping.core.model.ExerciseResult;

public final class InMemoryResultRepository implements ResultRepository {

    private static final Comparator<ExerciseResult> NEWEST_FIRST =
        Comparator.comparing(ExerciseResult::completedAt).reversed();

    private final Map<UUID, ExerciseResult> results = new LinkedHashMap<>();

    @Override
    public void save(ExerciseResult result) {
        Objects.requireNonNull(result, "result");
        results.put(result.attemptId(), result);
    }

    @Override
    public Optional<ExerciseResult> findByAttemptId(UUID attemptId) {
        Objects.requireNonNull(attemptId, "attemptId");
        return Optional.ofNullable(results.get(attemptId));
    }

    @Override
    public List<ExerciseResult> findAll() {
        return List.copyOf(results.values());
    }

    @Override
    public List<ExerciseResult> findByLesson(String lessonId) {
        Objects.requireNonNull(lessonId, "lessonId");
        return newestFirst(r -> r.lessonId().equals(lessonId));
    }

    @Override
    public List<ExerciseResult> findByCourse(String courseId) {
        Objects.requireNonNull(courseId, "courseId");
        return newestFirst(r -> r.courseId().equals(courseId));
    }

    @Override
    public Optional<ExerciseResult> findPrevious(UUID attemptId) {
        ExerciseResult current = findByAttemptId(attemptId).orElse(null);
        if (current == null) {
            return Optional.empty();
        }
        return newestFirst(r -> r.lessonId().equals(current.lessonId())
                && r.lessonVersion() == current.lessonVersion()
                && r.completedAt().isBefore(current.completedAt()))
            .stream().findFirst();
    }

    @Override
    public Optional<ExerciseResult> findBest(String lessonId, int lessonVersion) {
        Objects.requireNonNull(lessonId, "lessonId");
        return results.values().stream()
            .filter(r -> r.lessonId().equals(lessonId) && r.lessonVersion() == lessonVersion)
            .max(Comparator.comparingDouble(ExerciseResult::charactersPerMinute)
                .thenComparingDouble(ExerciseResult::accuracy));
    }

    private List<ExerciseResult> newestFirst(Predicate<ExerciseResult> filter) {
        return results.values().stream().filter(filter).sorted(NEWEST_FIRST).toList();
    }
}
