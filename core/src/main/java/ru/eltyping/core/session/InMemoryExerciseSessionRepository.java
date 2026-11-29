package ru.eltyping.core.session;

import ru.eltyping.core.model.ExerciseState;
import ru.eltyping.core.model.ExerciseStatus;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class InMemoryExerciseSessionRepository
    implements ExerciseSessionRepository {

    private final Map<UUID, ExerciseState> sessions =
        new LinkedHashMap<>();

    @Override
    public void save(ExerciseState state) {
        Objects.requireNonNull(state, "state");

        if (state.status() == ExerciseStatus.COMPLETED) {
            throw new IllegalArgumentException(
                "Completed exercises cannot be saved as sessions"
            );
        }

        sessions.put(state.attemptId(), state);
    }

    @Override
    public Optional<ExerciseState> findByAttemptId(
        UUID attemptId
    ) {
        Objects.requireNonNull(attemptId, "attemptId");

        return Optional.ofNullable(
            sessions.get(attemptId)
        );
    }

    @Override
    public List<ExerciseState> findAll() {
        return List.copyOf(sessions.values());
    }

    @Override
    public void deleteByAttemptId(UUID attemptId) {
        Objects.requireNonNull(attemptId, "attemptId");

        sessions.remove(attemptId);
    }
}
