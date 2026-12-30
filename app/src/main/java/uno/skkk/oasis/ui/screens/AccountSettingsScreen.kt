package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsSegmentedGroup
import io.github.xiaotong6666.uihelper.adaptive.NativeSettingsToggleItem
import io.github.xiaotong6666.uihelper.adaptive.SettingsSection
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.ui.theme.OasisThemeTokens

@Composable
fun AccountSettingsScreen(
    state: OasisUiState,
    onBack: () -> Unit,
    onReloadSession: () -> Unit,
    onLogout: () -> Unit,
    onUpdateNickname: (String) -> Unit,
    onUpdateUseScore: (Boolean) -> Unit,
    onUpdatePayPassword: (String, String?) -> Unit,
    onResetPayPassword: () -> Unit,
) {
    val user = state.user
    val palette = OasisThemeTokens.palette
    var showRename by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showAgreementDialog by remember { mutableStateOf(false) }
    var showCollectionDialog by remember { mutableStateOf(false) }
    var localNotice by remember { mutableStateOf<String?>(null) }

    ComplianceScreen(title = "账号", onBack = onBack) {
        OasisAccountCard(
            user = user,
            onClick = null,
            showChevron = false,
        )
        (localNotice ?: state.accountMessage)?.let { message ->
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
            OasisRowDivider(startInset = 64)
            OasisActionRow(
                icon = Icons.Rounded.Lock,
                title = "交易密码",
                subtitle = if (user?.payPwd == "Y") {
                    "已设置 · 修改交易密码或短信重置"
                } else {
                    "设置或修改交易密码，忘记原密码可短信重置"
                },
                onClick = { showPasswordDialog = true },
            )
        }
        AdaptiveText(
            text = "账号信息来自官方 acc/view-info 与 master.account；头像来自官方 img，加载失败时显示昵称首字。官方 3.1.11 未提供修改手机号或上传头像的接口，手机号与头像以官方返回为准。",
            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
            color = adaptiveSecondaryTextColor(),
        )

        SettingsSection(title = "支付设置") {
            NativeSettingsSegmentedGroup {
                item(key = "use_score") {
                    NativeSettingsToggleItem(
                        checked = (user?.useScore ?: 0) != 0,
                        title = "积分抵扣",
                        description = "设备消费支付时使用积分抵扣（官方 useScore）",
                        icon = Icons.Rounded.Stars,
                        onCheckedChange = onUpdateUseScore,
                    )
                }
            }
        }

        SectionHeading("支付与收款")
        OasisPanel(modifier = Modifier.fillMaxWidth()) {
            OasisActionRow(
                icon = Icons.Rounded.CheckCircle,
                title = "免密支付签约",
                subtitle = "查询官方签约渠道，完成支付宝免密签约或解除签约",
                onClick = {
                    localNotice = null
                    showAgreementDialog = true
                },
            )
            OasisRowDivider(startInset = 64)
            OasisActionRow(
                icon = Icons.Rounded.AccountBalanceWallet,
                title = "收款信息",
                subtitle = user?.collectionInfo?.let { info ->
                    "${info.paymentMethodLabel()} · ${maskCollectionAccount(info.accountLabel())}"
                } ?: "未读取到收款账户（可进入查看官方配置）",
                onClick = {
                    localNotice = null
                    showCollectionDialog = true
                },
            )
        }
        AdaptiveText(
            text = "免密签约通过官方 acc-pgas / sign-pga 获取渠道与签约参数并在支付宝内完成；收款账户来自 cas，修改需图形验证码与短信验证码。",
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

    if (showPasswordDialog) {
        var oldPwd by remember { mutableStateOf("") }
        var newPwd by remember { mutableStateOf("") }
        Dialog(
            onDismissRequest = {
                if (!state.accountBusy) showPasswordDialog = false
            },
        ) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "交易密码",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                )
                Spacer(Modifier.height(8.dp))
                AdaptiveText(
                    text = "首次设置时原密码留空；已有交易密码需填写原密码。官方规则每 7 天最多重置 3 次。",
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                    color = adaptiveSecondaryTextColor(),
                )
                Spacer(Modifier.height(12.dp))
                AppTextField(
                    value = oldPwd,
                    onValueChange = { oldPwd = it.filter(Char::isDigit).take(6) },
                    label = "原交易密码（首次设置可留空）",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                )
                Spacer(Modifier.height(10.dp))
                AppTextField(
                    value = newPwd,
                    onValueChange = { newPwd = it.filter(Char::isDigit).take(6) },
                    label = "新交易密码（6 位数字）",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AdaptiveButton(
                        onClick = { showPasswordDialog = false },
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
                            showPasswordDialog = false
                            onUpdatePayPassword(newPwd, oldPwd.takeIf { it.isNotBlank() })
                        },
                        enabled = !state.accountBusy &&
                            newPwd.length == 6 &&
                            (oldPwd.isEmpty() || oldPwd.length == 6),
                        prominent = true,
                    ) {
                        AdaptiveText(
                            text = "保存",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                AdaptiveButton(
                    onClick = {
                        showPasswordDialog = false
                        showResetConfirm = true
                    },
                    enabled = !state.accountBusy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AdaptiveText(
                        text = "忘记原密码？短信重置交易密码",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
        }
    }

    if (showResetConfirm) {
        Dialog(
            onDismissRequest = {
                if (!state.accountBusy) showResetConfirm = false
            },
        ) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "重置交易密码",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                )
                Spacer(Modifier.height(8.dp))
                AdaptiveText(
                    text = "重置密码并短信发送至该账户？",
                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                    color = adaptiveSecondaryTextColor(),
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AdaptiveButton(
                        onClick = { showResetConfirm = false },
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
                            showResetConfirm = false
                            onResetPayPassword()
                        },
                        enabled = !state.accountBusy,
                        prominent = true,
                    ) {
                        AdaptiveText(
                            text = "确认重置",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                }
            }
        }
    }

    if (showAgreementDialog) {
        AgreementDialog(
            state = state,
            onDismiss = { showAgreementDialog = false },
            onMessage = { message ->
                localNotice = message
                onReloadSession()
            },
        )
    }

    if (showCollectionDialog) {
        CollectionInfoDialog(
            state = state,
            onDismiss = { showCollectionDialog = false },
            onMessage = { message ->
                localNotice = message
                onReloadSession()
            },
        )
    }
}
