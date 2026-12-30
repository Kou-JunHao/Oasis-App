package uno.skkk.oasis.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PlayCircle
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveIcon
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveButton
import io.github.xiaotong6666.uihelper.adaptive.AdaptiveCardSurface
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
import uno.skkk.oasis.data.ScoreMission
import uno.skkk.oasis.ui.theme.OasisThemeTokens

internal fun missionIcon(mission: ScoreMission): ImageVector = when {
    mission.refId == OasisMissionPolicy.REF_REWARDED_VIDEO -> Icons.Rounded.PlayCircle
    mission.url.isNotBlank() -> Icons.Rounded.Language
    mission.refId == OasisMissionPolicy.REF_FULL_AD -> Icons.Rounded.PlayCircle
    else -> Icons.Rounded.Stars
}

@Composable
fun MissionDetailScreen(
    mission: ScoreMission,
    progress: Int,
    total: Int,
    onBack: () -> Unit,
    onOpenWebTask: (() -> Unit)? = null,
    claiming: Boolean = false,
    scoreMessage: String? = null,
    onClearScoreMessage: (() -> Unit)? = null,
    onDirectClaim: (() -> Unit)? = null,
) {
    val palette = OasisThemeTokens.palette
    val availability = OasisMissionPolicy.availability(mission, progress, total)
    var confirmClaim by remember(mission.refId) { mutableStateOf(false) }
    val statusColor = when (availability.action) {
        OasisMissionAction.UnavailableSsv -> palette.caution
        else -> palette.neutral
    }

    ComplianceScreen(title = "任务详情", onBack = onBack) {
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
                        imageVector = missionIcon(mission),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = adaptivePrimaryColor(),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    AdaptiveText(
                        text = mission.name.ifBlank { "任务" },
                        style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                        color = adaptiveOnSurfaceColor(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    AdaptiveText(
                        text = "进度 $progress/$total · " +
                            if (mission.score > 0) "+${mission.score} 积分" else "获取积分",
                        style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                        color = adaptiveSecondaryTextColor(),
                    )
                }
            }
            if (mission.desc.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                AdaptiveText(
                    text = mission.desc,
                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                    color = adaptiveOnSurfaceColor(),
                )
            }
        }

        val message = scoreMessage
        if (message != null) {
            InfoBanner(message = message, onClick = { onClearScoreMessage?.invoke() })
        }

        SectionHeading("官方完成方式")
        OasisPanel(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
        ) {
            AdaptiveText(
                text = availability.officialMethod,
                style = adaptiveHeadlineStyle(MaterialTheme.typography.titleMedium),
                color = adaptiveOnSurfaceColor(),
            )
            Spacer(Modifier.height(6.dp))
            AdaptiveText(
                text = OasisMissionPolicy.officialDetail(mission),
                style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                color = adaptiveSecondaryTextColor(),
            )
        }

        SectionHeading("当前状态")
        OasisPanel(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusChip(label = availability.action.label, color = statusColor)
                Spacer(Modifier.width(8.dp))
                AdaptiveText(
                    text = "服务端进度 $progress/$total",
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                    color = adaptiveSecondaryTextColor(),
                )
            }
            Spacer(Modifier.height(10.dp))
            AdaptiveText(
                text = availability.reason,
                style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                color = adaptiveOnSurfaceColor(),
            )
            if (!availability.supported) {
                Spacer(Modifier.height(8.dp))
                AdaptiveText(
                    text = "为避免破坏官方任务校验，当前版本不提供直接提交入口。",
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                    color = adaptiveSecondaryTextColor(),
                )
            }
            if (availability.action == OasisMissionAction.DirectClaim && onDirectClaim != null) {
                Spacer(Modifier.height(12.dp))
                AdaptiveButton(
                    onClick = { confirmClaim = true },
                    enabled = !claiming,
                    prominent = true,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AdaptiveText(
                        text = if (claiming) "提交中…" else "直接领取 +${mission.score} 积分",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
            if (availability.action == OasisMissionAction.OpenWeb && onOpenWebTask != null) {
                Spacer(Modifier.height(12.dp))
                AdaptiveButton(
                    onClick = onOpenWebTask,
                    prominent = true,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AdaptiveText(
                        text = "去完成任务",
                        style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                        color = LocalContentColor.current,
                    )
                }
            }
            if (mission.url.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                AdaptiveText(
                    text = "官方任务地址：${mission.url}",
                    style = adaptiveFootnoteStyle(MaterialTheme.typography.bodySmall),
                    color = adaptiveSecondaryTextColor(),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }

    if (confirmClaim) {
        Dialog(onDismissRequest = { if (!claiming) confirmClaim = false }) {
            AdaptiveCardSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                AdaptiveText(
                    text = "确认直接领取",
                    style = adaptiveHeadlineStyle(MaterialTheme.typography.titleLarge),
                    color = adaptiveOnSurfaceColor(),
                )
                Spacer(Modifier.height(8.dp))
                AdaptiveText(
                    text = "将直接调用官方积分提交接口（不展示广告），固定奖励 +${mission.score} 积分；若官方风控或次数已满可能失败。",
                    style = adaptiveBodyStyle(MaterialTheme.typography.bodyMedium),
                    color = adaptiveSecondaryTextColor(),
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AdaptiveButton(
                        onClick = { confirmClaim = false },
                        enabled = !claiming,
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
                            confirmClaim = false
                            onDirectClaim?.invoke()
                        },
                        enabled = !claiming,
                        prominent = true,
                    ) {
                        AdaptiveText(
                            text = "确认领取",
                            style = adaptiveBodyStyle(MaterialTheme.typography.labelLarge),
                            color = LocalContentColor.current,
                        )
                    }
                }
            }
        }
    }
}
