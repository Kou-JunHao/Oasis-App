package io.github.xiaotong6666.uihelper.adaptive

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CardActionGroupTest {
    @Test
    fun shortLabelsKeepWeightedRow() {
        assertTrue(fitsCardActionRow(300.dp, listOf(100.dp, 160.dp), listOf(0.8f, 1.2f), 12.dp))
    }

    @Test
    fun eachLabelMustFitItsOwnWeightedSlot() {
        assertFalse(fitsCardActionRow(300.dp, listOf(130.dp, 140.dp), listOf(0.8f, 1.2f), 12.dp))
    }

    @Test
    fun narrowWidthAndLargerTextRequireStacking() {
        assertFalse(fitsCardActionRow(220.dp, listOf(100.dp, 160.dp), listOf(0.8f, 1.2f), 12.dp))
        assertFalse(fitsCardActionRow(300.dp, listOf(160.dp, 220.dp), listOf(0.8f, 1.2f), 12.dp))
    }

    @Test
    fun singleActionDoesNotReserveAnInterButtonGap() {
        assertTrue(fitsCardActionRow(100.dp, listOf(100.dp), listOf(1f), 12.dp))
    }
}
