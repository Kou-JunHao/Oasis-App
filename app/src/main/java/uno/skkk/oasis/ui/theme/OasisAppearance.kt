package uno.skkk.oasis.ui.theme

import android.content.Context
import io.github.xiaotong6666.uihelper.mode.UiMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import uno.skkk.oasis.widget.OasisWidgetProvider

data class OasisAppearance(
    val style: UiMode = UiMode.Miuix,
    /** 0=跟随系统，1=浅色，2=深色 */
    val darkMode: Int = 0,
    val dynamicColor: Boolean = true,
    val fluentCoolMica: Boolean = false,
    val miuixStyle: OasisMiuixStyle = OasisMiuixStyle.Os4,
    val seedColor: Long = 0xFF3482FF,
    val paletteStyle: String = "TonalSpot",
    val colorSpec: String = "SPEC_2025",
    val predictiveBack: Boolean = true,
)

/** Material Color Utilities 调色方案（与 KernelSU / material-kolor 的命名一致）。 */
val OasisPaletteStyles: List<String> = listOf(
    "TonalSpot",
    "Neutral",
    "Vibrant",
    "Expressive",
    "Rainbow",
    "FruitSalad",
    "Monochrome",
    "Fidelity",
    "Content",
)

val OasisPaletteStyleLabels: List<String> = listOf(
    "色调强调",
    "中性",
    "鲜艳",
    "表现力",
    "彩虹",
    "水果沙拉",
    "单色",
    "高保真",
    "内容色",
)

/** 色彩规范可选值。 */
fun oasisColorSpecChoices(paletteStyle: String): List<String> {
    val style = paletteStyle.takeIf { it in OasisPaletteStyles } ?: "TonalSpot"
    return if (style in setOf("TonalSpot", "Neutral", "Vibrant", "Expressive")) {
        listOf("SPEC_2021", "SPEC_2025")
    } else {
        listOf("SPEC_2021")
    }
}

/** 旧版本保存的色彩规范在切换调色方案后自动回退到可用规范。 */
fun effectiveOasisColorSpec(paletteStyle: String, colorSpec: String): String {
    val style = paletteStyle.takeIf { it in OasisPaletteStyles } ?: "TonalSpot"
    val requested = if (colorSpec == "SPEC_2021") "SPEC_2021" else "SPEC_2025"
    return if (
        requested == "SPEC_2025" &&
        style !in setOf("TonalSpot", "Neutral", "Vibrant", "Expressive")
    ) {
        "SPEC_2021"
    } else {
        requested
    }
}

class OasisAppearanceStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = context.getSharedPreferences("oasis_ui_prefs", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<OasisAppearance> = _state.asStateFlow()

    private fun load(): OasisAppearance {
        val storedStyle = prefs.getString("ui_style", null)
        val style = if (storedStyle == null) {
            UiMode.Miuix
        } else {
            resolveOasisStyle(storedStyle)
        }
        val miuixStyle = if (prefs.getString("miuix_style", "os4") == "os3") {
            OasisMiuixStyle.Os3
        } else {
            OasisMiuixStyle.Os4
        }
        val paletteStyle = prefs.getString("palette_style", "TonalSpot")
            ?.takeIf { it in OasisPaletteStyles } ?: "TonalSpot"
        val colorSpec = effectiveOasisColorSpec(
            paletteStyle,
            prefs.getString("color_spec", "SPEC_2025") ?: "SPEC_2025",
        )
        return OasisAppearance(
            style = style,
            darkMode = prefs.getInt("dark_mode", 0).coerceIn(0, 2),
            dynamicColor = prefs.getBoolean("dynamic_color", true),
            fluentCoolMica = prefs.getBoolean("fluent_cool_mica", false),
            miuixStyle = miuixStyle,
            seedColor = prefs.getLong("seed_color", 0xFF3482FF),
            paletteStyle = paletteStyle,
            colorSpec = colorSpec,
            predictiveBack = prefs.getBoolean("predictive_back", true),
        )
    }

    fun setStyle(style: UiMode) {
        prefs.edit().putString("ui_style", style.value).apply()
        _state.value = _state.value.copy(style = style)
        refreshWidgets()
    }

    fun setDarkMode(mode: Int) {
        prefs.edit().putInt("dark_mode", mode.coerceIn(0, 2)).apply()
        _state.value = _state.value.copy(darkMode = mode.coerceIn(0, 2))
        refreshWidgets()
    }

    fun setDynamicColor(enabled: Boolean) {
        prefs.edit().putBoolean("dynamic_color", enabled).apply()
        _state.value = _state.value.copy(dynamicColor = enabled)
        refreshWidgets()
    }

    fun setFluentCoolMica(enabled: Boolean) {
        prefs.edit().putBoolean("fluent_cool_mica", enabled).apply()
        _state.value = _state.value.copy(fluentCoolMica = enabled)
        refreshWidgets()
    }

    fun setMiuixStyle(style: OasisMiuixStyle) {
        prefs.edit().putString("miuix_style", style.value).apply()
        _state.value = _state.value.copy(miuixStyle = style)
        refreshWidgets()
    }

    fun setSeedColor(color: Long) {
        prefs.edit().putLong("seed_color", color).apply()
        _state.value = _state.value.copy(seedColor = color)
        refreshWidgets()
    }

    fun setPaletteStyle(style: String) {
        val resolved = style.takeIf { it in OasisPaletteStyles } ?: "TonalSpot"
        val nextSpec = effectiveOasisColorSpec(resolved, _state.value.colorSpec)
        prefs.edit()
            .putString("palette_style", resolved)
            .putString("color_spec", nextSpec)
            .apply()
        _state.value = _state.value.copy(paletteStyle = resolved, colorSpec = nextSpec)
        refreshWidgets()
    }

    fun setColorSpec(spec: String) {
        val resolved = effectiveOasisColorSpec(_state.value.paletteStyle, spec)
        prefs.edit().putString("color_spec", resolved).apply()
        _state.value = _state.value.copy(colorSpec = resolved)
        refreshWidgets()
    }

    fun setPredictiveBack(enabled: Boolean) {
        prefs.edit().putBoolean("predictive_back", enabled).apply()
        _state.value = _state.value.copy(predictiveBack = enabled)
    }

    private fun refreshWidgets() {
        runCatching { OasisWidgetProvider.refreshAll(appContext) }
    }
}
