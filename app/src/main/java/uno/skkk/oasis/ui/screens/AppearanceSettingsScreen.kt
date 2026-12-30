package uno.skkk.oasis.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsDropdownItem
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsSegmentedGroup
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsToggleItem
import io.github.xiaotong6666.uihelper.adaptive.SettingsSection
import io.github.xiaotong6666.uihelper.mode.UiMode
import uno.skkk.oasis.ui.theme.OasisAppearance
import uno.skkk.oasis.ui.theme.OasisMiuixStyle
import uno.skkk.oasis.ui.theme.availableOasisStyles
import uno.skkk.oasis.ui.theme.oasisStyleLabel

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
) {
    val styles = remember { availableOasisStyles() }
    val styleLabels = remember(styles) { styles.map { it.oasisStyleLabel } }
    val selectedStyleIndex = styles.indexOf(appearance.style).coerceAtLeast(0)

    ComplianceScreen(title = "外观与主题", onBack = onBack) {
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
                        items = listOf("OS4 · KernelSU", "OS3 · 经典"),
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

        SettingsSection(title = "外观") {
            val seedPresets = listOf(
                "蓝" to 0xFF3482FF,
                "绿" to 0xFF2E9E5B,
                "橙" to 0xFFF57C00,
                "紫" to 0xFF7C4DFF,
                "红" to 0xFFE5484D,
            )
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
                item(key = "dynamic_color") {
                    NativeSettingsToggleItem(
                        checked = appearance.dynamicColor,
                        title = "动态取色",
                        description = "",
                        icon = Icons.Rounded.ColorLens,
                        onCheckedChange = onDynamicColorChange,
                    )
                }
                item(
                    key = "seed_color",
                    visible = appearance.style == UiMode.Material && !appearance.dynamicColor,
                ) {
                    NativeSettingsDropdownItem(
                        title = "主题色",
                        description = "",
                        items = seedPresets.map { it.first },
                        selectedIndex = seedPresets.indexOfFirst { it.second == seedColor }.coerceAtLeast(0),
                        icon = Icons.Rounded.Palette,
                        onItemSelected = { index ->
                            seedPresets.getOrNull(index)?.let { onSeedColorChange(it.second) }
                        },
                    )
                }
            }
        }
    }
}
