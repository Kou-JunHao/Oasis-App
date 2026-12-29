package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveSingleChoiceButtonGroup
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveSingleChoicePresentation
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uno.skkk.oasis.data.OasisApi
import uno.skkk.oasis.data.OasisScoreExchangeResult
import uno.skkk.oasis.data.OasisSession
import uno.skkk.oasis.data.OasisWallet
import uno.skkk.oasis.ui.theme.OasisThemeTokens

@Composable
fun ScoreExchangeDialog(
    wallets: List<OasisWallet>,
    availableScore: Int,
    initialWallet: OasisWallet?,
    onDismiss: () -> Unit,
    onChanged: () -> Unit,
) {
    val context = LocalContext.current
    val session = remember(context) { OasisSession(context.applicationContext) }
    val api = remember(session) { OasisApi { session.token } }
    val scope = rememberCoroutineScope()
    val palette = OasisThemeTokens.palette

    val units = remember { listOf(100, 1000) }
    var walletIndex by remember(wallets, initialWallet?.id) {
        mutableIntStateOf(wallets.indexOfFirst { it.id == initialWallet?.id }.coerceAtLeast(0))
    }
    var unitIndex by remember { mutableIntStateOf(0) }
    var quantity by remember { mutableIntStateOf(1) }
    var confirmStage by remember { mutableStateOf(false) }
    var submitting by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<OasisScoreExchangeResult?>(null) }

    val wallet = wallets.getOrNull(walletIndex)
    val unit = units[unitIndex]
    val maxQuantity = (availableScore / unit).coerceAtLeast(0)
    val safeQuantity = quantity.coerceIn(1, maxQuantity.coerceAtLeast(1))
    val total = unit * safeQuantity

    Dialog(onDismissRequest = { if (!submitting) onDismiss() }) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
        ) {
            val currentResult = result
            when {
                currentResult != null -> {
                    AdaptiveText(
                        text = when {
                            currentResult.success -> "兑换已完成"
                            currentResult.pending -> "兑换结果待确认"
                            else -> "兑换失败"
                        },
                        style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                        color = adaptiveOnSurfaceColor(),
                    )
                    Spacer(Modifier.height(8.dp))
                    AdaptiveText(
                        text = currentResult.message,
                        style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                        color = adaptiveSecondaryTextColor(),
                    )
                    val billId = currentResult.billId
                    if (!billId.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        AdaptiveText(
                            text = "账单 $billId",
                            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                            color = adaptiveSecondaryTextColor(),
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        AdaptiveButton(onClick = onDismiss, prominent = true) {
                            AdaptiveText(
                                text = "完成",
                                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                                color = LocalContentColor.current,
                            )
                        }
                    }
                }

                confirmStage && wallet != null -> {
                    AdaptiveText(
                        text = "确认兑换",
                        style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                        color = adaptiveOnSurfaceColor(),
                    )
                    Spacer(Modifier.height(8.dp))
                    AdaptiveText(
                        text = "将消耗 $total 积分，兑换到「${wallet.name.ifBlank { "水卡" }}」余额 ${formatMoney(total / 1000.0)}",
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
                            onClick = { confirmStage = false },
                            enabled = !submitting,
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
                                if (submitting) return@AdaptiveButton
                                confirmStage = false
                                submitting = true
                                scope.launch {
                                    val exchangeResult = withContext(Dispatchers.IO) {
                                        runCatching { api.exchangeScore(wallet.endpointId, total) }
                                            .getOrElse { error ->
                                                OasisScoreExchangeResult(
                                                    success = false,
                                                    pending = true,
                                                    message = error.message ?: "兑换结果待确认，请核对官方记录",
                                                )
                                            }
                                    }
                                    submitting = false
                                    result = exchangeResult
                                    if (exchangeResult.success) onChanged()
                                }
                            },
                            enabled = !submitting,
                            prominent = true,
                        ) {
                            AdaptiveText(
                                text = if (submitting) "处理中…" else "确认兑换",
                                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                                color = LocalContentColor.current,
                            )
                        }
                    }
                }

                else -> {
                    AdaptiveText(
                        text = "积分兑换",
                        style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                        color = adaptiveOnSurfaceColor(),
                    )
                    Spacer(Modifier.height(4.dp))
                    AdaptiveText(
                        text = "可用 $availableScore 积分",
                        style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                        color = adaptiveSecondaryTextColor(),
                    )
                    Spacer(Modifier.height(14.dp))
                    if (wallets.isEmpty()) {
                        AdaptiveText(
                            text = "暂无可兑换钱包",
                            style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                            color = adaptiveSecondaryTextColor(),
                        )
                    } else if (wallet != null) {
                        if (wallets.size > 1) {
                            AdaptiveSingleChoiceButtonGroup(
                                labels = wallets.map { it.name.ifBlank { "水卡" } },
                                selectedIndex = walletIndex,
                                onSelectedIndexChange = { index ->
                                    if (index in wallets.indices) walletIndex = index
                                },
                                presentation = AdaptiveSingleChoicePresentation.Tabs,
                            )
                        } else {
                            AdaptiveText(
                                text = wallet.name.ifBlank { "水卡" },
                                style = adaptiveBodyStyle(MaterialTheme.typography.bodyLarge),
                                color = adaptiveOnSurfaceColor(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        AdaptiveSingleChoiceButtonGroup(
                            labels = units.map { "$it 积分" },
                            selectedIndex = unitIndex,
                            onSelectedIndexChange = { index ->
                                if (index in units.indices) {
                                    unitIndex = index
                                    quantity = 1
                                }
                            },
                            presentation = AdaptiveSingleChoicePresentation.Tabs,
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AdaptiveText(
                                text = "份数",
                                modifier = Modifier.weight(1f),
                                style = adaptiveBodyStyle(MaterialTheme.typography.bodyLarge),
                                color = adaptiveOnSurfaceColor(),
                            )
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(palette.groupedInset)
                                    .clickable(enabled = safeQuantity > 1 && !submitting) {
                                        quantity = (safeQuantity - 1).coerceAtLeast(1)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                AdaptiveIcon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "减少份数",
                                    modifier = Modifier.size(18.dp),
                                    tint = if (safeQuantity > 1) adaptiveOnSurfaceColor() else palette.neutral,
                                )
                            }
                            AdaptiveText(
                                text = "$safeQuantity",
                                modifier = Modifier.padding(horizontal = 14.dp),
                                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                                color = adaptiveOnSurfaceColor(),
                            )
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(palette.groupedInset)
                                    .clickable(enabled = safeQuantity < maxQuantity && !submitting) {
                                        quantity = safeQuantity + 1
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                AdaptiveIcon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "增加份数",
                                    modifier = Modifier.size(18.dp),
                                    tint = if (safeQuantity < maxQuantity) adaptiveOnSurfaceColor() else palette.neutral,
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        AdaptiveText(
                            text = "共 $total 积分 = ${formatMoney(total / 1000.0)}",
                            style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                            color = adaptivePrimaryColor(),
                        )
                        if (maxQuantity <= 0) {
                            Spacer(Modifier.height(8.dp))
                            InfoBanner(message = "积分不足")
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AdaptiveButton(
                                onClick = onDismiss,
                                enabled = !submitting,
                            ) {
                                AdaptiveText(
                                    text = "取消",
                                    style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                                    color = LocalContentColor.current,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            AdaptiveButton(
                                onClick = { confirmStage = true },
                                enabled = maxQuantity > 0 && wallet.endpointId.isNotBlank() && !submitting,
                                prominent = true,
                            ) {
                                AdaptiveText(
                                    text = "兑换",
                                    style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                                    color = LocalContentColor.current,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
