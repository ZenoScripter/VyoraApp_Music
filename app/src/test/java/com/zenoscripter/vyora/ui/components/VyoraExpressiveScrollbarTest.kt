package com.zenoscripter.vyora.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraExpressiveScrollbarTest {

    @Test
    fun `progress spans the scrollable range and stays bounded`() {
        assertEquals(0f, vyoraScrollbarProgress(0, 0f, 100, 10f), 0.0001f)
        assertEquals(0.5f, vyoraScrollbarProgress(45, 0f, 100, 10f), 0.0001f)
        assertEquals(1f, vyoraScrollbarProgress(90, 0f, 100, 10f), 0.0001f)
        assertEquals(1f, vyoraScrollbarProgress(99, 0.9f, 100, 10f), 0.0001f)
        assertTrue(vyoraScrollbarProgress(10, 0.5f, 100, 10f) > vyoraScrollbarProgress(10, 0f, 100, 10f))
    }

    @Test
    fun `empty or fully visible lists never report progress`() {
        assertEquals(0f, vyoraScrollbarProgress(0, 0f, 0, 0f), 0.0001f)
        assertEquals(0f, vyoraScrollbarProgress(0, 0f, 8, 12f), 0.0001f)
    }

    @Test
    fun `drag target maps the full track to the full list`() {
        assertEquals(0, vyoraScrollbarTargetIndex(0f, 100, 10f))
        assertEquals(45, vyoraScrollbarTargetIndex(0.5f, 100, 10f))
        assertEquals(90, vyoraScrollbarTargetIndex(1f, 100, 10f))
        assertEquals(90, vyoraScrollbarTargetIndex(4f, 100, 10f))
        assertEquals(0, vyoraScrollbarTargetIndex(-1f, 100, 10f))
        assertEquals(0, vyoraScrollbarTargetIndex(0.7f, 1, 1f))
        assertEquals(0, vyoraScrollbarTargetIndex(0.7f, 0, 0f))
    }

    @Test
    fun `drag target round trips through progress`() {
        listOf(0, 7, 33, 61, 90).forEach { index ->
            val progress = vyoraScrollbarProgress(index, 0f, 100, 10f)
            assertEquals(index, vyoraScrollbarTargetIndex(progress, 100, 10f))
        }
    }

    @Test
    fun `scrollbar appears only for genuinely long content`() {
        assertFalse(vyoraScrollbarWorthShowing(0, 0f))
        assertFalse(vyoraScrollbarWorthShowing(12, 10f))
        assertFalse(vyoraScrollbarWorthShowing(24, 10f))
        assertTrue(vyoraScrollbarWorthShowing(25, 10f))
        assertTrue(vyoraScrollbarWorthShowing(500, 9.5f))
        assertFalse(vyoraScrollbarWorthShowing(500, 0f))
    }

    @Test
    fun `glyph uses the first letter or a hash for numbers`() {
        assertEquals("B", vyoraScrollbarGlyph("beatles"))
        assertEquals("Ä", vyoraScrollbarGlyph("  äänet"))
        assertEquals("#", vyoraScrollbarGlyph("2Pac"))
        assertEquals("M", vyoraScrollbarGlyph("(…) Mina"))
        assertNull(vyoraScrollbarGlyph("   "))
        assertNull(vyoraScrollbarGlyph(null))
    }
}
