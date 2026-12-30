package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveLabelChip
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.data.ScoreSignInRule
import uno.skkk.oasis.ui.theme.OasisThemeTokens
import java.time.LocalDate

@Composable
fun SignInScreen(
    state: OasisUiState,
    onBack: () -> Unit,
    onSignIn: () -> Unit,
) {
    val palette = OasisThemeTokens.palette
    val score = state.score
    val weekday = LocalDate.now().dayOfWeek.value
    val signedToday = score?.let { (it.weekMask and (1 shl (weekday - 1))) != 0 } ?: false
    val hasDaily = score?.dailyAdId?.isNotBlank() == true
    val signedCount = (0 until 7).count { index ->
        score != null && (score.weekMask and (1 shl index)) != 0
    }
    val cooldownSeconds = rememberScoreCooldownSeconds(state.scoreCooldownUntil)

    ComplianceScreen(title = "每日签到", onBack = onBack) {
        OasisPanel(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(palette.groupedInset),
                    contentAlignment = Alignment.Center,
                ) {
                    AdaptiveIcon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = if (signedToday) palette.positive else palette.caution,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    AdaptiveText(
                        text = if (signedToday) "今日已签到" else "每日签到",
                        style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                        color = adaptiveOnSurfaceColor(),
                    )
                    AdaptiveText(
                        text = when {
                            score == null -> if (state.loading) "正在加载…" else "暂不可用"
                            !hasDaily -> "暂不可用"
                            signedToday -> "本周已签 $signedCount 天"
                            else -> "可得 +${score.dailyBaseScore} 积分 · 本周已签 $signedCount 天"
                        },
                        style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                        color = adaptiveSecondaryTextColor(),
                    )
                }
                Spacer(Modifier.width(8.dp))
                AdaptiveButton(
                    onClick = onSignIn,
                    enabled = hasDaily && !signedToday && !state.scoreBusy && cooldownSeconds <= 0,
                    prominent = hasDaily && !signedToday && cooldownSeconds <= 0,
                    materialContentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    AdaptiveText(
                        text = when {
                            state.scoreBusy -> "签到中"
                            signedToday -> "已完成"
                            cooldownSeconds > 0 -> "${cooldownSeconds} 秒"
                            else -> "签到"
                        },
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
        }

        if (score != null && (
                score.signInRules.isNotEmpty() ||
                    score.dailyAdId.isNotBlank() ||
                    score.weekMask != 0
                )
        ) {
            SectionHeading("本周签到")
            OasisPanel(modifier = Modifier.fillMaxWidth()) {
                SignInRewardBlock(
                    rules = score.signInRules,
                    weekMask = score.weekMask,
                    dailyBaseScore = score.dailyBaseScore,
                )
            }
        }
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
