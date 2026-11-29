package ru.eltyping.core.course;

public record Lesson(
    String id,
    int version,
    String language,
    String type,
    Instructions instructions,
    String targetText
) {
    public record Instructions(
        String child,
        String adult
    ) {}
}
