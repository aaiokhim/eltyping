package ru.eltyping.core.session;

import ru.eltyping.core.model.ExerciseState;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExerciseSessionRepository {

    void save(ExerciseState state);

    Optional<ExerciseState> findByAttemptId(UUID attemptId);

    List<ExerciseState> findAll();

    void deleteByAttemptId(UUID attemptId);
}
