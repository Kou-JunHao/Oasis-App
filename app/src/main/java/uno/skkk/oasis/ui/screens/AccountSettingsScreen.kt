package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.AppTextField
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.ui.theme.OasisThemeTokens

@Composable
fun AccountSettingsScreen(
    state: OasisUiState,
    onBack: () -> Unit,
    onReloadSession: () -> Unit,
    onLogout: () -> Unit,
    onUpdateNickname: (String) -> Unit,
) {
    val user = state.user
    val palette = OasisThemeTokens.palette
    var showRename by remember { mutableStateOf(false) }

    ComplianceScreen(title = "账号", onBack = onBack) {
        OasisAccountCard(
            user = user,
            onClick = null,
            showChevron = false,
        )
        state.accountMessage?.let { message ->
            InfoBanner(message = message)
        }

        SectionHeading("账号管理")
        OasisPanel(modifier = Modifier.fillMaxWidth()) {
            OasisActionRow(
                icon = Icons.Rounded.Edit,
                title = "修改昵称",
                subtitle = user?.name?.takeIf { it.isNotBlank() }?.let { "当前：$it · 同步到官方账号" }
                    ?: "设置账号昵称并同步到官方账号",
                onClick = { showRename = true },
            )
        }
        AdaptiveText(
            text = "账号信息来自官方 acc/view-info 与 master.account：昵称、头像、手机号、UID；在线客服、积分与钱包继续使用官方接口。",
            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
            color = adaptiveSecondaryTextColor(),
        )

        SectionHeading("登录态")
        OasisPanel(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AdaptiveButton(
                    onClick = onReloadSession,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp),
                ) {
                    AdaptiveText(
                        text = "重新读取账号信息",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
                AdaptiveButton(
                    onClick = onLogout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    AdaptiveText(
                        text = "退出登录",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = palette.critical,
                    )
                }
            }
        }
        AdaptiveText(
            text = "退出登录将清除本机登录态，本地设备分组/备注与钱包排序会保留。",
            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
            color = adaptiveSecondaryTextColor(),
        )
    }

    if (showRename) {
        var draft by remember { mutableStateOf(user?.name.orEmpty()) }
        Dialog(
            onDismissRequest = {
                if (!state.accountBusy) showRename = false
            },
        ) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "修改昵称",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                )
                Spacer(Modifier.height(8.dp))
                AdaptiveText(
                    text = "昵称最多 20 个字符，保存后写入官方账号。",
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                    color = adaptiveSecondaryTextColor(),
                )
                Spacer(Modifier.height(12.dp))
                AppTextField(
                    value = draft,
                    onValueChange = { draft = it.take(20) },
                    label = "昵称",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AdaptiveButton(
                        onClick = { showRename = false },
                        enabled = !state.accountBusy,
                    ) {
                        AdaptiveText(
                            text = "取消",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    AdaptiveButton(
                        onClick = {
                            val trimmed = draft.trim()
                            if (trimmed.isNotEmpty()) {
                                showRename = false
                                onUpdateNickname(trimmed)
                            }
                        },
                        enabled = !state.accountBusy &&
                            draft.trim().isNotEmpty() &&
                            draft.trim() != user?.name,
                        prominent = true,
                    ) {
                        AdaptiveText(
                            text = "保存",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                }
            }
        }
    }
}
