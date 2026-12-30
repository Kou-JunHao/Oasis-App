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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveText
import io.github.xiaotong6666.uihelper.adaptive.InfoBanner
import io.github.xiaotong6666.uihelper.adaptive.adaptiveBodyStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveFootnoteStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveHeadlineStyle
import io.github.xiaotong6666.uihelper.adaptive.adaptiveOnSurfaceColor
import io.github.xiaotong6666.uihelper.adaptive.adaptivePrimaryColor
import io.github.xiaotong6666.uihelper.adaptive.adaptiveSecondaryTextColor
import uno.skkk.oasis.data.OasisMissionAction
import uno.skkk.oasis.data.OasisMissionPolicy
import uno.skkk.oasis.data.OasisScore
import uno.skkk.oasis.data.OasisUiState
import uno.skkk.oasis.data.ScoreMission
import uno.skkk.oasis.ui.theme.OasisThemeTokens

@Composable
fun TaskCenterScreen(
    state: OasisUiState,
    onBack: () -> Unit,
    onOpenMission: (ScoreMission) -> Unit,
    onDirectClaim: (ScoreMission) -> Unit,
    onClearScoreMessage: () -> Unit,
) {
    val activeScore = state.score
    val missions = activeScore?.missions.orEmpty()

    ComplianceScreen(title = "任务中心", onBack = onBack) {
        state.scoreMessage?.let { message ->
            InfoBanner(message = message, onClick = onClearScoreMessage)
        }
        AdaptiveText(
            text = "任务列表与官方 App 使用同一接口同步；可直接领取的任务支持一键领取（无需看广告），与签到共享 30 秒提交间隔；SSV 视频任务暂不可用，网页任务在应用内打开官方页面完成。",
            modifier = Modifier.padding(horizontal = 4.dp),
            style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
            color = adaptiveSecondaryTextColor(),
        )
        if (activeScore == null || missions.isEmpty()) {
            OasisPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                AdaptiveText(
                    text = if (state.loading) "正在加载…" else "暂无任务",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                    color = adaptiveSecondaryTextColor(),
                )
            }
        } else {
            val hasApply = missions.any { it.apply.isNotEmpty() }
            val special = if (hasApply) {
                missions.filter { OasisMissionPolicy.APPLY_SPECIAL in it.apply }
            } else {
                emptyList()
            }
            val daily = if (hasApply) {
                missions.filter { OasisMissionPolicy.APPLY_DAILY in it.apply }
            } else {
                missions
            }
            val other = if (hasApply) {
                missions.filter {
                    OasisMissionPolicy.APPLY_SPECIAL !in it.apply &&
                        OasisMissionPolicy.APPLY_DAILY !in it.apply
                }
            } else {
                emptyList()
            }
            listOf(
                "特别任务" to special,
                "每日任务" to daily,
                "其他任务" to other,
            ).forEach { (title, group) ->
                if (group.isNotEmpty()) {
                    SectionHeading(title)
                    OasisPanel(modifier = Modifier.fillMaxWidth()) {
                        group.forEachIndexed { index, mission ->
                            TaskRow(
                                mission = mission,
                                score = activeScore,
                                isBusy = state.scoreBusy,
                                onOpen = { onOpenMission(mission) },
                                onDirectClaim = { onDirectClaim(mission) },
                            )
                            if (index < group.lastIndex) {
                                OasisRowDivider(startInset = 68)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskRow(
    mission: ScoreMission,
    score: OasisScore,
    isBusy: Boolean,
    onOpen: () -> Unit,
    onDirectClaim: () -> Unit,
) {
    val palette = OasisThemeTokens.palette
    val progress = score.missionProgress(mission)
    val total = score.missionTotal(mission)
    val availability = OasisMissionPolicy.availability(mission, progress, total)
    val statusColor = when (availability.action) {
        OasisMissionAction.UnavailableSsv -> palette.caution
        OasisMissionAction.OpenWeb, OasisMissionAction.DirectClaim -> adaptivePrimaryColor()
        else -> palette.neutral
    }
    val iconTint = when (availability.action) {
        OasisMissionAction.QuotaReached -> palette.neutral
        OasisMissionAction.OpenWeb, OasisMissionAction.DirectClaim -> palette.positive
        else -> adaptivePrimaryColor()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = if (availability.action == OasisMissionAction.DirectClaim) "一键领取" else "查看任务详情",
            ) {
                if (availability.action == OasisMissionAction.DirectClaim) {
                    onDirectClaim()
                } else {
                    onOpen()
                }
            }
            .padding(horizontal = 16.dp, vertical = 13.dp),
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
                imageVector = missionIcon(mission),
                contentDescription = null,
                modifier = Modifier.size(21.dp),
                tint = iconTint,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            AdaptiveText(
                text = "${mission.name.ifBlank { "任务" }}（${score.missionProgressText(mission)}）",
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                color = adaptiveOnSurfaceColor(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            AdaptiveText(
                text = mission.desc.ifBlank { "完成任务后由官方渠道发放积分" },
                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                color = adaptiveSecondaryTextColor(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            AdaptiveText(
                text = "官方方式：${availability.officialMethod}",
                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                color = adaptiveSecondaryTextColor(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            AdaptiveText(
                text = if (mission.score > 0) "+${mission.score} 积分" else "获取积分",
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                color = if (mission.score > 0) adaptivePrimaryColor() else adaptiveSecondaryTextColor(),
                maxLines = 1,
            )
            if (availability.action == OasisMissionAction.DirectClaim) {
                AdaptiveButton(
                    onClick = onDirectClaim,
                    enabled = !isBusy,
                    prominent = true,
                    materialContentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    AdaptiveText(
                        text = when {
                            isBusy -> "提交中…"
                            else -> "一键领取"
                        },
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                        maxLines = 1,
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    StatusChip(label = availability.action.label, color = statusColor)
                    AdaptiveIcon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = adaptiveSecondaryTextColor(),
                    )
                }
            }
        }
    }
}
