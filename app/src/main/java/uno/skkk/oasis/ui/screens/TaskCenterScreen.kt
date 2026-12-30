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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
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
import uno.skkk.oasis.data.OasisMissionAvailability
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
) {
    val activeScore = state.score
    val missions = activeScore?.missions.orEmpty()
    val cooldownSeconds = rememberScoreCooldownSeconds(state.scoreCooldownUntil)
    var reasonMission by remember { mutableStateOf<ScoreMission?>(null) }

    ComplianceScreen(title = "任务中心", onBack = onBack) {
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
            val grouped = remember(missions) {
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
                Triple(special, daily, other)
            }
            val (special, daily, other) = grouped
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
                                cooldownSeconds = cooldownSeconds,
                                onOpen = { onOpenMission(mission) },
                                onDirectClaim = { onDirectClaim(mission) },
                                onShowReason = { reasonMission = mission },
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

    reasonMission?.let { mission ->
        val score = activeScore ?: OasisScore()
        val availability = OasisMissionPolicy.availability(
            mission = mission,
            progress = score.missionProgress(mission),
            total = score.missionTotal(mission),
        )
        MissionUnavailableReasonDialog(
            mission = mission,
            availability = availability,
            onDismiss = { reasonMission = null },
        )
    }
}

@Composable
private fun TaskRow(
    mission: ScoreMission,
    score: OasisScore,
    isBusy: Boolean,
    cooldownSeconds: Int,
    onOpen: () -> Unit,
    onDirectClaim: () -> Unit,
    onShowReason: () -> Unit,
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
                text = mission.desc.ifBlank { "完成任务获得积分" },
                style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                color = adaptiveSecondaryTextColor(),
                maxLines = 1,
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
                    enabled = !isBusy && cooldownSeconds <= 0,
                    prominent = true,
                    materialContentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    AdaptiveText(
                        text = when {
                            isBusy -> "提交中…"
                            cooldownSeconds > 0 -> "${cooldownSeconds} 秒后"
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
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    StatusChip(label = availability.action.label, color = statusColor)
                    if (availability.action == OasisMissionAction.UnavailableSsv) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .clickable(onClickLabel = "查看暂不可用原因", onClick = onShowReason),
                            contentAlignment = Alignment.Center,
                        ) {
                            AdaptiveIcon(
                                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                contentDescription = "查看暂不可用原因",
                                modifier = Modifier.size(18.dp),
                                tint = adaptiveSecondaryTextColor(),
                            )
                        }
                    } else {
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
}

@Composable
private fun MissionUnavailableReasonDialog(
    mission: ScoreMission,
    availability: OasisMissionAvailability,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        AdaptiveCardSurface(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
        ) {
            AdaptiveText(
                text = mission.name.ifBlank { "任务" },
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                color = adaptiveOnSurfaceColor(),
            )
            Spacer(Modifier.height(10.dp))
            AdaptiveText(
                text = availability.reason,
                style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                color = adaptiveOnSurfaceColor(),
            )
            if (availability.officialMethod.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                AdaptiveText(
                    text = "官方方式：${availability.officialMethod}",
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                    color = adaptiveSecondaryTextColor(),
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                AdaptiveButton(onClick = onDismiss, prominent = true) {
                    AdaptiveText(
                        text = "知道了",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
        }
    }
}
