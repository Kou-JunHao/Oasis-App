package uno.skkk.oasis.widget

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import uno.skkk.oasis.R
import java.util.Locale

enum class OasisWidgetStyle(val storageValue: String) {
    MATERIAL("material"),
    MIUIX("miuix"),
    FLUENT("fluent"),
    GLASMIO("glasmio"),
}

data class OasisWidgetTheme(
    val style: OasisWidgetStyle,
    val dark: Boolean,
    val layoutRes: Int,
    val compactLayoutRes: Int,
    val backgroundRes: Int,
    val buttonRes: Int,
    val stopButtonRes: Int,
    val textColor: Int,
    val secondaryColor: Int,
    val accentColor: Int,
    val buttonTextColor: Int,
    val stopButtonTextColor: Int,
)

/** 小部件样式解析：读取 App 的 UI 风格与深色模式设置，并映射到对应资源。 */
object OasisWidgetThemeResolver {
    fun resolveStyle(uiStyle: String?, sdk: Int = Build.VERSION.SDK_INT): OasisWidgetStyle {
        val normalized = uiStyle?.trim()?.lowercase(Locale.ROOT)
        return when (normalized) {
            "material" -> OasisWidgetStyle.MATERIAL
            "fluent" -> OasisWidgetStyle.FLUENT
            "glasmio" -> if (sdk >= Build.VERSION_CODES.S) OasisWidgetStyle.GLASMIO else OasisWidgetStyle.MATERIAL
            "miuix" -> OasisWidgetStyle.MIUIX
            else -> OasisWidgetStyle.MIUIX
        }
    }

    fun resolveDarkMode(darkMode: Int, systemNight: Boolean): Boolean = when (darkMode) {
        1 -> false
        2 -> true
        else -> systemNight
    }

    fun formatLiters(liters: Double?): String {
        if (liters == null || !liters.isFinite() || liters < 0.0) return "--"
        return if (liters >= 1.0) {
            String.format(Locale.CHINA, "%.2f L", liters)
        } else {
            String.format(Locale.CHINA, "%.0f ml", liters * 1000.0)
        }
    }

    fun theme(context: Context): OasisWidgetTheme {
        val prefs = context.getSharedPreferences("oasis_ui_prefs", Context.MODE_PRIVATE)
        val style = resolveStyle(prefs.getString("ui_style", null))
        val systemNight = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val dark = resolveDarkMode(prefs.getInt("dark_mode", 0), systemNight)
        return themeFor(style, dark)
    }

    fun themeFor(style: OasisWidgetStyle, dark: Boolean): OasisWidgetTheme {
        val compact = R.layout.widget_water_compact
        return when (style) {
            OasisWidgetStyle.MATERIAL -> OasisWidgetTheme(
                style = style,
                dark = dark,
                layoutRes = R.layout.widget_water,
                compactLayoutRes = compact,
                backgroundRes = if (dark) R.drawable.widget_bg_material_dark else R.drawable.widget_bg_material_light,
                buttonRes = if (dark) R.drawable.widget_btn_material_dark else R.drawable.widget_btn_material_light,
                stopButtonRes = if (dark) R.drawable.widget_btn_stop_dark else R.drawable.widget_btn_stop_light,
                textColor = if (dark) 0xFFE6E8EE.toInt() else 0xFF1A1C1E.toInt(),
                secondaryColor = if (dark) 0xFFB8BDC8.toInt() else 0xFF5A5E66.toInt(),
                accentColor = if (dark) 0xFFA8C7FA.toInt() else 0xFF3482FF.toInt(),
                buttonTextColor = if (dark) 0xFF002B5C.toInt() else 0xFFFFFFFF.toInt(),
                stopButtonTextColor = if (dark) 0xFF2B0000.toInt() else 0xFFFFFFFF.toInt(),
            )
            OasisWidgetStyle.MIUIX -> OasisWidgetTheme(
                style = style,
                dark = dark,
                layoutRes = R.layout.widget_water_miuix,
                compactLayoutRes = compact,
                backgroundRes = if (dark) R.drawable.widget_bg_miuix_dark else R.drawable.widget_bg_miuix_light,
                buttonRes = if (dark) R.drawable.widget_btn_miuix_dark else R.drawable.widget_btn_miuix_light,
                stopButtonRes = if (dark) R.drawable.widget_btn_stop_dark else R.drawable.widget_btn_stop_light,
                textColor = if (dark) 0xFFF2F2F2.toInt() else 0xFF1C1C1C.toInt(),
                secondaryColor = if (dark) 0xFFA8A8A8.toInt() else 0xFF7A7A7A.toInt(),
                accentColor = if (dark) 0xFF5B9BFF.toInt() else 0xFF3482FF.toInt(),
                buttonTextColor = 0xFFFFFFFF.toInt(),
                stopButtonTextColor = if (dark) 0xFF2B0000.toInt() else 0xFFFFFFFF.toInt(),
            )
            OasisWidgetStyle.FLUENT -> OasisWidgetTheme(
                style = style,
                dark = dark,
                layoutRes = R.layout.widget_water_fluent,
                compactLayoutRes = compact,
                backgroundRes = if (dark) R.drawable.widget_bg_fluent_dark else R.drawable.widget_bg_fluent_light,
                buttonRes = if (dark) R.drawable.widget_btn_fluent_dark else R.drawable.widget_btn_fluent_light,
                stopButtonRes = if (dark) R.drawable.widget_btn_stop_dark else R.drawable.widget_btn_stop_light,
                textColor = if (dark) 0xFFFFFFFF.toInt() else 0xFF1B1B1B.toInt(),
                secondaryColor = if (dark) 0xFFB8B8B8.toInt() else 0xFF5D6470.toInt(),
                accentColor = if (dark) 0xFF60CDFF.toInt() else 0xFF0067C0.toInt(),
                buttonTextColor = if (dark) 0xFF001B2E.toInt() else 0xFFFFFFFF.toInt(),
                stopButtonTextColor = if (dark) 0xFF2B0000.toInt() else 0xFFFFFFFF.toInt(),
            )
            OasisWidgetStyle.GLASMIO -> OasisWidgetTheme(
                style = style,
                dark = dark,
                layoutRes = R.layout.widget_water_glasmio,
                compactLayoutRes = compact,
                backgroundRes = if (dark) R.drawable.widget_bg_glasmio_dark else R.drawable.widget_bg_glasmio_light,
                buttonRes = if (dark) R.drawable.widget_btn_glasmio_dark else R.drawable.widget_btn_glasmio_light,
                stopButtonRes = if (dark) R.drawable.widget_btn_stop_dark else R.drawable.widget_btn_stop_light,
                textColor = if (dark) 0xFFFFFFFF.toInt() else 0xFF0E2A47.toInt(),
                secondaryColor = if (dark) 0xFFB8D4EA.toInt() else 0xFF3C6488.toInt(),
                accentColor = if (dark) 0xFF6CC7FF.toInt() else 0xFF1F7AE0.toInt(),
                buttonTextColor = 0xFFFFFFFF.toInt(),
                stopButtonTextColor = if (dark) 0xFF2B0000.toInt() else 0xFFFFFFFF.toInt(),
            )
        }
    }
}
