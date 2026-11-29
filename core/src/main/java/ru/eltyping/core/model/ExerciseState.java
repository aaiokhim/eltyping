package ru.eltyping.core.model;

import java.util.Objects;
import java.util.UUID;

public record ExerciseState(
    UUID attemptId,
    String lessonId,
    int lessonVersion,
    int position,
    int errorCount,
    ExerciseStatus status
) {
    public ExerciseState {
        Objects.requireNonNull(attemptId, "attemptId");
        Objects.requireNonNull(status, "status");

        if (lessonId == null || lessonId.isBlank()) {
            throw new IllegalArgumentException(
                "lessonId must not be empty"
            );
        }

        if (lessonVersion < 1) {
            throw new IllegalArgumentException(
                "lessonVersion must be positive"
            );
        }

        if (position < 0 || errorCount < 0) {
            throw new IllegalArgumentException(
                "Position and error count cannot be negative"
            );
        }
    }
}
