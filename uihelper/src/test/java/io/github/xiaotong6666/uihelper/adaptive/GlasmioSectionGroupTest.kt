/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */
package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.ui.graphics.luminance
import io.github.neoruaa.glasmio.core.defaultGlassColors
import io.github.neoruaa.glasmio.core.systemGray4
import io.github.neoruaa.glasmio.core.systemGray5
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GlasmioSectionGroupTest {
    @Test
    fun lightInsetChangesOnlyTheSeparatorAndDistinguishesItFromTheFill() {
        val colors = defaultGlassColors(isDark = false)
        val inset = colors.insetSectionColors()
        assertEquals(colors.copy(separator = colors.systemGray4), inset)
        assertTrue(inset.systemGray5.luminance() - inset.separator.luminance() > 0.1f)
    }

    @Test
    fun darkInsetKeepsTheOriginalPalette() {
        val colors = defaultGlassColors(isDark = true)
        assertSame(colors, colors.insetSectionColors())
    }
}
