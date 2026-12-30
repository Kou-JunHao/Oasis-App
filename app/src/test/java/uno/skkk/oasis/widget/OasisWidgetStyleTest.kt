package uno.skkk.oasis.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OasisWidgetStyleTest {
    @Test
    fun resolvesWidgetStyleFromAppAppearance() {
        assertEquals(OasisWidgetStyle.MATERIAL, OasisWidgetThemeResolver.resolveStyle("material"))
        assertEquals(OasisWidgetStyle.MIUIX, OasisWidgetThemeResolver.resolveStyle("miuix"))
        assertEquals(OasisWidgetStyle.FLUENT, OasisWidgetThemeResolver.resolveStyle("fluent"))
        assertEquals(OasisWidgetStyle.GLASMIO, OasisWidgetThemeResolver.resolveStyle("glasmio", sdk = 31))
        assertEquals(OasisWidgetStyle.MATERIAL, OasisWidgetThemeResolver.resolveStyle("glasmio", sdk = 30))
        assertEquals(OasisWidgetStyle.MIUIX, OasisWidgetThemeResolver.resolveStyle(null))
        assertEquals(OasisWidgetStyle.MIUIX, OasisWidgetThemeResolver.resolveStyle("unknown"))
    }

    @Test
    fun resolvesDarkModePreference() {
        assertFalse(OasisWidgetThemeResolver.resolveDarkMode(1, systemNight = true))
        assertTrue(OasisWidgetThemeResolver.resolveDarkMode(2, systemNight = false))
        assertTrue(OasisWidgetThemeResolver.resolveDarkMode(0, systemNight = true))
        assertFalse(OasisWidgetThemeResolver.resolveDarkMode(0, systemNight = false))
    }

    @Test
    fun formatsWaterLitersForWidget() {
        assertEquals("--", OasisWidgetThemeResolver.formatLiters(null))
        assertEquals("--", OasisWidgetThemeResolver.formatLiters(-1.0))
        assertEquals("0 ml", OasisWidgetThemeResolver.formatLiters(0.0))
        assertEquals("500 ml", OasisWidgetThemeResolver.formatLiters(0.5))
        assertEquals("1.25 L", OasisWidgetThemeResolver.formatLiters(1.25))
    }
}
