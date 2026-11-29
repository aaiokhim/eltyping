package ru.eltyping.core.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record ExerciseResult(
    UUID attemptId,
    String lessonId,
    int lessonVersion,
    int correctCount,
    int errorCount,
    long activeDurationMillis,
    Instant completedAt
) {
    public ExerciseResult {
        Objects.requireNonNull(attemptId, "attemptId");
        Objects.requireNonNull(completedAt, "completedAt");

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

        if (correctCount < 0 || errorCount < 0) {
            throw new IllegalArgumentException(
                "Input counts cannot be negative"
            );
        }

        if (activeDurationMillis < 0) {
            throw new IllegalArgumentException(
                "Duration cannot be negative"
            );
        }
    }
}
