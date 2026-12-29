package uno.skkk.oasis.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OasisWaterEstimateTest {
    @Test
    fun defaultsEstimate500MlFor016Yuan() {
        val estimate = OasisWaterEstimate.defaults
        assertTrue(estimate.visible)
        assertTrue(estimate.isValid)
        assertEquals(3125.0, estimate.millilitresPerYuan(), 0.0001)
        assertEquals(500.0, estimate.waterMlForYuan(0.16), 0.001)
        assertEquals("500 ml", estimate.waterTextForYuan(0.16))
        assertEquals("1.50 L", estimate.waterTextForYuan(0.48))
    }

    @Test
    fun customRatioScalesAndFormatsWater() {
        val estimate = OasisWaterEstimate(visible = false, amountYuan = 1.0, volumeMl = 1000.0)
        assertFalse(estimate.visible)
        assertTrue(estimate.isValid)
        assertEquals(1000.0, estimate.millilitresPerYuan(), 0.0001)
        assertEquals(2500.0, estimate.waterMlForYuan(2.5), 0.001)
        assertEquals("2.50 L", estimate.waterTextForYuan(2.5))
        assertEquals("0.16", OasisWaterEstimate.formatNumber(0.16))
        assertEquals("500", OasisWaterEstimate.formatNumber(500.0))
        assertEquals("1.5", OasisWaterEstimate.formatNumber(1.50))
    }

    @Test
    fun invalidEstimateFallsBackToDefaultRatio() {
        val invalid = OasisWaterEstimate(visible = false, amountYuan = 0.0, volumeMl = 500.0)
        assertFalse(invalid.isValid)
        assertEquals(3125.0, invalid.millilitresPerYuan(), 0.0001)
        assertEquals(500.0, invalid.waterMlForYuan(0.16), 0.001)

        val negativeVolume = OasisWaterEstimate(amountYuan = 0.16, volumeMl = -1.0)
        assertFalse(negativeVolume.isValid)
        assertEquals("500 ml", negativeVolume.waterTextForYuan(0.16))
        // 负积分消费按绝对值估算
        assertEquals(500.0, OasisWaterEstimate.defaults.waterMlForYuan(-0.16), 0.001)
    }
}
