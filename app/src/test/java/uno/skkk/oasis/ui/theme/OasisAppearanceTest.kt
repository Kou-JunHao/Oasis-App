package uno.skkk.oasis.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OasisAppearanceTest {
    @Test
    fun paletteStylesAndLabelsStayAligned() {
        assertEquals(OasisPaletteStyles.size, OasisPaletteStyleLabels.size)
        assertTrue("Cmf" !in OasisPaletteStyles)
        assertTrue(OasisPaletteStyleLabels.none { it.contains("KernelSU") })
    }

    @Test
    fun colorSpecFallsBackForNon2025Styles() {
        assertEquals(listOf("SPEC_2021", "SPEC_2025"), oasisColorSpecChoices("Vibrant"))
        assertEquals(listOf("SPEC_2021"), oasisColorSpecChoices("Rainbow"))
        assertEquals("SPEC_2021", effectiveOasisColorSpec("Rainbow", "SPEC_2025"))
        assertEquals("SPEC_2025", effectiveOasisColorSpec("Vibrant", "SPEC_2025"))
        assertEquals("SPEC_2021", effectiveOasisColorSpec("Expressive", "SPEC_2021"))
        assertEquals("SPEC_2025", effectiveOasisColorSpec("Unknown", "bogus"))
    }
}
