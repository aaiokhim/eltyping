package ru.eltyping.core.result;

import ru.eltyping.core.model.ExerciseResult;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class InMemoryResultRepository
    implements ResultRepository {

    private final Map<UUID, ExerciseResult> results =
        new LinkedHashMap<>();

    @Override
    public void save(ExerciseResult result) {
        Objects.requireNonNull(result, "result");

        results.put(result.attemptId(), result);
    }

    @Override
    public Optional<ExerciseResult> findByAttemptId(
        UUID attemptId
    ) {
        Objects.requireNonNull(attemptId, "attemptId");

        return Optional.ofNullable(results.get(attemptId));
    }

    @Override
    public List<ExerciseResult> findAll() {
        return List.copyOf(results.values());
    }
}
