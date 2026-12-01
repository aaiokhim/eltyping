package ru.eltyping.core.result;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import ru.eltyping.core.model.ExerciseResult;

/** Завершённые попытки. Экраны «Итоги упражнения», «Итоги курса», «Мои результаты». */
public interface ResultRepository {

    void save(ExerciseResult result);

    Optional<ExerciseResult> findByAttemptId(UUID attemptId);

    /** Все попытки в порядке сохранения. */
    List<ExerciseResult> findAll();

    /** Попытки урока, новые сверху. */
    List<ExerciseResult> findByLesson(String lessonId);

    /** Попытки всех уроков курса, новые сверху. */
    List<ExerciseResult> findByCourse(String courseId);

    /** Прошлая попытка того же урока и той же версии, завершённая раньше указанной. */
    Optional<ExerciseResult> findPrevious(UUID attemptId);

    /** Лучшая попытка урока этой версии: самая высокая скорость, при равной — точность. */
    Optional<ExerciseResult> findBest(String lessonId, int lessonVersion);
}
