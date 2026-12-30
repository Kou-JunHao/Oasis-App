package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SupportAgent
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
import io.github.xiaotong6666.uihelper.mode.LocalContentSpacingConfig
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
    onOpenAbout: () -> Unit,
    onOpenSupportAuthor: () -> Unit,
    onOpenFeedback: () -> Unit,
    onOpenEmail: () -> Unit,
    onOpenGitHub: () -> Unit,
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
    val spacing = LocalContentSpacingConfig.current
    val horizontalPadding = if (appearance.style == UiMode.Miuix) {
        spacing.miuixHorizontal
    } else {
        spacing.materialHorizontal
    }
    AdaptiveScrollColumn(
        contentPadding = contentPadding,
        modifier = pageModifier.fillMaxSize(),
        horizontalPadding = 0.dp,
        verticalPadding = 12.dp,
        verticalSpacing = 18.dp,
    ) {
        OasisAccountCard(
            user = user,
            onClick = onOpenAccount,
            modifier = Modifier.padding(horizontal = horizontalPadding),
        )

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
                        description = "自动检查：${if (state.autoCheckUpdate) "开" else "关"} · ${state.updateChannel.label} · 镜像：$mirrorName",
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

        SettingsSection(title = "支持与关于") {
            NativeSettingsSegmentedGroup {
                item(key = "support") {
                    NativeSettingsNavigationItem(
                        title = "支持",
                        description = "帮助与在线客服 · 协议与合规",
                        icon = Icons.Rounded.SupportAgent,
                        onClick = onOpenSupport,
                    )
                }
                item(key = "about") {
                    NativeSettingsNavigationItem(
                        title = "关于",
                        description = "版本 ${BuildConfig.VERSION_NAME} · 构建信息",
                        icon = Icons.Rounded.Info,
                        onClick = onOpenAbout,
                    )
                }
                item(key = "support_author") {
                    NativeSettingsNavigationItem(
                        title = "支持作者",
                        icon = Icons.Rounded.Favorite,
                        onClick = onOpenSupportAuthor,
                    )
                }
            }
        }

        SettingsSection(title = "反馈与项目") {
            NativeSettingsSegmentedGroup {
                item(key = "feedback") {
                    NativeSettingsNavigationItem(
                        title = "反馈 Bug",
                        description = "前往 GitHub Issues 提交问题",
                        icon = Icons.Rounded.BugReport,
                        onClick = onOpenFeedback,
                    )
                }
                item(key = "email") {
                    NativeSettingsNavigationItem(
                        title = "邮箱反馈",
                        description = "skkk@skkk.uno",
                        icon = Icons.Rounded.Email,
                        onClick = onOpenEmail,
                    )
                }
                item(key = "github") {
                    NativeSettingsNavigationItem(
                        title = "GitHub 项目地址",
                        description = "Kou-JunHao/Oasis-App",
                        icon = Icons.Rounded.Code,
                        onClick = onOpenGitHub,
                    )
                }
            }
        }
    }
}
