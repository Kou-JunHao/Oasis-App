package io.github.xiaotong6666.uihelper.miuix.primitive

import androidx.compose.ui.unit.IntSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MiuixOs4SingleChoiceTabsTest {
    @Test
    fun `all equal slots must fit the widest label and native padding`() {
        assertEquals(0, inset(358, 40))
        assertNull(inset(357, 40))
    }

    @Test
    fun `large text falls back when the native track is not tall enough`() {
        assertNull(inset(500, 39))
    }

    @Test
    fun `slim glass gutters shrink before switching to classic tabs`() {
        fun insetAtWidth(width: Int) = glassSegmentedTabsInset(
            available = IntSize(width, 105),
            label = IntSize(138, 44),
            count = 4,
            trackPaddingPx = 8,
            tabGapPx = 21,
            labelPaddingPx = 42,
            requestedInsetPx = 16,
        )

        assertEquals(16, insetAtWidth(1016))
        assertEquals(4, insetAtWidth(975))
        assertNull(insetAtWidth(952))
    }

    private fun inset(width: Int, height: Int): Int? = glassSegmentedTabsInset(
        available = IntSize(width, height),
        label = IntSize(50, 34),
        count = 4,
        trackPaddingPx = 3,
        tabGapPx = 8,
        labelPaddingPx = 16,
    )
}
