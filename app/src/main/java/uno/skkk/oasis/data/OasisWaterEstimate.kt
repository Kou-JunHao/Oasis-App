package uno.skkk.oasis.data

import java.math.BigDecimal
import java.util.Locale
import kotlin.math.abs

/** 用水估算设置：基准金额（元）≈ 基准水量（毫升），默认 0.16 元 ≈ 500 ml。 */
data class OasisWaterEstimate(
    val visible: Boolean = true,
    val amountYuan: Double = DEFAULT_AMOUNT_YUAN,
    val volumeMl: Double = DEFAULT_VOLUME_ML,
) {
    val isValid: Boolean
        get() = amountYuan.isFinite() && amountYuan > 0.0 &&
            volumeMl.isFinite() && volumeMl > 0.0

    fun millilitresPerYuan(): Double {
        val ratio = if (isValid) volumeMl / amountYuan else DEFAULT_VOLUME_ML / DEFAULT_AMOUNT_YUAN
        return ratio.takeIf { it.isFinite() && it > 0.0 }
            ?: (DEFAULT_VOLUME_ML / DEFAULT_AMOUNT_YUAN)
    }

    fun waterMlForYuan(yuan: Double): Double {
        val safeYuan = if (yuan.isFinite()) abs(yuan) else 0.0
        return safeYuan * millilitresPerYuan()
    }

    fun waterTextForYuan(yuan: Double): String = formatWater(waterMlForYuan(yuan))

    companion object {
        const val DEFAULT_AMOUNT_YUAN = 0.16
        const val DEFAULT_VOLUME_ML = 500.0

        val defaults = OasisWaterEstimate()

        fun formatWater(ml: Double): String = if (ml >= 1000.0) {
            String.format(Locale.US, "%.2f L", ml / 1000.0)
        } else {
            String.format(Locale.US, "%.0f ml", ml)
        }

        /** 用于设置摘要/输入框的简洁数字格式：0.16、500、1.5。 */
        fun formatNumber(value: Double): String {
            if (!value.isFinite()) return "0"
            val normalized = if (value == 0.0) 0.0 else value
            return BigDecimal.valueOf(normalized).stripTrailingZeros().toPlainString()
        }
    }
}
