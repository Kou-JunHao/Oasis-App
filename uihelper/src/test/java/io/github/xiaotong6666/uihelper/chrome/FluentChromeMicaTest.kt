package io.github.xiaotong6666.uihelper.chrome

import io.github.composefluent.darkColors
import io.github.composefluent.lightColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FluentChromeMicaTest {

    @Test
    fun lightModeProducesSubtleCoolBlueMicaGradient() {
        val light = lightColors()
        val stops = fluentMicaNavGradientStops(light, overlayAlpha = 0.92f)
        assertEquals(3, stops.size)
        stops.forEach { stop ->
            assertEquals(0.92f, stop.alpha, 1f / 255f)
            assertTrue("Expected cool blue dominance over red", stop.blue > stop.red)
            assertTrue("Expected light Mica surface brighter than mica.base", stop.blue > light.background.mica.base.blue)
        }
        assertTrue(
            "Gradient should fade smoothly from stronger tint to lighter mist",
            (stops[0].blue - stops[0].red) > (stops[1].blue - stops[1].red) &&
                (stops[1].blue - stops[1].red) > (stops[2].blue - stops[2].red),
        )
    }

    @Test
    fun darkModeProducesSubtleDarkCoolMicaGradient() {
        val dark = darkColors()
        val stops = fluentMicaNavGradientStops(dark, overlayAlpha = 1f)
        assertEquals(3, stops.size)
        stops.forEach { stop ->
            assertEquals(1f, stop.alpha, 0.001f)
            assertTrue("Expected cool blue dominance over red in dark mode", stop.blue > stop.red)
            assertTrue("Expected dark Mica surface anchored on mica.base", stop.red < dark.background.acrylic.default.red)
        }
        assertTrue(
            "Dark gradient should fade smoothly",
            (stops[0].blue - stops[0].red) > (stops[1].blue - stops[1].red) &&
                (stops[1].blue - stops[1].red) > (stops[2].blue - stops[2].red),
        )
    }
}
