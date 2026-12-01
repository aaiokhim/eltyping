package ru.eltyping.core.keyboard;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LayoutMapperTest {

    @Test
    void shouldMapKeysBetweenLayouts() {
        assertEquals("a", LayoutMapper.onOtherLayout("ф"));
        assertEquals("ф", LayoutMapper.onOtherLayout("a"));
        assertEquals("Ж", LayoutMapper.onOtherLayout(":"));
        assertEquals(";", LayoutMapper.onOtherLayout("ж"));
        assertNull(LayoutMapper.onOtherLayout("5"));
    }

    @Test
    void shouldDetectOtherLayout() {
        assertTrue(LayoutMapper.isOtherLayout("ф", "a"));
        assertTrue(LayoutMapper.isOtherLayout("a", "ф"));
        assertFalse(LayoutMapper.isOtherLayout("ф", "ы"));
        assertFalse(LayoutMapper.isOtherLayout("ф", "ф"));
        assertFalse(LayoutMapper.isOtherLayout("ф", null));
    }
}
