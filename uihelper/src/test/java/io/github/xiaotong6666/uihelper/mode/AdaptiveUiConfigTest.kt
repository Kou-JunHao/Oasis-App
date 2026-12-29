package io.github.xiaotong6666.uihelper.mode

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.neoruaa.glasmio.core.GlassAppearance
import io.github.xiaotong6666.uihelper.adaptive.UiContentSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveUiConfigTest {
    @Test
    fun defaultsKeepNativeAppearanceAndExistingInteractions() {
        val glass = GlasmioConfig()
        assertEquals(GlassAppearance(), glass.appearance)
        assertEquals(Color.Unspecified, glass.switchOnTintColor)
        assertEquals(Color.Unspecified, glass.settingsIconTint)
        assertFalse(glass.monochromeSettingsIcons)
        assertTrue(glass.autoCompactNavigationBar)
        assertTrue(glass.sheetFitContent)
        val miuix = MiuixConfig()
        assertFalse(miuix.blurEnabled)
        assertFalse(miuix.floatingBottomBar)
        assertTrue(miuix.cardPressTransformEnabled)
        assertEquals(25f, miuix.blurRadius, 0f)
        assertEquals(0.87f, miuix.blurSurfaceAlpha, 0f)
        assertTrue(InteractionConfig().hapticFeedbackEnabled)
        assertTrue(InteractionConfig().overscrollEnabled)
    }

    @Test
    fun spacingDefaultsMatchLegacyTokens() {
        assertEquals(UiContentSpacing.PageTop, ContentSpacingConfig().pageTop)
        assertEquals(UiContentSpacing.DetailItemGap, ContentSpacingConfig().detailItemGap)
        assertEquals(24.dp, ContentSpacingConfig(pageTop = 24.dp).pageTop)
    }
}
