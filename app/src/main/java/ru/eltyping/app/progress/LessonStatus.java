package ru.eltyping.app.progress;

/** Состояние урока в списке уроков курса. */
public enum LessonStatus {
    /** Есть хотя бы одна завершённая попытка. */
    PASSED,
    /** Можно начать: предыдущий урок пройден. */
    AVAILABLE,
    /** Закрыт, пока не пройден предыдущий урок. */
    LOCKED
}
