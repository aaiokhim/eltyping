package ru.eltyping.core.engine;

import ru.eltyping.core.model.ExerciseState;
import ru.eltyping.core.model.InputResult;
import ru.eltyping.core.model.KeyInput;

public interface ExerciseEngine {

    ExerciseState start(String lessonId, int lessonVersion);

    InputResult handleInput(KeyInput input);

    ExerciseState pause();

    ExerciseState resume();

    ExerciseState getState();
}
