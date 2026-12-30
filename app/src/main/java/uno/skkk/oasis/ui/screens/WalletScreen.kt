package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveScrollColumn
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveStatusHeroCard
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.StatusHeroTone
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import uno.skkk.oasis.data.OasisMissionPolicy
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.ui.theme.OasisThemeTokens
import java.time.LocalDate

@Composable
fun WalletScreen(
    state: OasisUiState,
    contentPadding: PaddingValues,
    pageModifier: Modifier,
    onRefresh: () -> Unit,
    onSignIn: () -> Unit,
    onClearScoreMessage: () -> Unit,
    onOpenRecords: () -> Unit,
    onOpenSignIn: () -> Unit,
    onOpenTaskCenter: () -> Unit,
    onOpenWaterCards: () -> Unit,
    onOpenExchange: () -> Unit,
) {
    val palette = OasisThemeTokens.palette
    val score = state.score
    val weekday = LocalDate.now().dayOfWeek.value
    val signedToday = score?.let { (it.weekMask and (1 shl (weekday - 1))) != 0 } ?: false
    val signedCount = (0 until 7).count { index ->
        score != null && (score.weekMask and (1 shl index)) != 0
    }
    val hasDaily = score?.dailyAdId?.isNotBlank() == true
    val wallets = state.wallets.ifEmpty { listOfNotNull(state.wallet) }
    val missions = score?.missions.orEmpty()
    val ssvCount = missions.count { OasisMissionPolicy.isSsv(it) }
    val taskSubtitle = when {
        missions.isEmpty() -> if (state.loading) "正在加载…" else "暂无任务"
        ssvCount > 0 -> "${missions.size} 个任务 · $ssvCount 个 SSV 暂不可用"
        else -> "${missions.size} 个任务 · 与官方同步"
    }
    val totalBalance = wallets.sumOf { it.total }

    AdaptiveScrollColumn(
        contentPadding = contentPadding,
        modifier = pageModifier.fillMaxSize(),
        verticalSpacing = 12.dp,
    ) {
        val user = state.user
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(adaptivePrimaryColor(), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                AdaptiveText(
                    text = user?.name?.trim()?.take(1)?.ifBlank { "O" } ?: "O",
                    style = adaptiveTitleStyle(MaterialTheme.typography.titleLarge),
                    color = Color.White,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                AdaptiveText(
                    text = user?.name?.takeIf { it.isNotBlank() } ?: "Oasis",
                    style = adaptiveTitleStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val meta = listOfNotNull(
                    user?.phone?.takeIf { it.isNotBlank() },
                    user?.id?.takeIf { it.isNotBlank() }?.let { "UID $it" },
                ).joinToString(" · ")
                if (meta.isNotBlank()) {
                    Spacer(Modifier.height(1.dp))
                    AdaptiveText(
                        text = meta,
                        style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                        color = adaptiveSecondaryTextColor(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        val error = state.error
        if (error != null) {
            InfoBanner(message = error, onClick = onRefresh)
        }

        AdaptiveStatusHeroCard(
            title = if (score != null) "${score.validScore} 积分" else "积分",
            summary = if (score != null) {
                "${score.moneyText} · 累计 ${score.totalScore}"
            } else if (state.loading) {
                "正在加载…"
            } else {
                "暂无数据"
            },
            icon = Icons.Rounded.Stars,
            tone = if ((score?.validScore ?: 0) > 0) StatusHeroTone.Success else StatusHeroTone.Neutral,
            accentColor = if ((score?.validScore ?: 0) > 0) palette.caution else palette.neutral,
            glasmioIcon = Icons.Rounded.Star,
            modifier = Modifier.fillMaxWidth(),
        )

        val scoreMessage = state.scoreMessage
        if (scoreMessage != null) {
            InfoBanner(message = scoreMessage, onClick = onClearScoreMessage)
        }

        SectionHeading("常用功能")
        OasisPanel(modifier = Modifier.fillMaxWidth()) {
            OasisActionRow(
                icon = Icons.Rounded.CheckCircle,
                title = "每日签到",
                subtitle = when {
                    score == null -> if (state.loading) "正在加载…" else "暂不可用"
                    hasDaily && signedToday -> "今日已签到 · 本周已签 $signedCount 天"
                    hasDaily -> "可得 +${score.dailyBaseScore} 积分 · 查看本周签到"
                    else -> "暂不可用"
                },
                iconTint = if (signedToday) palette.positive else palette.caution,
                onClick = onOpenSignIn,
                trailing = {
                    AdaptiveButton(
                        onClick = onSignIn,
                        enabled = hasDaily && !signedToday && !state.scoreBusy,
                        prominent = hasDaily && !signedToday,
                        materialContentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        AdaptiveText(
                            text = when {
                                state.scoreBusy -> "签到中"
                                signedToday -> "已完成"
                                else -> "签到"
                            },
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                },
            )
            OasisRowDivider(startInset = 64)
            OasisActionRow(
                icon = Icons.Rounded.Stars,
                title = "任务中心",
                subtitle = taskSubtitle,
                iconTint = adaptivePrimaryColor(),
                onClick = onOpenTaskCenter,
                trailing = arrowTrailing(),
            )
            OasisRowDivider(startInset = 64)
            OasisActionRow(
                icon = Icons.Rounded.Redeem,
                title = "积分兑换",
                subtitle = if (wallets.isEmpty() || (score?.validScore ?: 0) < 100) {
                    "积分不足或无可兑换钱包"
                } else {
                    "兑换到水卡余额"
                },
                iconTint = palette.caution,
                onClick = onOpenExchange,
                trailing = arrowTrailing(),
            )
            OasisRowDivider(startInset = 64)
            OasisActionRow(
                icon = Icons.Rounded.History,
                title = "积分明细",
                subtitle = "积分流水与用水估算",
                iconTint = adaptivePrimaryColor(),
                onClick = onOpenRecords,
                trailing = arrowTrailing(),
            )
        }

        SectionHeading("水卡")
        OasisPanel(modifier = Modifier.fillMaxWidth()) {
            OasisActionRow(
                icon = Icons.Rounded.AccountBalanceWallet,
                title = "水卡余额",
                subtitle = if (wallets.isEmpty()) {
                    "暂无绑定的水卡"
                } else {
                    "${wallets.size} 张水卡 · 总余额 ${formatMoney(totalBalance)}"
                },
                iconTint = adaptivePrimaryColor(),
                onClick = onOpenWaterCards,
                trailing = arrowTrailing(),
            )
        }
    }
}

@Composable
private fun arrowTrailing(): @Composable () -> Unit = {
    AdaptiveIcon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        modifier = Modifier.size(20.dp),
        tint = adaptiveSecondaryTextColor(),
    )
}
