package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsItem
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsNavigationItem
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsSegmentedGroup
import io.github.xiaotong6666.uihelper.adaptive.SettingsSection
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import io.github.xiaotong6666.uihelper.mode.LocalUiMode
import io.github.xiaotong6666.uihelper.mode.UiMode
import uno.skkk.oasis.BuildConfig

@Composable
fun SupportScreen(
    onBack: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAgreement: () -> Unit,
) {
    ComplianceScreen(
        title = "支持",
        onBack = onBack,
        horizontalPadding = if (LocalUiMode.current == UiMode.Glasmio) 16.dp else 0.dp,
    ) {
        SettingsSection(title = "支持与帮助") {
            NativeSettingsSegmentedGroup {
                item(key = "help") {
                    NativeSettingsNavigationItem(
                        title = "帮助与在线客服",
                        description = "帮助与在线客服",
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        onClick = onOpenHelp,
                    )
                }
            }
        }

        SettingsSection(title = "协议与合规") {
            NativeSettingsSegmentedGroup {
                item(key = "privacy") {
                    NativeSettingsNavigationItem(
                        title = "隐私协议",
                        icon = Icons.Rounded.PrivacyTip,
                        onClick = onOpenPrivacy,
                    )
                }
                item(key = "agreement") {
                    NativeSettingsNavigationItem(
                        title = "用户协议",
                        icon = Icons.Rounded.Gavel,
                        onClick = onOpenAgreement,
                    )
                }
            }
        }
    }
}

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onOpenLicenses: () -> Unit,
    onOpenDisclaimer: () -> Unit,
) {
    ComplianceScreen(
        title = "关于",
        onBack = onBack,
        horizontalPadding = if (LocalUiMode.current == UiMode.Glasmio) 16.dp else 0.dp,
    ) {
        SettingsSection(title = "关于") {
            NativeSettingsSegmentedGroup {
                item(key = "app") {
                    NativeSettingsItem(
                        headline = "Oasis App",
                        supportingContent = {
                            AdaptiveText(
                                text = "生活用水管理应用",
                                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                                color = adaptiveSecondaryTextColor(),
                            )
                        },
                    )
                }
                item(key = "version") {
                    AboutInfoItem(
                        icon = Icons.Rounded.Info,
                        label = "版本号",
                        value = BuildConfig.VERSION_NAME,
                    )
                }
                item(key = "build") {
                    AboutInfoItem(
                        icon = Icons.Rounded.Numbers,
                        label = "构建号",
                        value = BuildConfig.BUILD_TIMESTAMP,
                    )
                }
                item(key = "build_time") {
                    AboutInfoItem(
                        icon = Icons.Rounded.Schedule,
                        label = "构建时间",
                        value = BuildConfig.BUILD_TIME_TEXT,
                    )
                }
                item(key = "framework") {
                    AboutInfoItem(
                        icon = Icons.Rounded.Code,
                        label = "框架",
                        value = "Kotlin · Compose",
                    )
                }
                item(key = "author") {
                    AboutInfoItem(
                        icon = Icons.Rounded.Person,
                        label = "作者",
                        value = "Kou-JunHao",
                    )
                }
                item(key = "libraries") {
                    NativeSettingsItem(
                        headline = "UI 库",
                        leadingContent = {
                            AdaptiveIcon(
                                imageVector = Icons.Rounded.Widgets,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = adaptiveSecondaryTextColor(),
                            )
                        },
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

        SettingsSection(title = "协议与合规") {
            NativeSettingsSegmentedGroup {
                item(key = "licenses") {
                    NativeSettingsNavigationItem(
                        title = "开源许可",
                        icon = Icons.Rounded.Description,
                        onClick = onOpenLicenses,
                    )
                }
                item(key = "disclaimer") {
                    NativeSettingsNavigationItem(
                        title = "免责声明",
                        icon = Icons.Rounded.WarningAmber,
                        onClick = onOpenDisclaimer,
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutInfoItem(
    icon: ImageVector,
    label: String,
    value: String,
) {
    NativeSettingsItem(
        headline = label,
        leadingContent = {
            AdaptiveIcon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = adaptiveSecondaryTextColor(),
            )
        },
        trailingContent = {
            AdaptiveText(
                text = value,
                style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                color = adaptiveSecondaryTextColor(),
            )
        },
    )
}
