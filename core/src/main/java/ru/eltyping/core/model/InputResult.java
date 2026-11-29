package ru.eltyping.core.model;

import java.util.Objects;

public record InputResult(
    boolean correct,
    String expectedCharacter,
    String actualCharacter,
    ExerciseState state
) {
    public InputResult {
        Objects.requireNonNull(
            expectedCharacter, "expectedCharacter"
        );
        Objects.requireNonNull(state, "state");
    }
}
