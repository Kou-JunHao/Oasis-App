package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveLabelChip
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveScrollColumn
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveStatusHeroCard
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.StatusHeroTone
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveTitleStyle
import uno.skkk.oasis.data.OasisScore
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.data.OasisWallet
import uno.skkk.oasis.data.ScoreMission
import uno.skkk.oasis.data.ScoreSignInRule
import uno.skkk.oasis.ui.theme.OasisThemeTokens
import java.time.LocalDate

@Composable
fun WalletScreen(
    state: OasisUiState,
    contentPadding: PaddingValues,
    pageModifier: Modifier,
    onRefresh: () -> Unit,
    onSignIn: () -> Unit,
    onExecuteTask: (ScoreMission) -> Unit,
    onClearScoreMessage: () -> Unit,
    onOpenRecords: () -> Unit,
    onOpenRecharge: (OasisWallet) -> Unit,
    onMoveWallet: (String, Int) -> Unit,
    onResetWalletOrder: () -> Unit,
) {
    val palette = OasisThemeTokens.palette
    val score = state.score
    val signedToday = score?.let {
        val weekday = LocalDate.now().dayOfWeek.value
        (it.weekMask and (1 shl (weekday - 1))) != 0
    } ?: false
    val wallets = state.wallets.ifEmpty { listOfNotNull(state.wallet) }
    var showExchange by remember { mutableStateOf(false) }
    var detailWallet by remember { mutableStateOf<OasisWallet?>(null) }
    var showWalletOrder by remember { mutableStateOf(false) }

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

        if (state.error != null) {
            InfoBanner(message = state.error, onClick = onRefresh)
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

        OasisPanel(modifier = Modifier.fillMaxWidth()) {
            val hasDaily = score?.dailyAdId?.isNotBlank() == true
            OasisActionRow(
                icon = Icons.Rounded.CheckCircle,
                title = "每日签到",
                subtitle = when {
                    score == null -> if (state.loading) "正在加载…" else "暂不可用"
                    hasDaily && signedToday -> "今日已签到"
                    hasDaily -> "可得 +${score.dailyBaseScore} 积分"
                    else -> "暂不可用"
                },
                iconTint = if (signedToday) palette.positive else palette.caution,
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
            if (score != null && (
                    score.signInRules.isNotEmpty() ||
                        score.dailyAdId.isNotBlank() ||
                        score.weekMask != 0
                    )
            ) {
                OasisRowDivider(startInset = 64)
                SignInRewardBlock(
                    rules = score.signInRules,
                    weekMask = score.weekMask,
                    dailyBaseScore = score.dailyBaseScore,
                )
            }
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
                onClick = { showExchange = true },
                trailing = {
                    AdaptiveIcon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = adaptiveSecondaryTextColor(),
                    )
                },
            )
            OasisRowDivider(startInset = 64)
            OasisActionRow(
                icon = Icons.Rounded.History,
                title = "积分明细",
                subtitle = "积分流水与用水估算",
                iconTint = adaptivePrimaryColor(),
                onClick = onOpenRecords,
                trailing = {
                    AdaptiveIcon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = adaptiveSecondaryTextColor(),
                    )
                },
            )
        }

        if (state.scoreMessage != null) {
            InfoBanner(message = state.scoreMessage, onClick = onClearScoreMessage)
        }

        if (wallets.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionHeading("水卡", Modifier.weight(1f))
                if (wallets.size > 1) {
                    AdaptiveText(
                        text = "排序",
                        modifier = Modifier
                            .clickable { showWalletOrder = true }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = adaptivePrimaryColor(),
                    )
                }
            }
            OasisPanel(modifier = Modifier.fillMaxWidth()) {
                wallets.forEachIndexed { index, wallet ->
                    WalletRow(
                        wallet = wallet,
                        onOpenDetail = { detailWallet = wallet },
                        onRecharge = { onOpenRecharge(wallet) },
                    )
                    if (index < wallets.lastIndex) {
                        OasisRowDivider(startInset = 68)
                    }
                }
            }
        }

        val missions = state.score?.missions.orEmpty()
        SectionHeading("任务")
        val activeScore = state.score
        if (activeScore == null || missions.isEmpty()) {
            OasisPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                AdaptiveText(
                    text = if (state.loading) "正在加载…" else "暂无任务",
                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                    color = adaptiveSecondaryTextColor(),
                )
            }
        } else {
            OasisPanel(modifier = Modifier.fillMaxWidth()) {
                missions.forEachIndexed { index, mission ->
                    TaskRow(
                        mission = mission,
                        remaining = activeScore.remaining(mission),
                        scoreBusy = state.scoreBusy,
                        onExecute = { onExecuteTask(mission) },
                    )
                    if (index < missions.lastIndex) {
                        OasisRowDivider(startInset = 64)
                    }
                }
            }
        }
    }

    if (showExchange) {
        ScoreExchangeDialog(
            wallets = wallets,
            availableScore = score?.validScore ?: 0,
            initialWallet = wallets.firstOrNull(),
            onDismiss = { showExchange = false },
            onChanged = onRefresh,
        )
    }
    detailWallet?.let { wallet ->
        WalletDetailDialog(
            wallet = wallet,
            onDismiss = { detailWallet = null },
            onRecharge = {
                detailWallet = null
                onOpenRecharge(wallet)
            },
        )
    }
    if (showWalletOrder) {
        WalletOrderDialog(
            wallets = wallets,
            onMove = onMoveWallet,
            onReset = onResetWalletOrder,
            onDismiss = { showWalletOrder = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SignInRewardBlock(
    rules: List<ScoreSignInRule>,
    weekMask: Int,
    dailyBaseScore: Int,
) {
    val palette = OasisThemeTokens.palette
    val names = listOf("一", "二", "三", "四", "五", "六", "日")
    val todayIndex = LocalDate.now().dayOfWeek.value - 1
    val signedCount = (0 until 7).count { weekMask and (1 shl it) != 0 }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AdaptiveText(
                text = "本周签到",
                modifier = Modifier.weight(1f),
                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                color = adaptiveSecondaryTextColor(),
            )
            AdaptiveText(
                text = "已签 $signedCount 天",
                style = adaptiveFootnoteStyle(MaterialTheme.typography.labelSmall),
                color = adaptiveSecondaryTextColor(),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            names.forEachIndexed { index, name ->
                val signed = weekMask and (1 shl index) != 0
                val isToday = index == todayIndex
                val cellBackground = when {
                    signed -> palette.positive.copy(alpha = 0.16f)
                    isToday -> adaptivePrimaryColor().copy(alpha = 0.12f)
                    else -> adaptiveOnSurfaceColor().copy(alpha = 0.06f)
                }
                val foreground = when {
                    signed -> palette.positive
                    isToday -> adaptivePrimaryColor()
                    else -> adaptiveSecondaryTextColor()
                }
                val cellShape = RoundedCornerShape(10.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(cellShape)
                        .background(cellBackground)
                        .then(
                            if (isToday && !signed) {
                                Modifier.border(1.dp, adaptivePrimaryColor(), cellShape)
                            } else {
                                Modifier
                            },
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    AdaptiveText(
                        text = name,
                        style = adaptiveFootnoteStyle(MaterialTheme.typography.labelSmall),
                        color = foreground,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(2.dp))
                    if (signed) {
                        AdaptiveIcon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "周${name}已签到",
                            modifier = Modifier.size(14.dp),
                            tint = foreground,
                        )
                    } else {
                        AdaptiveText(
                            text = if (dailyBaseScore > 0) "+$dailyBaseScore" else "·",
                            style = adaptiveFootnoteStyle(MaterialTheme.typography.labelSmall),
                            color = foreground,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        if (rules.isNotEmpty()) {
            AdaptiveText(
                text = "连签奖励",
                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                color = adaptiveSecondaryTextColor(),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rules.forEach { rule ->
                    val achieved = rule.weekMask != 0 && (weekMask and rule.weekMask) == rule.weekMask
                    AdaptiveLabelChip(
                        label = "${signInRuleLabel(rule)} +${rule.score}",
                        contentColor = if (achieved) palette.positive else adaptivePrimaryColor(),
                    )
                }
            }
        }
    }
}

private fun signInRuleLabel(rule: ScoreSignInRule): String {
    val names = listOf("一", "二", "三", "四", "五", "六", "日")
    val days = mutableListOf<String>()
    for (i in 0 until 7) {
        if (rule.weekMask and (1 shl i) != 0) days += names[i]
    }
    if (days.size == 7) return "连续 7 天"
    if (days.isEmpty()) return rule.message.ifBlank { "奖励" }
    return if (days.size == 1) "周${days.first()}" else "周${days.first()}-${days.last()}"
}

@Composable
private fun WalletRow(
    wallet: OasisWallet,
    onOpenDetail: () -> Unit,
    onRecharge: () -> Unit,
) {
    val palette = OasisThemeTokens.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "钱包明细", onClick = onOpenDetail)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(palette.groupedInset),
            contentAlignment = Alignment.Center,
        ) {
            AdaptiveIcon(
                imageVector = Icons.Rounded.AccountBalanceWallet,
                contentDescription = null,
                modifier = Modifier.size(21.dp),
                tint = adaptivePrimaryColor(),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            AdaptiveText(
                text = wallet.name.ifBlank { "水卡" },
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                color = adaptiveOnSurfaceColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            AdaptiveText(
                text = "现金 ${formatMoney(wallet.cash)} · 赠送 ${formatMoney(wallet.gift)}",
                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                color = adaptiveSecondaryTextColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            AdaptiveText(
                text = formatMoney(wallet.total),
                style = adaptiveTitleStyle(MaterialTheme.typography.titleLarge),
                color = if (wallet.total > 0.0) palette.positive else adaptiveOnSurfaceColor(),
                maxLines = 1,
            )
            AdaptiveText(
                text = "充值",
                modifier = Modifier
                    .clickable(onClick = onRecharge)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                color = adaptivePrimaryColor(),
            )
        }
    }
}

@Composable
private fun TaskRow(
    mission: ScoreMission,
    remaining: Int,
    scoreBusy: Boolean,
    onExecute: () -> Unit,
) {
    val palette = OasisThemeTokens.palette
    val needsOfficialVideo = mission.refId == "1705776998"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(palette.groupedInset),
            contentAlignment = Alignment.Center,
        ) {
            AdaptiveIcon(
                imageVector = Icons.Rounded.Stars,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
                tint = if (remaining > 0 && mission.score > 0) palette.caution else palette.neutral,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            AdaptiveText(
                text = mission.name.ifBlank { "任务" },
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                color = adaptiveOnSurfaceColor(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            AdaptiveText(
                text = "剩余 $remaining / ${mission.limit} · +${mission.score}",
                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                color = adaptiveSecondaryTextColor(),
            )
        }
        Spacer(Modifier.width(8.dp))
        when {
            mission.score <= 0 -> AdaptiveText(
                text = "+0",
                style = adaptiveFootnoteStyle(MaterialTheme.typography.labelMedium),
                color = palette.neutral,
            )
            remaining <= 0 -> AdaptiveLabelChip(label = "已完成", contentColor = palette.neutral)
            needsOfficialVideo -> AdaptiveLabelChip(label = "需官方视频", contentColor = palette.neutral)
            else -> AdaptiveButton(
                onClick = onExecute,
                enabled = !scoreBusy,
                prominent = true,
                materialContentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            ) {
                AdaptiveText(
                    text = "执行",
                    style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                    color = LocalContentColor.current,
                )
            }
        }
    }
}
