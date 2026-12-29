package io.github.xiaotong6666.uihelper.fluent

import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClampedBelowPopupPositionProviderTest {

    private val provider = ClampedBelowPopupPositionProvider(
        minTopPx = 120,
        bottomMarginPx = 36,
        horizontalMarginPx = 24,
        gapPx = 12,
    )

    private val windowSize = IntSize(width = 1080, height = 2400)
    private val popupSize = IntSize(width = 480, height = 520)

    @Test
    fun anchorsDirectlyBelowAndRightAlignedInLtr() {
        val anchor = IntRect(left = 700, top = 400, right = 1030, bottom = 500)
        val pos = provider.calculatePosition(anchor, windowSize, LayoutDirection.Ltr, popupSize)
        assertEquals(550, pos.x)
        assertEquals(512, pos.y)
    }

    @Test
    fun neverBreaksPastTopSafeAreaWhenAnchorMovesUpwardOffscreen() {
        val offscreenTopAnchor = IntRect(left = 700, top = -400, right = 1030, bottom = -300)
        val pos = provider.calculatePosition(offscreenTopAnchor, windowSize, LayoutDirection.Ltr, popupSize)
        assertEquals(120, pos.y)
        assertTrue(pos.y >= 120)
    }

    @Test
    fun clampsWithinBottomAndHorizontalMargins() {
        val nearBottomAnchor = IntRect(left = 800, top = 2100, right = 1070, bottom = 2200)
        val pos = provider.calculatePosition(nearBottomAnchor, windowSize, LayoutDirection.Ltr, popupSize)
        assertEquals(1080 - 480 - 24, pos.x)
        assertEquals(2400 - 520 - 36, pos.y)
    }

    @Test
    fun alignsLeftInRtl() {
        val anchor = IntRect(left = 80, top = 400, right = 380, bottom = 500)
        val pos = provider.calculatePosition(anchor, windowSize, LayoutDirection.Rtl, popupSize)
        assertEquals(80, pos.x)
        assertEquals(512, pos.y)
    }

    @Test
    fun clampsLeftEdgeAndHandlesOversizedPopupGracefully() {
        val leftAnchor = IntRect(left = 0, top = 100, right = 100, bottom = 140)
        val pos = provider.calculatePosition(leftAnchor, windowSize, LayoutDirection.Ltr, popupSize)
        assertEquals(24, pos.x)

        val hugePopup = IntSize(width = 2000, height = 3000)
        val clamped = provider.calculatePosition(leftAnchor, windowSize, LayoutDirection.Ltr, hugePopup)
        assertEquals(24, clamped.x)
        assertEquals(120, clamped.y)
    }
}
