package ru.eltyping.app.exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;
import ru.eltyping.app.TestTexts;

class InstructionReaderTest {

    @Test
    void splitsIntoSentences() {
        assertEquals(List.of("Новые клавиши: П и Р.", "П — слева.", "Готово?"),
            InstructionReader.split("Новые клавиши: П и Р. П — слева.  Готово?"));
        assertEquals(List.of(), InstructionReader.split("  "));
    }

    @Test
    void walksForwardAndBackWithEdges() {
        InstructionReader r = new InstructionReader("Первое. Второе.", TestTexts.adult());
        assertEquals("Начало инструкции.", r.previous());
        assertEquals("Первое.", r.next());
        assertEquals("Второе.", r.next());
        assertEquals("Конец инструкции.", r.next());
        assertEquals("Второе.", r.previous());
        assertEquals("Первое.", r.previous());
        assertEquals("Начало инструкции.", r.previous());
        assertEquals("Первое.", r.next());
    }
}
