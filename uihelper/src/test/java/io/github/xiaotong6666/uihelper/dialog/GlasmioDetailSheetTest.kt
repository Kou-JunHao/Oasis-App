/*
 * Copyright (C) 2026 XiaoTong6666
 * Licensed under the Apache License, Version 2.0
 */
package io.github.xiaotong6666.uihelper.dialog

import androidx.compose.ui.unit.Constraints
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlasmioDetailSheetTest {
    @Test
    fun shortContentCanWrapAndLongContentStaysBelowTheFullDetent() {
        for (height in listOf(360, 481, 820, 1440, 2401)) {
            val available = Constraints(minWidth = 300, maxWidth = 300, maxHeight = height)
            val list = available.fittedListConstraints()
            assertEquals(available.minWidth, list.minWidth)
            assertEquals(available.maxWidth, list.maxWidth)
            assertEquals(0, list.minHeight)
            assertTrue(list.maxHeight in (height * 8 / 10) until height)
        }
    }

    @Test
    fun fittingRespectsAnExistingMinimumAndLeavesUnboundedConstraintsAlone() {
        val tight = Constraints.fixed(width = 360, height = 420)
        assertEquals(tight, tight.fittedListConstraints())
        val unbounded = Constraints(maxWidth = 360)
        assertEquals(unbounded, unbounded.fittedListConstraints())
    }
}
