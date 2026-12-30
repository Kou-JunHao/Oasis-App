package uno.skkk.oasis.ui.screens

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsDropdownItem
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsSegmentedGroup
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsToggleItem
import io.github.xiaotong6666.uihelper.adaptive.SettingsSection
import io.github.xiaotong6666.uihelper.mode.UiMode
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import uno.skkk.oasis.ui.theme.OasisAppearance
import uno.skkk.oasis.ui.theme.OasisMiuixStyle
import uno.skkk.oasis.ui.theme.OasisPaletteStyleLabels
import uno.skkk.oasis.ui.theme.OasisPaletteStyles
import uno.skkk.oasis.ui.theme.availableOasisStyles
import uno.skkk.oasis.ui.theme.effectiveOasisColorSpec
import uno.skkk.oasis.ui.theme.oasisColorSpecChoices
import uno.skkk.oasis.ui.theme.oasisStyleLabel

private val OasisColorSpecLabels: Map<String, String> = mapOf(
    "SPEC_2021" to "Material 2021",
    "SPEC_2025" to "Material 2025",
)

@Composable
fun AppearanceSettingsScreen(
    appearance: OasisAppearance,
    onBack: () -> Unit,
    onStyleChange: (UiMode) -> Unit,
    onDarkModeChange: (Int) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onFluentCoolMicaChange: (Boolean) -> Unit,
    onMiuixStyleChange: (OasisMiuixStyle) -> Unit,
    seedColor: Long,
    onSeedColorChange: (Long) -> Unit,
    onPaletteStyleChange: (String) -> Unit,
    onColorSpecChange: (String) -> Unit,
    onPredictiveBackChange: (Boolean) -> Unit,
) {
    val styles = remember { availableOasisStyles() }
    val styleLabels = remember(styles) { styles.map { it.oasisStyleLabel } }
    val selectedStyleIndex = styles.indexOf(appearance.style).coerceAtLeast(0)
    val paletteSelectedIndex = OasisPaletteStyles.indexOf(appearance.paletteStyle).coerceAtLeast(0)
    val specChoices = oasisColorSpecChoices(appearance.paletteStyle)
    val effectiveSpec = effectiveOasisColorSpec(appearance.paletteStyle, appearance.colorSpec)
    val specSelectedIndex = specChoices.indexOf(effectiveSpec).coerceAtLeast(0)

    ComplianceScreen(
        title = "外观与主题",
        onBack = onBack,
        horizontalPadding = if (LocalUiMode.current == UiMode.Glasmio) 16.dp else 0.dp,
    ) {
        if (appearance.style == UiMode.Material) {
            val systemDark = isSystemInDarkTheme()
            val isDark = when (appearance.darkMode) {
                1 -> false
                2 -> true
                else -> systemDark
            }
            MaterialThemePreviewCard()
            MaterialThemeSwatchRow(
                dynamicColor = appearance.dynamicColor,
                seedColor = seedColor,
                darkTheme = isDark,
                paletteStyle = appearance.paletteStyle,
                colorSpec = appearance.colorSpec,
                onSelectDynamic = { onDynamicColorChange(true) },
                onSelectSeed = { seed ->
                    onDynamicColorChange(false)
                    onSeedColorChange(seed)
                },
            )

            SettingsSection(title = "主题模式") {
                MaterialThemeModeToggleRow(
                    selectedMode = appearance.darkMode.coerceIn(0, 2),
                    onModeChange = onDarkModeChange,
                )
            }

            SettingsSection(title = "调色与色彩规范") {
                NativeSettingsSegmentedGroup {
                    item(key = "palette_style") {
                        NativeSettingsDropdownItem(
                            title = "调色方案",
                            description = "",
                            items = OasisPaletteStyleLabels,
                            selectedIndex = paletteSelectedIndex,
                            icon = Icons.Rounded.Style,
                            onItemSelected = { index ->
                                OasisPaletteStyles.getOrNull(index)?.let(onPaletteStyleChange)
                            },
                        )
                    }
                    item(key = "color_spec") {
                        NativeSettingsDropdownItem(
                            title = "色彩规范",
                            description = "",
                            items = specChoices.map { OasisColorSpecLabels[it] ?: it },
                            selectedIndex = specSelectedIndex,
                            icon = Icons.Rounded.Tune,
                            onItemSelected = { index ->
                                specChoices.getOrNull(index)?.let(onColorSpecChange)
                            },
                        )
                    }
                }
            }

            SettingsSection(title = "界面风格") {
                NativeSettingsSegmentedGroup {
                    item(key = "style") {
                        NativeSettingsDropdownItem(
                            title = "UI 风格",
                            description = "",
                            items = styleLabels,
                            selectedIndex = selectedStyleIndex,
                            icon = Icons.Rounded.Palette,
                            onItemSelected = { index -> styles.getOrNull(index)?.let(onStyleChange) },
                        )
                    }
                }
            }
        } else {
            SettingsSection(title = "界面风格") {
                NativeSettingsSegmentedGroup {
                    item(key = "style") {
                        NativeSettingsDropdownItem(
                            title = "UI 风格",
                            description = "",
                            items = styleLabels,
                            selectedIndex = selectedStyleIndex,
                            icon = Icons.Rounded.Palette,
                            onItemSelected = { index -> styles.getOrNull(index)?.let(onStyleChange) },
                        )
                    }
                    item(key = "miuix_style", visible = appearance.style == UiMode.Miuix) {
                        NativeSettingsDropdownItem(
                            title = "MIUIX 风格",
                            description = "",
                            items = listOf("OS4", "OS3"),
                            selectedIndex = if (appearance.miuixStyle == OasisMiuixStyle.Os3) 1 else 0,
                            icon = Icons.Rounded.AutoAwesome,
                            onItemSelected = { index ->
                                onMiuixStyleChange(if (index == 1) OasisMiuixStyle.Os3 else OasisMiuixStyle.Os4)
                            },
                        )
                    }
                    item(key = "fluent_mica", visible = appearance.style == UiMode.Fluent) {
                        NativeSettingsToggleItem(
                            checked = appearance.fluentCoolMica,
                            title = "冷雾质感",
                            description = "",
                            icon = Icons.Rounded.BlurOn,
                            onCheckedChange = onFluentCoolMicaChange,
                        )
                    }
                }
            }

            SettingsSection(title = "主题") {
                NativeSettingsSegmentedGroup {
                    item(key = "theme_mode") {
                        NativeSettingsDropdownItem(
                            title = "主题模式",
                            description = "",
                            items = listOf("跟随系统", "浅色", "深色"),
                            selectedIndex = appearance.darkMode.coerceIn(0, 2),
                            icon = Icons.Rounded.DarkMode,
                            onItemSelected = onDarkModeChange,
                        )
                    }
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            SettingsSection(title = "导航与手势") {
                NativeSettingsSegmentedGroup {
                    item(key = "predictive_back") {
                        NativeSettingsToggleItem(
                            checked = appearance.predictiveBack,
                            title = "预测性返回手势",
                            description = "启用系统预测性返回（Android 14+），切换后重建界面",
                            icon = Icons.AutoMirrored.Rounded.MenuOpen,
                            onCheckedChange = onPredictiveBackChange,
                        )
                    }
                }
            }
        }
    }
}
