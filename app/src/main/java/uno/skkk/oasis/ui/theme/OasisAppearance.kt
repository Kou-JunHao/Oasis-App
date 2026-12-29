package uno.skkk.oasis.ui.theme

import android.content.Context
import io.github.xiaotong6666.uihelper.mode.UiMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class OasisAppearance(
    val style: UiMode = UiMode.Miuix,
    /** 0=跟随系统，1=浅色，2=深色 */
    val darkMode: Int = 0,
    val dynamicColor: Boolean = true,
    val fluentCoolMica: Boolean = false,
    val miuixStyle: OasisMiuixStyle = OasisMiuixStyle.Os4,
    val seedColor: Long = 0xFF3482FF,
)

class OasisAppearanceStore(context: Context) {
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
        return OasisAppearance(
            style = style,
            darkMode = prefs.getInt("dark_mode", 0).coerceIn(0, 2),
            dynamicColor = prefs.getBoolean("dynamic_color", true),
            fluentCoolMica = prefs.getBoolean("fluent_cool_mica", false),
            miuixStyle = miuixStyle,
            seedColor = prefs.getLong("seed_color", 0xFF3482FF),
        )
    }

    fun setStyle(style: UiMode) {
        prefs.edit().putString("ui_style", style.value).apply()
        _state.value = _state.value.copy(style = style)
    }

    fun setDarkMode(mode: Int) {
        prefs.edit().putInt("dark_mode", mode.coerceIn(0, 2)).apply()
        _state.value = _state.value.copy(darkMode = mode.coerceIn(0, 2))
    }

    fun setDynamicColor(enabled: Boolean) {
        prefs.edit().putBoolean("dynamic_color", enabled).apply()
        _state.value = _state.value.copy(dynamicColor = enabled)
    }

    fun setFluentCoolMica(enabled: Boolean) {
        prefs.edit().putBoolean("fluent_cool_mica", enabled).apply()
        _state.value = _state.value.copy(fluentCoolMica = enabled)
    }

    fun setMiuixStyle(style: OasisMiuixStyle) {
        prefs.edit().putString("miuix_style", style.value).apply()
        _state.value = _state.value.copy(miuixStyle = style)
    }

    fun setSeedColor(color: Long) {
        prefs.edit().putLong("seed_color", color).apply()
        _state.value = _state.value.copy(seedColor = color)
    }
}
