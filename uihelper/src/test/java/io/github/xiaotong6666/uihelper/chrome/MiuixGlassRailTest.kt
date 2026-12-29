package io.github.xiaotong6666.uihelper.chrome

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import top.yukonga.miuix.kmp.glass.GlassNavigationRailDefaults

class MiuixGlassRailTest {
    @Test
    fun demoDefaultShowsTheCapsuleUntilTheLargeLayout() {
        assertFalse(shouldDefaultToExpandedMiuixGlassRail(600f))
        assertFalse(shouldDefaultToExpandedMiuixGlassRail(840f))
        assertFalse(shouldDefaultToExpandedMiuixGlassRail(1199f))
        assertTrue(shouldDefaultToExpandedMiuixGlassRail(1200f))
    }

    @Test
    fun nativeRailOnlyAddsAnimatedPaddingToTheLogicalStart() {
        var progress = 0f
        val base = PaddingValues(start = 12.dp, top = 40.dp, end = 18.dp, bottom = 28.dp)
        val padding = MiuixGlassRailPaddingValues(base) { progress }
        val fullInset = GlassNavigationRailDefaults.Margin + GlassNavigationRailDefaults.ExpandedWidth

        assertEquals(12.dp, padding.calculateLeftPadding(LayoutDirection.Ltr))
        assertEquals(12.dp, padding.calculateRightPadding(LayoutDirection.Rtl))
        progress = 0.5f
        assertEquals(12.dp + fullInset * 0.5f, padding.calculateLeftPadding(LayoutDirection.Ltr))
        assertEquals(12.dp + fullInset * 0.5f, padding.calculateRightPadding(LayoutDirection.Rtl))
        assertEquals(18.dp, padding.calculateRightPadding(LayoutDirection.Ltr))
        assertEquals(18.dp, padding.calculateLeftPadding(LayoutDirection.Rtl))
        assertEquals(40.dp, padding.calculateTopPadding())
        assertEquals(28.dp, padding.calculateBottomPadding())
    }
}
