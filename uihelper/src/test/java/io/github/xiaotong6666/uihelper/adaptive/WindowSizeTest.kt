package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.mode.ResponsiveConfig
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WindowSizeTest {
    @Test
    fun phonePortraitKeepsBottomNavigation() {
        assertFalse(shouldUseNavigationRail(widthDp = 599f, heightDp = 900f))
        assertFalse(shouldUseNavigationRail(widthDp = 600f, heightDp = 1000f))
    }

    @Test
    fun landscapeAndLargeWindowsKeepExistingNavigationRailThresholds() {
        assertTrue(shouldUseNavigationRail(widthDp = 600f, heightDp = 719f))
        assertFalse(shouldUseNavigationRail(widthDp = 600f, heightDp = 720f))
        assertTrue(shouldUseNavigationRail(widthDp = 840f, heightDp = 1400f))
    }

    @Test
    fun consumerCanOverrideNavigationThresholds() {
        val config = ResponsiveConfig(
            navigationRailWidth = 1000.dp,
            landscapeNavigationRailWidth = 700.dp,
            landscapeAspectRatio = 1f,
        )
        assertFalse(shouldUseNavigationRail(840f, 1400f, config))
        assertTrue(shouldUseNavigationRail(1000f, 1400f, config))
        assertTrue(shouldUseNavigationRail(700f, 699f, config))
        assertFalse(shouldUseNavigationRail(700f, 700f, config))
    }
}
