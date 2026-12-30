package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Update
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveScrollColumn
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsNavigationItem
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsSegmentedGroup
import io.github.xiaotong6666.uihelper.adaptive.SettingsSection
import io.github.xiaotong6666.uihelper.mode.UiMode
import uno.skkk.oasis.BuildConfig
import uno.skkk.oasis.data.OasisClientVersion
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.ui.theme.OasisAppearance
import uno.skkk.oasis.ui.theme.oasisStyleLabel

@Composable
fun SettingsScreen(
    state: OasisUiState,
    appearance: OasisAppearance,
    contentPadding: PaddingValues,
    pageModifier: Modifier,
    mirrorName: String,
    onOpenAppearance: () -> Unit,
    onOpenUpdate: () -> Unit,
    onOpenClient: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenSupport: () -> Unit,
) {
    val user = state.user
    val modeLabel = when (appearance.darkMode) {
        1 -> "浅色"
        2 -> "深色"
        else -> "跟随系统"
    }
    val appearanceSummary = buildString {
        append(appearance.style.oasisStyleLabel)
        append(" · ")
        append(modeLabel)
        if (appearance.style == UiMode.Miuix) {
            append(" · ")
            append(if (appearance.miuixStyle.name == "Os3") "OS3" else "OS4")
        } else if (appearance.style == UiMode.Material) {
            append(if (appearance.dynamicColor) " · 动态取色" else " · 主题色")
        }
    }
    val clientStatus by OasisClientVersion.status.collectAsStateWithLifecycle()
    val clientSummary = "${clientStatus.version} · ${clientStatus.source.label}"
    val accountSummary = listOfNotNull(
        user?.name?.takeIf { it.isNotBlank() },
        user?.phone?.takeIf { it.isNotBlank() },
    ).joinToString(" · ").ifBlank { "未登录" }

    AdaptiveScrollColumn(
        contentPadding = contentPadding,
        modifier = pageModifier.fillMaxSize(),
        horizontalPadding = 0.dp,
        verticalPadding = 12.dp,
        verticalSpacing = 18.dp,
    ) {
        SettingsSection(title = "外观") {
            NativeSettingsSegmentedGroup {
                item(key = "appearance") {
                    NativeSettingsNavigationItem(
                        title = "界面与主题",
                        description = appearanceSummary,
                        icon = Icons.Rounded.Palette,
                        onClick = onOpenAppearance,
                    )
                }
            }
        }

        SettingsSection(title = "更新与客户端") {
            NativeSettingsSegmentedGroup {
                item(key = "update") {
                    NativeSettingsNavigationItem(
                        title = "更新与镜像",
                        description = "自动检查：${if (state.autoCheckUpdate) "开" else "关"} · 镜像：$mirrorName",
                        icon = Icons.Rounded.Update,
                        onClick = onOpenUpdate,
                    )
                }
                item(key = "client") {
                    NativeSettingsNavigationItem(
                        title = "伪装版本号",
                        description = clientSummary,
                        icon = Icons.Rounded.Tag,
                        onClick = onOpenClient,
                    )
                }
            }
        }

        SettingsSection(title = "账号") {
            NativeSettingsSegmentedGroup {
                item(key = "account") {
                    NativeSettingsNavigationItem(
                        title = "账号",
                        description = accountSummary,
                        icon = Icons.Rounded.Person,
                        onClick = onOpenAccount,
                    )
                }
            }
        }

        SettingsSection(title = "支持与关于") {
            NativeSettingsSegmentedGroup {
                item(key = "support") {
                    NativeSettingsNavigationItem(
                        title = "支持与关于",
                        description = "帮助 · 协议 · 开源许可 · 版本 ${BuildConfig.VERSION_NAME}",
                        icon = Icons.Rounded.Info,
                        onClick = onOpenSupport,
                    )
                }
            }
        }
    }
}
