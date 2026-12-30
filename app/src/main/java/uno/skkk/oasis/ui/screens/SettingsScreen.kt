package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveScrollColumn
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsDropdownItem
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsItem
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsNavigationItem
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsSegmentedGroup
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsToggleItem
import io.github.xiaotong6666.uihelper.adaptive.SettingsSection
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import io.github.xiaotong6666.uihelper.mode.UiMode
import uno.skkk.oasis.BuildConfig
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.data.OasisMirrorStore
import uno.skkk.oasis.data.OasisClientVersion
import uno.skkk.oasis.ui.theme.OasisAppearance
import uno.skkk.oasis.ui.theme.OasisMiuixStyle
import uno.skkk.oasis.ui.theme.availableOasisStyles
import uno.skkk.oasis.ui.theme.oasisStyleLabel

@Composable
fun SettingsScreen(
    state: OasisUiState,
    appearance: OasisAppearance,
    contentPadding: PaddingValues,
    pageModifier: Modifier,
    onStyleChange: (UiMode) -> Unit,
    onDarkModeChange: (Int) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onFluentCoolMicaChange: (Boolean) -> Unit,
    onMiuixStyleChange: (OasisMiuixStyle) -> Unit,
    onReloadSession: () -> Unit,
    onLogout: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAgreement: () -> Unit,
    onOpenLicenses: () -> Unit,
    onOpenDisclaimer: () -> Unit,
    onOpenHelp: () -> Unit,
    autoCheckUpdate: Boolean,
    updateChecking: Boolean,
    updateMessage: String?,
    onAutoCheckUpdateChange: (Boolean) -> Unit,
    onCheckUpdate: () -> Unit,
    onClearUpdateMessage: () -> Unit,
    seedColor: Long,
    onSeedColorChange: (Long) -> Unit,
) {
    val styles = remember { availableOasisStyles() }
    val styleLabels = remember(styles) { styles.map { it.oasisStyleLabel } }
    val selectedStyleIndex = styles.indexOf(appearance.style).coerceAtLeast(0)
    val user = state.user
    val context = LocalContext.current
    var selectedMirrorName by remember { mutableStateOf(OasisMirrorStore.selectedMirror(context).name) }
    var showMirrorDialog by remember { mutableStateOf(false) }
    var currentClientVersion by remember { mutableStateOf(OasisClientVersion.current()) }
    var showVersionDialog by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current

    AdaptiveScrollColumn(
        contentPadding = contentPadding,
        modifier = pageModifier.fillMaxSize(),
        horizontalPadding = 0.dp,
        verticalPadding = 12.dp,
        verticalSpacing = 18.dp,
    ) {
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

        SettingsSection(title = "更新") {
            NativeSettingsSegmentedGroup {
                item(key = "auto_update") {
                    NativeSettingsToggleItem(
                        checked = autoCheckUpdate,
                        title = "自动检查更新",
                        description = "",
                        icon = Icons.Rounded.Update,
                        onCheckedChange = onAutoCheckUpdateChange,
                    )
                }
                item(key = "github_mirror") {
                    NativeSettingsNavigationItem(
                        title = "GitHub 镜像源",
                        description = selectedMirrorName,
                        icon = Icons.Rounded.Cloud,
                        onClick = { showMirrorDialog = true },
                    )
                }
                item(key = "check_update") {
                    NativeSettingsNavigationItem(
                        title = if (updateChecking) "正在检查…" else "检查更新",
                        description = updateMessage.orEmpty(),
                        icon = Icons.Rounded.Update,
                        onClick = {
                            if (!updateChecking) {
                                onClearUpdateMessage()
                                onCheckUpdate()
                            }
                        },
                    )
                }
            }
        }

        SettingsSection(title = "账号") {
            NativeSettingsSegmentedGroup {
                item(key = "account") {
                    NativeSettingsItem(
                        headline = user?.name?.takeIf { it.isNotBlank() } ?: "Oasis",
                        supportingContent = {
                            AdaptiveText(
                                text = listOfNotNull(
                            user?.phone?.takeIf { it.isNotBlank() },
                            user?.id?.takeIf { it.isNotBlank() }?.let { "UID $it" },
                        ).joinToString(" · "),
                                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                                color = adaptiveSecondaryTextColor(),
                            )
                        },
                    )
                }
                item(key = "reload_session") {
                    NativeSettingsNavigationItem(
                        title = "重新读取登录态",
                        description = "",
                        icon = Icons.Rounded.Refresh,
                        onClick = onReloadSession,
                    )
                }
                item(key = "logout") {
                    NativeSettingsNavigationItem(
                        title = "退出登录",
                        description = "将清除本机登录态",
                        icon = Icons.Rounded.Logout,
                        onClick = onLogout,
                    )
                }
            }
        }

        SettingsSection(title = "支持") {
            NativeSettingsSegmentedGroup {
                item(key = "help") {
                    NativeSettingsNavigationItem(
                        title = "帮助",
                        description = "",
                        icon = Icons.Rounded.HelpOutline,
                        onClick = onOpenHelp,
                    )
                }
                item(key = "support_author") {
                    NativeSettingsNavigationItem(
                        title = "支持作者",
                        description = "Buy Me a Coffee",
                        icon = Icons.Rounded.Favorite,
                        onClick = {
                            runCatching { uriHandler.openUri("https://buymeacoffee.com/skkk") }
                        },
                    )
                }
                item(key = "privacy") {
                    NativeSettingsNavigationItem(
                        title = "隐私协议",
                        description = "",
                        icon = Icons.Rounded.Description,
                        onClick = onOpenPrivacy,
                    )
                }
                item(key = "agreement") {
                    NativeSettingsNavigationItem(
                        title = "用户协议",
                        description = "",
                        icon = Icons.Rounded.Description,
                        onClick = onOpenAgreement,
                    )
                }
                item(key = "licenses") {
                    NativeSettingsNavigationItem(
                        title = "开源许可",
                        description = "",
                        icon = Icons.Rounded.Info,
                        onClick = onOpenLicenses,
                    )
                }
                item(key = "disclaimer") {
                    NativeSettingsNavigationItem(
                        title = "免责声明",
                        description = "",
                        icon = Icons.Rounded.Info,
                        onClick = onOpenDisclaimer,
                    )
                }
            }
        }

        SettingsSection(title = "关于") {
            NativeSettingsSegmentedGroup {
                item(key = "version") {
                    NativeSettingsItem(
                        headline = "Oasis ${BuildConfig.VERSION_NAME}",
                        supportingContent = {
                            AdaptiveText(
                                text = "Build ${BuildConfig.VERSION_CODE}",
                                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                                color = adaptiveSecondaryTextColor(),
                            )
                        },
                    )
                }
                item(key = "libraries") {
                    NativeSettingsItem(
                        headline = "UI 库",
                        supportingContent = {
                            AdaptiveText(
                                text = "Material 3 · Miuix · Fluent · Glasmio",
                                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                                color = adaptiveSecondaryTextColor(),
                            )
                        },
                    )
                }
            }
        }

        SettingsSection(title = "客户端") {
            NativeSettingsSegmentedGroup {
                item(key = "spoof_version") {
                    NativeSettingsNavigationItem(
                        title = "伪装版本号",
                        description = if (currentClientVersion == OasisClientVersion.BASELINE) {
                            "默认 ${OasisClientVersion.BASELINE}"
                        } else {
                            "当前 $currentClientVersion"
                        },
                        icon = Icons.Rounded.Tag,
                        onClick = { showVersionDialog = true },
                    )
                }
            }
        }
    }

    if (showMirrorDialog) {
        GitHubMirrorDialog(
            onDismiss = {
                showMirrorDialog = false
                selectedMirrorName = OasisMirrorStore.selectedMirror(context).name
            },
        )
    }
    if (showVersionDialog) {
        ClientVersionDialog(
            currentVersion = currentClientVersion,
            onDismiss = { showVersionDialog = false },
            onSaved = { saved ->
                currentClientVersion = saved
                showVersionDialog = false
            },
        )
    }
}
