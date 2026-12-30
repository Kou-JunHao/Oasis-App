package uno.skkk.oasis.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsItem
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsNavigationItem
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsSegmentedGroup
import io.github.xiaotong6666.uihelper.adaptive.SettingsSection
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode
import uno.skkk.oasis.BuildConfig

@Composable
fun SupportAboutScreen(
    onBack: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenSupportAuthor: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAgreement: () -> Unit,
    onOpenLicenses: () -> Unit,
    onOpenDisclaimer: () -> Unit,
) {
    ComplianceScreen(
        title = "支持与关于",
        onBack = onBack,
        horizontalPadding = if (LocalUiMode.current == UiMode.Glasmio) 16.dp else 0.dp,
    ) {
        SettingsSection(title = "支持与帮助") {
            NativeSettingsSegmentedGroup {
                item(key = "help") {
                    NativeSettingsNavigationItem(
                        title = "帮助与在线客服",
                        description = "帮助与在线客服",
                        icon = Icons.Rounded.HelpOutline,
                        onClick = onOpenHelp,
                    )
                }
                item(key = "support_author") {
                    NativeSettingsNavigationItem(
                        title = "支持作者",
                        description = "Buy Me a Coffee",
                        icon = Icons.Rounded.Favorite,
                        onClick = onOpenSupportAuthor,
                    )
                }
            }
        }

        SettingsSection(title = "协议与合规") {
            NativeSettingsSegmentedGroup {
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
    }
}
