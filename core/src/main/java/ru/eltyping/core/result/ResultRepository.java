package ru.eltyping.core.result;

import ru.eltyping.core.model.ExerciseResult;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResultRepository {

    void save(ExerciseResult result);

    Optional<ExerciseResult> findByAttemptId(UUID attemptId);

    List<ExerciseResult> findAll();
}
